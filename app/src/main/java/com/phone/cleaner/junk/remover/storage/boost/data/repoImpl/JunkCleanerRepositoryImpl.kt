package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.mapper.toCleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppInternalStorageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CacheFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CleanSelectedJunkUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.EmptyFoldersUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkResidualFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.StorageApkFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.TempFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.widget.PhoneCleanerWidgetUpdater
import com.example.common.showLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

class JunkCleanerRepositoryImpl(
    private val storageApkFilesUseCase: StorageApkFilesUseCase,
    private val junkResidualFilesUseCase: JunkResidualFilesUseCase,
    private val appInternalStorageUseCase: AppInternalStorageUseCase,
    private val tempFilesUseCase: TempFilesUseCase,
    private val cacheFilesUseCase: CacheFilesUseCase,
    private val emptyFoldersUseCase: EmptyFoldersUseCase,
    private val cleanSelectedJunkUseCase: CleanSelectedJunkUseCase,
    private val appContext: Context,
) : JunkCleanerRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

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
        repositoryScope.launch {
            _uiState.update { it.copy(isScanning = true) }

            // This runs from `init`, i.e. the moment Koin builds the repository — before any
            // storage permission has necessarily been granted. An escaping exception in a launched
            // coroutine takes down the process, so a failed scan degrades to "nothing found" and
            // clears the scanning flag instead. The next scanAll() picks up whatever is readable.
            val scanResult = runCatching {
                withContext(Dispatchers.IO) {
                    coroutineScope {
                        val apkFiles = async { storageApkFilesUseCase.scanStorageApkFiles() }
                        val residualFiles = async { junkResidualFilesUseCase.scanJunkResidualFiles() }
                        val internalFiles = async { appInternalStorageUseCase.scanAppInternalStorage() }
                        val tempFiles = async { tempFilesUseCase.scanTempFiles() }
                        val cacheFiles = async { cacheFilesUseCase.scanCacheFiles() }
                        val emptyFolders = async { emptyFoldersUseCase.scanEmptyFolders() }

                        ScanResult(
                            apkFiles = apkFiles.await().map { it.toCleanableItem() },
                            residualFiles = residualFiles.await().map { it.toCleanableItem() },
                            internalFiles = internalFiles.await().map { it.toCleanableItem() },
                            tempFiles = tempFiles.await().map { it.toCleanableItem() },
                            cacheFiles = cacheFiles.await().map { it.toCleanableItem() },
                            emptyFolders = emptyFolders.await().map { it.toCleanableItem() },
                        )
                    }
                }
            }.getOrElse { error ->
                if (error is CancellationException) throw error
                showLog("JunkCleanerRepository: scan failed - ${error.message}")
                ScanResult()
            }

            _uiState.update { state ->
                state.copy(
                    isScanning = false,
                    categories = state.categories.map { category ->
                        when (category.type) {
                            JunkCategoryType.JUNK -> category.withScannedItems(scanResult.internalFiles)
                            JunkCategoryType.TEMP -> category.withScannedItems(scanResult.tempFiles)
                            JunkCategoryType.CACHE -> category.withScannedItems(scanResult.cacheFiles)
                            JunkCategoryType.APK -> category.withScannedItems(scanResult.apkFiles)
                            JunkCategoryType.RESIDUAL -> category.withScannedItems(scanResult.residualFiles)
                            JunkCategoryType.EMPTY_FOLDERS -> category.withScannedItems(scanResult.emptyFolders)
                        }
                    },
                )
            }
        }
    }

    override suspend fun cleanSelected(): Long {
        val selectedPaths = _uiState.value.categories
            .flatMap { category ->
                category.items.filter { item -> item.id in category.selectedIds }
            }
            .map { it.id }

        if (selectedPaths.isEmpty() || _uiState.value.isCleaning) return 0L

        _uiState.update { it.copy(isCleaning = true) }

        val result = withContext(Dispatchers.IO) {
            cleanSelectedJunkUseCase.deleteFiles(selectedPaths)
        }

        showLog(
            "JunkCleanerRepository: cleaned deleted=${result.deletedCount} | " +
                "failed=${result.failedCount} | freed=${result.freedBytes}",
        )

        _uiState.update {
            it.copy(
                isCleaning = false,
                lastFreedBytes = result.freedBytes,
            )
        }
        scanAll()
        return result.freedBytes
    }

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

    private fun JunkCategory.withScannedItems(items: List<CleanableItem>) = copy(
        items = items,
        selectedIds = items.map { it.id }.toSet(),
        isLoading = false,
    )

    private data class ScanResult(
        val apkFiles: List<CleanableItem> = emptyList(),
        val residualFiles: List<CleanableItem> = emptyList(),
        val internalFiles: List<CleanableItem> = emptyList(),
        val tempFiles: List<CleanableItem> = emptyList(),
        val cacheFiles: List<CleanableItem> = emptyList(),
        val emptyFolders: List<CleanableItem> = emptyList(),
    )
}
