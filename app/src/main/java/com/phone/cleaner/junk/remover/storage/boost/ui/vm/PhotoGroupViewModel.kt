package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import kotlinx.coroutines.flow.StateFlow

abstract class PhotoGroupViewModel(
    private val photoGroupScanRepository: PhotoGroupScanRepository,
    private val scanKind: PhotoGroupScanKind,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    val uiState: StateFlow<DuplicateMediaUiState> =
        photoGroupScanRepository.uiState(scanKind)

    val summary: StateFlow<PhotoGroupSummary?> =
        photoGroupScanRepository.summary(scanKind)

    val selectedPaths: StateFlow<Set<String>> =
        photoGroupScanRepository.selectedPaths(scanKind)

    val keepBestShots: StateFlow<Boolean> =
        photoGroupScanRepository.keepBestShots(scanKind)

    fun loadGroups(context: Context, force: Boolean = false) {
        photoGroupScanRepository.ensureScan(context, scanKind, force)
    }

    fun toggleSelection(path: String) {
        photoGroupScanRepository.toggleSelection(scanKind, path)
    }

    fun setSelection(paths: Collection<String>, selected: Boolean) {
        photoGroupScanRepository.setSelection(scanKind, paths, selected)
    }

    fun selectAll() {
        photoGroupScanRepository.selectAll(scanKind)
    }

    fun clearSelection() {
        photoGroupScanRepository.clearSelection(scanKind)
    }

    fun setKeepBestShots(enabled: Boolean) {
        photoGroupScanRepository.setKeepBestShots(scanKind, enabled)
    }

    fun deleteSelected(): Boolean {
        val paths = selectedPaths.value.toList()
        return cleanerSession.start(scanKind.operationKind, paths.size) { onProgress ->
            photoGroupScanRepository.deleteFiles(scanKind, paths, onProgress).toCleanResult()
        }
    }

    fun dropDeletedPaths(paths: Set<String>) {
        photoGroupScanRepository.dropDeletedPaths(scanKind, paths)
    }

    // Selection lives in the singleton repository; reset it once the owning screen leaves the back stack.
    override fun onCleared() {
        photoGroupScanRepository.clearSelection(scanKind)
    }
}

private val PhotoGroupScanKind.operationKind: CleanerOperationKind
    get() = when (this) {
        PhotoGroupScanKind.SIMILAR,
        PhotoGroupScanKind.BLUR_PHOTOS,
        PhotoGroupScanKind.DUPLICATE,
        PhotoGroupScanKind.ALL_PHOTOS,
        PhotoGroupScanKind.SCREENSHOT_PHOTOS,
        PhotoGroupScanKind.TRASH_PHOTOS,
        -> CleanerOperationKind.PHOTOS

        PhotoGroupScanKind.DUPLICATE_VIDEO,
        PhotoGroupScanKind.SIMILAR_VIDEO,
        PhotoGroupScanKind.ALL_VIDEOS,
        PhotoGroupScanKind.SCREEN_RECORDINGS,
        -> CleanerOperationKind.VIDEOS
    }
