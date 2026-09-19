package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.mapper.toCleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppCacheUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppInternalStorageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.BrowserDataUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CacheFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CleanSelectedJunkUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.EmptyFoldersUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkResidualFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.StorageApkFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.TempFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ThumbnailFilesUseCase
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

class JunkCleanerRepositoryImpl(
    private val storageApkFilesUseCase: StorageApkFilesUseCase,
    private val junkResidualFilesUseCase: JunkResidualFilesUseCase,
    private val appInternalStorageUseCase: AppInternalStorageUseCase,
    private val tempFilesUseCase: TempFilesUseCase,
    private val thumbnailFilesUseCase: ThumbnailFilesUseCase,
    private val cacheFilesUseCase: CacheFilesUseCase,
    private val appCacheUseCase: AppCacheUseCase,
    private val browserDataUseCase: BrowserDataUseCase,
    private val emptyFoldersUseCase: EmptyFoldersUseCase,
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
            _uiState.update { it.copy(isScanning = true, scanProgress = 0) }
            val completedSteps = AtomicInteger(0)

            suspend fun <T> scanStep(block: suspend () -> T): T =
                block().also { reportScanProgress(completedSteps.incrementAndGet()) }

            val scanResult = runCatching {
                withContext(Dispatchers.IO) {
                    coroutineScope {
                        val apkFiles = async { scanStep { storageApkFilesUseCase.scanStorageApkFiles() } }
                        val residualFiles = async { scanStep { junkResidualFilesUseCase.scanJunkResidualFiles() } }
                        val internalFiles = async { scanStep { appInternalStorageUseCase.scanAppInternalStorage() } }
                        val tempFiles = async { scanStep { tempFilesUseCase.scanTempFiles() } }
                        val thumbnailFiles = async { scanStep { thumbnailFilesUseCase.scanThumbnailFiles() } }
                        val cacheFiles = async { scanStep { cacheFilesUseCase.scanCacheFiles() } }
                        val emptyFolders = async { scanStep { emptyFoldersUseCase.scanEmptyFolders() } }
                        val appCaches = async { scanStep { appCacheUseCase.scanAppCaches() } }
                        val browsers = async { scanStep { browserDataUseCase.scanBrowsers() } }

                        val (installedApks, uninstalledApks) = apkFiles.await()
                            .map { it.toCleanableItem() }
                            .partition { it.isInstalledApk == true }

                        ScanResult(
                            installedApkFiles = installedApks,
                            uninstalledApkFiles = uninstalledApks,
                            residualFiles = residualFiles.await().map { it.toCleanableItem() },
                            internalFiles = internalFiles.await().map { it.toCleanableItem() },
                            tempFiles = tempFiles.await().map { it.toCleanableItem() },
                            thumbnailFiles = thumbnailFiles.await().map { it.toCleanableItem() },
                            cacheFiles = cacheFiles.await().map { it.toCleanableItem() },
                            emptyFolders = emptyFolders.await().map { it.toCleanableItem() },
                            appCaches = appCaches.await().map { it.toCleanableItem() },
                            browsers = browsers.await().map { it.toCleanableItem() },
                            hasAutomationAccess = hasAutomationAccess(),
                        )
                    }
                }
            }.getOrElse { error ->
                if (error is CancellationException) throw error
                ScanResult()
            }

            _uiState.update { state ->
                state.copy(
                    isScanning = false,
                    scanProgress = MAX_SCAN_PROGRESS,
                    hasAutomationAccess = scanResult.hasAutomationAccess,
                    categories = state.categories.map { category ->
                        when (category.type) {
                            JunkCategoryType.JUNK -> category.withScannedItems(scanResult.internalFiles)
                            JunkCategoryType.TEMP -> category.withScannedItems(scanResult.tempFiles)
                            JunkCategoryType.THUMBNAIL -> category.withScannedItems(scanResult.thumbnailFiles)
                            JunkCategoryType.CACHE -> category.withScannedItems(scanResult.cacheFiles)
                            JunkCategoryType.APP_CACHE -> category.withScannedItems(scanResult.appCaches)
                            JunkCategoryType.BROWSER_DATA -> category.withScannedItems(scanResult.browsers)
                            JunkCategoryType.INSTALLED_APK -> category.withScannedItems(scanResult.installedApkFiles)
                            JunkCategoryType.UNINSTALLED_APK -> category.withScannedItems(scanResult.uninstalledApkFiles)
                            JunkCategoryType.RESIDUAL -> category.withScannedItems(scanResult.residualFiles)
                            JunkCategoryType.EMPTY_FOLDERS -> category.withScannedItems(scanResult.emptyFolders)
                        }
                    },
                )
            }
        }
    }

    override fun syncAutomationAccess() {
        val hasAccess = hasAutomationAccess()
        if (hasAccess == _uiState.value.hasAutomationAccess) return

        automationScanJob?.cancel()
        automationScanJob = repositoryScope.launch {
            val (appCaches, browsers) = withContext(Dispatchers.IO) {
                appCacheUseCase.scanAppCaches().map { it.toCleanableItem() } to
                    browserDataUseCase.scanBrowsers().map { it.toCleanableItem() }
            }
            _uiState.update { state ->
                state.copy(
                    hasAutomationAccess = hasAccess,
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

    override suspend fun cleanSelected(): Long {
        val categories = _uiState.value.categories
        val selectedFileItems = categories
            .filterNot { it.type.requiresAutomationAccess }
            .flatMap { category -> category.items.filter { it.id in category.selectedIds } }
        val selectedPaths = selectedFileItems.map { it.id }
        val emptyContentOnlyPaths = selectedFileItems
            .filter { it.cleanEmptyDescendantsOnly }
            .map { it.id }
            .toSet()
        val selectedAppCaches = categories.filter { it.type == JunkCategoryType.APP_CACHE }.selectedItemIds()
        val selectedBrowsers = categories.filter { it.type == JunkCategoryType.BROWSER_DATA }.selectedItemIds()

        val hasNothingSelected = selectedPaths.isEmpty() &&
            selectedAppCaches.isEmpty() &&
            selectedBrowsers.isEmpty()
        if (hasNothingSelected || _uiState.value.isCleaning) return 0L

        _uiState.update { it.copy(isCleaning = true, cleaningStage = JunkCleaningStage.DeletingFiles) }

        val freedBytes = try {
            var freed = withContext(Dispatchers.IO) {
                cleanSelectedJunkUseCase.deleteFiles(selectedPaths, emptyContentOnlyPaths)
            }.freedBytes
            var isStoppedByUser = false

            if (selectedAppCaches.isNotEmpty()) {
                val result = appCacheUseCase.clearCaches(selectedAppCaches) { current, total ->
                    updateCleaningStage(JunkCleaningStage.ClearingAppCache(current, total))
                }
                freed += result.freedBytes
                isStoppedByUser = result.isStoppedByUser
            }

            if (selectedBrowsers.isNotEmpty() && !isStoppedByUser) {
                val result = browserDataUseCase.clearData(selectedBrowsers) { current, total ->
                    updateCleaningStage(JunkCleaningStage.ClearingBrowserData(current, total))
                }
                freed += result.freedBytes
            }
            freed
        } finally {
            _uiState.update { it.copy(isCleaning = false, cleaningStage = null) }
        }

        _uiState.update { it.copy(lastFreedBytes = freedBytes) }
        scanAll()
        return freedBytes
    }

    private fun updateCleaningStage(stage: JunkCleaningStage) {
        _uiState.update { it.copy(cleaningStage = stage) }
    }

    private fun hasAutomationAccess(): Boolean =
        appCacheUseCase.hasAccess() && browserDataUseCase.hasAccess()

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

    private fun reportScanProgress(completedSteps: Int) {
        _uiState.update {
            it.copy(scanProgress = completedSteps * MAX_SCAN_PROGRESS / SCAN_STEP_COUNT)
        }
    }

    private fun List<JunkCategory>.selectedItemIds(): List<String> =
        flatMap { category -> category.items.filter { it.id in category.selectedIds } }
            .map { it.id }

    private fun JunkCategory.withScannedItems(items: List<CleanableItem>) = copy(
        items = items,
        selectedIds = if (type.isSelectedByDefault) items.map { it.id }.toSet() else emptySet(),
        isLoading = false,
    )

    private data class ScanResult(
        val installedApkFiles: List<CleanableItem> = emptyList(),
        val uninstalledApkFiles: List<CleanableItem> = emptyList(),
        val residualFiles: List<CleanableItem> = emptyList(),
        val internalFiles: List<CleanableItem> = emptyList(),
        val tempFiles: List<CleanableItem> = emptyList(),
        val thumbnailFiles: List<CleanableItem> = emptyList(),
        val cacheFiles: List<CleanableItem> = emptyList(),
        val emptyFolders: List<CleanableItem> = emptyList(),
        val appCaches: List<CleanableItem> = emptyList(),
        val browsers: List<CleanableItem> = emptyList(),
        val hasAutomationAccess: Boolean = false,
    )

    private companion object {
        const val SCAN_STEP_COUNT = 9
        const val MAX_SCAN_PROGRESS = 100
    }
}
