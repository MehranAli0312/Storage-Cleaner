package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.mapper.toCleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkScanStage
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppCacheUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.BrowserDataUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CleanSelectedJunkUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkTreeScanUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleaningStage
import com.phone.cleaner.junk.remover.storage.boost.widget.PhoneCleanerWidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

private typealias ScannedItems = Map<JunkCategoryType, List<CleanableItem>>

class JunkCleanerRepositoryImpl(
    private val junkTreeScanUseCase: JunkTreeScanUseCase,
    private val appCacheUseCase: AppCacheUseCase,
    private val browserDataUseCase: BrowserDataUseCase,
    private val cleanSelectedJunkUseCase: CleanSelectedJunkUseCase,
    private val appContext: Context,
) : JunkCleanerRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var scanJob: Job? = null
    private var automationScanJob: Job? = null

    private val _uiState = MutableStateFlow(JunkCleanerUiState())
    override val uiState: StateFlow<JunkCleanerUiState> = _uiState.asStateFlow()

    init {
        scanAll()
        repositoryScope.launch {
            uiState
                .map { it.totalSelectedSizeBytes }
                .distinctUntilChanged()
                .collect { bytes ->
                    PhoneCleanerWidgetUpdater.update(appContext, bytes)
                }
        }
    }

    override fun scanAll() {
        scanJob?.cancel()
        scanJob = repositoryScope.launch {
            // Without all-files access the app sees directory names but no files at all, so a
            // storage walk would report folders full of other apps' files as empty.
            val canScanStorage = hasStorageAccess()
            val stepCount = if (canScanStorage) SCAN_STEP_COUNT else SCAN_STEP_COUNT - 1

            _uiState.update {
                it.copy(
                    isScanning = true,
                    scanProgress = 0,
                    completedScanStages = emptySet(),
                    hasStorageAccess = canScanStorage,
                )
            }
            val completedSteps = AtomicInteger(0)
            val progressTicker = launch { creepScanProgress(completedSteps, stepCount) }

            suspend fun scanStage(stage: JunkScanStage, block: suspend () -> ScannedItems): ScannedItems =
                block().also { items ->
                    reportScanProgress(completedSteps.incrementAndGet(), stepCount)
                    publishScanStage(stage, items)
                }

            val scanResult = runCatching {
                withContext(Dispatchers.IO) {
                    coroutineScope {
                        val storageItems = if (canScanStorage) {
                            async {
                                scanStage(JunkScanStage.STORAGE_FILES) {
                                    junkTreeScanUseCase.scanJunkTree().toScannedItems()
                                }
                            }
                        } else {
                            null
                        }
                        val appCaches = async {
                            scanStage(JunkScanStage.APP_CACHE) {
                                mapOf(
                                    JunkCategoryType.APP_CACHE to
                                        appCacheUseCase.scanAppCaches().map { it.toCleanableItem() },
                                )
                            }
                        }
                        val browsers = async {
                            scanStage(JunkScanStage.BROWSER_DATA) {
                                mapOf(
                                    JunkCategoryType.BROWSER_DATA to
                                        browserDataUseCase.scanBrowsers().map { it.toCleanableItem() },
                                )
                            }
                        }

                        ScanResult(
                            items = storageItems?.await().orEmpty() + appCaches.await() + browsers.await(),
                            hasStorageAccess = canScanStorage,
                            canScanAutomation = canScanAutomation(),
                            hasAutomationAccess = hasAutomationAccess(),
                        )
                    }
                }
            }.getOrElse { error ->
                if (error is CancellationException) throw error
                ScanResult()
            }

            progressTicker.cancel()

            _uiState.update { state ->
                state.copy(
                    isScanning = false,
                    scanProgress = MAX_SCAN_PROGRESS,
                    hasStorageAccess = scanResult.hasStorageAccess,
                    canScanAutomation = scanResult.canScanAutomation,
                    hasAutomationAccess = scanResult.hasAutomationAccess,
                    categories = state.categories.map { category ->
                        category.withScannedItems(scanResult.items[category.type].orEmpty())
                    },
                )
            }
        }
    }

    private fun publishScanStage(stage: JunkScanStage, items: ScannedItems) {
        _uiState.update { state ->
            state.copy(
                completedScanStages = state.completedScanStages + stage,
                categories = state.categories.map { category ->
                    items[category.type]?.let { category.withScannedItems(it) } ?: category
                },
            )
        }
    }

    private fun JunkTreeScan.toScannedItems(): ScannedItems {
        val (installedApks, uninstalledApks) = apkFiles
            .map { it.toCleanableItem() }
            .partition { it.isInstalledApk == true }
        return mapOf(
            JunkCategoryType.JUNK to leftoverFiles.map { it.toCleanableItem() },
            JunkCategoryType.TEMP to tempFiles.map { it.toCleanableItem() },
            JunkCategoryType.THUMBNAIL to thumbnailFiles.map { it.toCleanableItem() },
            JunkCategoryType.CACHE to cacheFiles.map { it.toCleanableItem() },
            JunkCategoryType.RESIDUAL to residualFiles.map { it.toCleanableItem() },
            JunkCategoryType.EMPTY_FOLDERS to emptyFolders.map { it.toCleanableItem() },
            JunkCategoryType.INSTALLED_APK to installedApks,
            JunkCategoryType.UNINSTALLED_APK to uninstalledApks,
        )
    }

    override fun syncStorageAccess() {
        if (hasStorageAccess() == _uiState.value.hasStorageAccess) return
        scanAll()
    }

    override fun syncAutomationAccess() {
        val canScan = canScanAutomation()
        val canClean = hasAutomationAccess()
        val currentState = _uiState.value
        if (canScan == currentState.canScanAutomation && canClean == currentState.hasAutomationAccess) return

        automationScanJob?.cancel()
        automationScanJob = repositoryScope.launch {
            val (appCaches, browsers) = withContext(Dispatchers.IO) {
                appCacheUseCase.scanAppCaches().map { it.toCleanableItem() } to
                    browserDataUseCase.scanBrowsers().map { it.toCleanableItem() }
            }
            _uiState.update { state ->
                state.copy(
                    canScanAutomation = canScan,
                    hasAutomationAccess = canClean,
                    categories = state.categories.map { category ->
                        when (category.type) {
                            JunkCategoryType.APP_CACHE -> category.withScannedItems(appCaches)
                            JunkCategoryType.BROWSER_DATA -> category.withScannedItems(browsers)
                            else -> category
                        }
                    },
                )
            }
        }
    }

    override suspend fun cleanSelected(): CleanResult {
        val categories = _uiState.value.categories
        val selectedFileItems = categories
            .filterNot { it.type.requiresAutomationAccess }
            .flatMap { category -> category.items.filter { it.id in category.selectedIds } }
        val selectedAppCaches = categories.filter { it.type == JunkCategoryType.APP_CACHE }.selectedItemIds()
        val selectedBrowsers = categories.filter { it.type == JunkCategoryType.BROWSER_DATA }.selectedItemIds()
        val selectedCount = selectedFileItems.size + selectedAppCaches.size + selectedBrowsers.size

        if (selectedCount == 0 || _uiState.value.isCleaning) return CleanResult()

        _uiState.update {
            it.copy(
                isCleaning = true,
                cleaningStage = JunkCleaningStage.DeletingFiles(current = 0, total = selectedFileItems.size),
            )
        }

        val result = try {
            val filesResult = withContext(Dispatchers.IO) {
                cleanSelectedJunkUseCase.deleteFiles(selectedFileItems) { current, total ->
                    updateCleaningStage(JunkCleaningStage.DeletingFiles(current, total))
                }
            }
            var freed = filesResult.freedBytes
            var cleaned = filesResult.deletedCount
            var isStoppedByUser = false

            if (selectedAppCaches.isNotEmpty()) {
                val cacheResult = appCacheUseCase.clearCaches(selectedAppCaches) { current, total ->
                    updateCleaningStage(JunkCleaningStage.ClearingAppCache(current, total))
                }
                freed += cacheResult.freedBytes
                cleaned += cacheResult.processedCount
                isStoppedByUser = cacheResult.isStoppedByUser
            }

            if (selectedBrowsers.isNotEmpty() && !isStoppedByUser) {
                val browserResult = browserDataUseCase.clearData(selectedBrowsers) { current, total ->
                    updateCleaningStage(JunkCleaningStage.ClearingBrowserData(current, total))
                }
                freed += browserResult.freedBytes
                cleaned += browserResult.processedCount
            }
            CleanResult(
                deletedCount = cleaned,
                failedCount = selectedCount - cleaned,
                freedBytes = freed,
            )
        } finally {
            _uiState.update { it.copy(isCleaning = false, cleaningStage = null) }
        }

        _uiState.update { it.copy(lastFreedBytes = result.freedBytes) }
        junkTreeScanUseCase.invalidate()
        appCacheUseCase.invalidate()
        browserDataUseCase.invalidate()
        scanAll()
        return result
    }

    private fun updateCleaningStage(stage: JunkCleaningStage) {
        _uiState.update { it.copy(cleaningStage = stage) }
    }

    private fun hasStorageAccess(): Boolean =
        StoragePermissionCompat.hasStorageAccess(appContext)

    private fun canScanAutomation(): Boolean =
        appCacheUseCase.canScan() && browserDataUseCase.canScan()

    private fun hasAutomationAccess(): Boolean =
        appCacheUseCase.canClean() && browserDataUseCase.canClean()

    override fun toggleCategoryExpand(type: JunkCategoryType) {
        updateCategory(type) { category ->
            category.copy(isExpanded = !category.isExpanded)
        }
    }

    override fun toggleCategorySelectAll(type: JunkCategoryType) {
        updateCategory(type) { category ->
            val allIds = category.items.map { it.id }.toSet()
            category.copy(
                selectedIds = if (category.isAllSelected) emptySet() else allIds,
            )
        }
    }

    override fun toggleItemSelection(type: JunkCategoryType, itemId: String, isSelected: Boolean) {
        updateCategory(type) { category ->
            category.copy(
                selectedIds = if (isSelected) {
                    category.selectedIds + itemId
                } else {
                    category.selectedIds - itemId
                },
            )
        }
    }

    private fun updateCategory(
        type: JunkCategoryType,
        transform: (JunkCategory) -> JunkCategory,
    ) {
        _uiState.update { state ->
            state.copy(
                categories = state.categories.map { category ->
                    if (category.type == type) transform(category) else category
                },
            )
        }
    }

    private fun reportScanProgress(completedSteps: Int, stepCount: Int) {
        _uiState.update {
            it.copy(scanProgress = it.scanProgress.coerceAtLeast(stepProgress(completedSteps, stepCount)))
        }
    }

    /**
     * Scanners run in parallel and differ in cost by more than an order of magnitude, so step
     * completion alone leaves the bar frozen for long stretches. Between completions the progress
     * eases toward the next step boundary without ever reaching or passing it.
     */
    private suspend fun creepScanProgress(completedSteps: AtomicInteger, stepCount: Int) {
        while (true) {
            delay(PROGRESS_TICK_MS)
            val ceiling = stepProgress(completedSteps.get() + 1, stepCount) - 1
            _uiState.update { state ->
                if (!state.isScanning || state.scanProgress >= ceiling) return@update state
                val remaining = ceiling - state.scanProgress
                state.copy(scanProgress = state.scanProgress + (remaining / PROGRESS_EASE_DIVISOR).coerceAtLeast(1))
            }
        }
    }

    private fun stepProgress(completedSteps: Int, stepCount: Int): Int =
        completedSteps * MAX_SCAN_PROGRESS / stepCount

    private fun List<JunkCategory>.selectedItemIds(): List<String> =
        flatMap { category -> category.items.filter { it.id in category.selectedIds } }
            .map { it.id }

    private fun JunkCategory.withScannedItems(items: List<CleanableItem>) = copy(
        items = items,
        selectedIds = if (type.isSelectedByDefault) items.map { it.id }.toSet() else emptySet(),
        isLoading = false,
    )

    private data class ScanResult(
        val items: ScannedItems = emptyMap(),
        val hasStorageAccess: Boolean = false,
        val canScanAutomation: Boolean = false,
        val hasAutomationAccess: Boolean = false,
    )

    private companion object {
        const val SCAN_STEP_COUNT = 3
        const val MAX_SCAN_PROGRESS = 100
        const val PROGRESS_TICK_MS = 250L
        const val PROGRESS_EASE_DIVISOR = 6
    }
}
