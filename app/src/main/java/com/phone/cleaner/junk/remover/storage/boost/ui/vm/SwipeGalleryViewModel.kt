package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SwipeGalleryUiState(
    val isLoading: Boolean = true,
    val remaining: List<MediaFile> = emptyList(),
    val trash: List<MediaFile> = emptyList(),
    val reviewedCount: Int = 0,
    val totalCount: Int = 0,
    val errorMessage: String? = null,
) {
    val current: MediaFile? get() = remaining.firstOrNull()
    val next: MediaFile? get() = remaining.getOrNull(1)
}

class SwipeGalleryViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val deleteFilesUseCase: DeleteFilesUseCase,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SwipeGalleryUiState())
    val uiState: StateFlow<SwipeGalleryUiState> = _uiState.asStateFlow()

    private var hasLoaded = false

    fun loadImages(context: Context) {
        if (!StoragePermissionCompat.hasStorageAccess(context)) {
            _uiState.value = SwipeGalleryUiState(isLoading = false)
            hasLoaded = false
            return
        }
        if (hasLoaded) return

        hasLoaded = true
        viewModelScope.launch {
            _uiState.value = SwipeGalleryUiState(isLoading = true)
            try {
                val images = getMediaFilesUseCase.getImagesSnapshot()
                    .filter { it.path.isNotBlank() }
                    .distinctBy { it.path }
                    .sortedByDescending { it.dateModified }
                _uiState.value = SwipeGalleryUiState(
                    isLoading = false,
                    remaining = images,
                    totalCount = images.size,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                hasLoaded = false
                _uiState.value = SwipeGalleryUiState(
                    isLoading = false,
                    errorMessage = error.message ?: "Something went wrong",
                )
            }
        }
    }

    fun keepCurrent() = reviewCurrent(moveToTrash = false)

    fun trashCurrent() = reviewCurrent(moveToTrash = true)

    private fun reviewCurrent(moveToTrash: Boolean) {
        val state = _uiState.value
        val current = state.current ?: return
        _uiState.value = state.copy(
            remaining = state.remaining.drop(1),
            trash = if (moveToTrash) state.trash + current else state.trash,
            reviewedCount = state.reviewedCount + 1,
        )
    }

    fun restorePhoto(path: String) {
        val state = _uiState.value
        _uiState.value = state.copy(trash = state.trash.filterNot { it.path == path })
    }

    fun restoreAllPhotos() {
        _uiState.value = _uiState.value.copy(trash = emptyList())
    }

    fun emptyTrash(): Boolean {
        val paths = _uiState.value.trash.map { it.path }
        if (paths.isEmpty()) return false

        return cleanerSession.start(CleanerOperationKind.PHOTOS, paths.size) { onProgress ->
            val result = deleteFilesUseCase(paths, onProgress)
            val deletedPaths = result.deletedPaths.toHashSet()
            if (deletedPaths.isNotEmpty()) {
                val state = _uiState.value
                _uiState.value = state.copy(
                    remaining = state.remaining.filterNot { it.path in deletedPaths },
                    trash = state.trash.filterNot { it.path in deletedPaths },
                )
            }
            result.toCleanResult()
        }
    }
}
