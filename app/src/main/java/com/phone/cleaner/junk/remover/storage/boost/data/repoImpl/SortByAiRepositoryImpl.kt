package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.KeyValueTextStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.MlKitImageLabeler
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SortByAiCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SortByAiRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class SortByAiRepositoryImpl(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val mlKitImageLabeler: MlKitImageLabeler,
    private val imageLabelStore: KeyValueTextStore,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
    private val deleteFilesUseCase: DeleteFilesUseCase,
) : SortByAiRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _uiState = MutableStateFlow<SortByAiUiState>(SortByAiUiState.Idle)
    private var scanJob: Job? = null

    private var scannedVersion: Long? = null

    private var scanningVersion: Long? = null

    override fun uiState(): StateFlow<SortByAiUiState> = _uiState.asStateFlow()

    override fun getCategory(categoryId: String): SortByAiCategory? {
        val content = _uiState.value as? SortByAiUiState.Content ?: return null
        return content.categories.firstOrNull { it.id == categoryId }
    }

    override suspend fun deleteFiles(
        paths: List<String>,
        onProgress: (processed: Int) -> Unit,
    ): DeleteResult {
        val result = deleteFilesUseCase(paths, onProgress)
        val deleted = result.deletedPaths.toHashSet()
        if (deleted.isNotEmpty()) {
            _uiState.update { current ->
                if (current is SortByAiUiState.Content) {
                    val updatedCategories = current.categories.map { category ->
                        val remainingFiles = category.files.filterNot { it.path in deleted }
                        category.copy(
                            files = remainingFiles,
                            coverPath = remainingFiles.firstOrNull()?.path ?: category.coverPath,
                        )
                    }.filter { it.count > 0 }

                    current.copy(
                        categories = updatedCategories,
                        scannedCount = updatedCategories.sumOf { it.count },
                        totalCount = updatedCategories.sumOf { it.count },
                    )
                } else current
            }
        }
        return result
    }

    override fun ensureScan(context: Context, force: Boolean) {
        if (!isStoragePermissionGranted(context)) {
            _uiState.value = SortByAiUiState.PermissionRequired
            return
        }

        val current = _uiState.value
        val currentVersion = mediaLibraryVersionTracker.version(MediaLibraryKind.IMAGES)
        val isStale = scannedVersion != currentVersion
        val isScanUpToDate = scanJob?.isActive == true && scanningVersion == currentVersion

        if (!force) {
            if (!isStale && current is SortByAiUiState.Content && !current.isPartial) return
            if (isScanUpToDate) return
        }

        scanJob?.cancel()
        scanningVersion = currentVersion

        scanJob = scope.launch {
            val hadCompleteContent = current is SortByAiUiState.Content && !current.isPartial
            if (!hadCompleteContent || force) {
                _uiState.value = SortByAiUiState.Loading
            }

            runCatching {
                withContext(Dispatchers.IO) {
                    scanAndGroupImages()
                }
            }.onSuccess { categories ->
                scannedVersion = currentVersion
                _uiState.value = SortByAiUiState.Content(
                    categories = categories,
                    scannedCount = categories.sumOf { it.count },
                    totalCount = categories.sumOf { it.count },
                    isPartial = false,
                )
            }.onFailure { error ->
                if (error is CancellationException) throw error
                _uiState.value = SortByAiUiState.Error(
                    error.message ?: "Something went wrong",
                )
            }
        }
    }

    private suspend fun scanAndGroupImages(): List<SortByAiCategory> {
        val images = getMediaFilesUseCase.getImagesSnapshot()
        if (images.isEmpty()) return emptyList()

        val cachedLabels = imageLabelStore.load()
        val freshLabels = HashMap<String, String>(images.size)
        val grouped = linkedMapOf<String, MutableList<MediaFile>>()
        val titles = linkedMapOf<String, String>()

        var labelledEveryImage = false
        var lastProgressAt = System.currentTimeMillis()

        try {
            images.forEachIndexed { index, image ->
                currentCoroutineContext().ensureActive()

                val key = labelCacheKey(image)
                val label = cachedLabels[key] ?: detectLabel(image.path)
                freshLabels[key] = label

                val categoryId = label.takeIf { it.isNotBlank() }
                    ?.let { normalizeCategoryId(it) }
                    ?: OTHER_CATEGORY_ID
                val categoryTitle = label.takeIf { it.isNotBlank() }
                    ?.toDisplayTitle()
                    ?: OTHER_CATEGORY_TITLE

                titles.putIfAbsent(categoryId, categoryTitle)
                grouped.getOrPut(categoryId) { mutableListOf() }.add(image)

                val now = System.currentTimeMillis()
                if (index < images.lastIndex && now - lastProgressAt >= PROGRESS_INTERVAL_MS) {
                    lastProgressAt = now
                    publishProgress(
                        grouped = grouped,
                        titles = titles,
                        scannedCount = index + 1,
                        totalCount = images.size,
                    )
                }
            }

            labelledEveryImage = true
        } finally {
            withContext(NonCancellable) {
                val toStore = if (labelledEveryImage) freshLabels else cachedLabels + freshLabels
                if (toStore != cachedLabels) imageLabelStore.save(toStore)
            }
        }

        return buildCategories(grouped, titles)
    }

    private suspend fun detectLabel(path: String): String =
        mlKitImageLabeler.detectPrimaryLabel(path)?.text.orEmpty()

    private fun labelCacheKey(image: MediaFile): String =
        "${image.sizeInBytes}|${image.dateModified}|${image.path}"

    private fun publishProgress(
        grouped: Map<String, List<MediaFile>>,
        titles: Map<String, String>,
        scannedCount: Int,
        totalCount: Int,
    ) {
        _uiState.value = SortByAiUiState.Content(
            categories = buildCategories(grouped, titles),
            scannedCount = scannedCount,
            totalCount = totalCount,
            isPartial = scannedCount < totalCount,
        )
    }

    private fun buildCategories(
        grouped: Map<String, List<MediaFile>>,
        titles: Map<String, String>,
    ): List<SortByAiCategory> {
        return grouped.map { (id, files) ->
            val sortedFiles = files.sortedByDescending { it.dateModified }
            SortByAiCategory(
                id = id,
                title = titles[id] ?: id.toDisplayTitleFromId(),
                coverPath = sortedFiles.firstOrNull()?.path,
                files = sortedFiles,
            )
        }.sortedWith(
            compareByDescending<SortByAiCategory> { it.id != OTHER_CATEGORY_ID }
                .thenByDescending { it.count }
                .thenBy { it.title.lowercase() },
        )
    }


    private fun normalizeCategoryId(label: String): String =
        label.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { OTHER_CATEGORY_ID }

    private fun String.toDisplayTitle(): String =
        trim().replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString()
        }

    private fun String.toDisplayTitleFromId(): String =
        replace('_', ' ').toDisplayTitle()

    private fun isStoragePermissionGranted(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }

    private companion object {
        const val OTHER_CATEGORY_ID = "other"
        const val OTHER_CATEGORY_TITLE = "Other"
        const val PROGRESS_INTERVAL_MS = 1_500L
    }
}
