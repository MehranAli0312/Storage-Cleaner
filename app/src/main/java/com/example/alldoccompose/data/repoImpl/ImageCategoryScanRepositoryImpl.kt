package com.example.alldoccompose.data.repoImpl

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import com.example.alldoccompose.data.local.MlKitImageLabeler
import com.example.alldoccompose.domain.models.ImageCategory
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.repo.ImageCategoryScanRepository
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.FileDeleter
import com.example.alldoccompose.util.states.ImageCategoryUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ImageCategoryScanRepositoryImpl(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val mlKitImageLabeler: MlKitImageLabeler,
) : ImageCategoryScanRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _uiState = MutableStateFlow<ImageCategoryUiState>(ImageCategoryUiState.Idle)
    private var scanJob: Job? = null

    override fun uiState(): StateFlow<ImageCategoryUiState> = _uiState.asStateFlow()

    override fun getCategory(categoryId: String): ImageCategory? {
        val content = _uiState.value as? ImageCategoryUiState.Content ?: return null
        return content.categories.firstOrNull { it.id == categoryId }
    }

    override suspend fun deleteFiles(paths: List<String>): DeleteResult {
        val result = FileDeleter.deleteFiles(paths)
        val deleted = result.deletedPaths.toHashSet()
        if (deleted.isNotEmpty()) {
            _uiState.update { current ->
                if (current is ImageCategoryUiState.Content) {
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
            _uiState.value = ImageCategoryUiState.PermissionRequired
            return
        }

        val current = _uiState.value
        if (!force && current is ImageCategoryUiState.Content && !current.isPartial) return
        if (!force && scanJob?.isActive == true) return

        if (force) {
            scanJob?.cancel()
        }

        scanJob = scope.launch {
            val hadCompleteContent = current is ImageCategoryUiState.Content && !current.isPartial
            if (!hadCompleteContent || force) {
                _uiState.value = ImageCategoryUiState.Loading
            }

            runCatching {
                withContext(Dispatchers.IO) {
                    scanAndGroupImages()
                }
            }.onSuccess { categories ->
                _uiState.value = ImageCategoryUiState.Content(
                    categories = categories,
                    scannedCount = categories.sumOf { it.count },
                    totalCount = categories.sumOf { it.count },
                    isPartial = false,
                )
            }.onFailure { error ->
                if (error is CancellationException) throw error
                _uiState.value = ImageCategoryUiState.Error(
                    error.message ?: "Something went wrong",
                )
            }
        }
    }

    private suspend fun scanAndGroupImages(): List<ImageCategory> {
        val images = getMediaFilesUseCase.getImages().toList()
        if (images.isEmpty()) return emptyList()

        val grouped = linkedMapOf<String, MutableList<MediaFile>>()
        val titles = linkedMapOf<String, String>()

        images.forEachIndexed { index, image ->
            val detected = mlKitImageLabeler.detectPrimaryLabel(image.path)
            val categoryId = detected?.let { normalizeCategoryId(it.text) } ?: OTHER_CATEGORY_ID
            val categoryTitle = detected?.text?.toDisplayTitle() ?: OTHER_CATEGORY_TITLE

            titles.putIfAbsent(categoryId, categoryTitle)
            grouped.getOrPut(categoryId) { mutableListOf() }.add(image)

            if (shouldPublishProgress(index, images.lastIndex)) {
                publishProgress(grouped, titles, scannedCount = index + 1, totalCount = images.size)
            }
        }

        return buildCategories(grouped, titles)
    }

    private fun publishProgress(
        grouped: Map<String, List<MediaFile>>,
        titles: Map<String, String>,
        scannedCount: Int,
        totalCount: Int,
    ) {
        _uiState.value = ImageCategoryUiState.Content(
            categories = buildCategories(grouped, titles),
            scannedCount = scannedCount,
            totalCount = totalCount,
            isPartial = scannedCount < totalCount,
        )
    }

    private fun buildCategories(
        grouped: Map<String, List<MediaFile>>,
        titles: Map<String, String>,
    ): List<ImageCategory> {
        return grouped.map { (id, files) ->
            val sortedFiles = files.sortedByDescending { it.dateModified }
            ImageCategory(
                id = id,
                title = titles[id] ?: id.toDisplayTitleFromId(),
                coverPath = sortedFiles.firstOrNull()?.path,
                files = sortedFiles,
            )
        }.sortedWith(
            compareByDescending<ImageCategory> { it.id != OTHER_CATEGORY_ID }
                .thenByDescending { it.count }
                .thenBy { it.title.lowercase() },
        )
    }

    private fun shouldPublishProgress(index: Int, lastIndex: Int): Boolean {
        return index == lastIndex || (index + 1) % PROGRESS_EVERY == 0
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
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ).all { permission ->
                ContextCompat.checkSelfPermission(context, permission) ==
                    PackageManager.PERMISSION_GRANTED
            }
        }
    }

    private companion object {
        const val OTHER_CATEGORY_ID = "other"
        const val OTHER_CATEGORY_TITLE = "Other"
        const val PROGRESS_EVERY = 8
    }
}
