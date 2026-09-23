package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import kotlinx.coroutines.flow.StateFlow

abstract class PhotoGroupViewModel(
    private val photoGroupScanRepository: PhotoGroupScanRepository,
    private val scanKind: PhotoGroupScanKind,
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

    fun deleteSelected(onDone: (DeleteResult) -> Unit = {}) {
        photoGroupScanRepository.deleteSelected(scanKind, onDone)
    }

    fun dropDeletedPaths(paths: Set<String>) {
        photoGroupScanRepository.dropDeletedPaths(scanKind, paths)
    }
}
