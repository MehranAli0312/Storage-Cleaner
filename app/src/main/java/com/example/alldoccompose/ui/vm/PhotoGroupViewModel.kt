package com.example.alldoccompose.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import kotlinx.coroutines.flow.StateFlow

abstract class PhotoGroupViewModel(
    private val photoGroupScanRepository: PhotoGroupScanRepository,
    private val scanKind: PhotoGroupScanKind,
) : ViewModel() {

    val uiState: StateFlow<DuplicateMediaUiState> =
        photoGroupScanRepository.uiState(scanKind)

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
}
