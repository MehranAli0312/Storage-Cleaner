package com.example.alldoccompose.domain.repo

import android.content.Context
import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import kotlinx.coroutines.flow.StateFlow

interface PhotoGroupScanRepository {
    fun uiState(kind: PhotoGroupScanKind): StateFlow<DuplicateMediaUiState>
    fun selectedPaths(kind: PhotoGroupScanKind): StateFlow<Set<String>>
    fun keepBestShots(kind: PhotoGroupScanKind): StateFlow<Boolean>

    fun ensureScan(context: Context, kind: PhotoGroupScanKind, force: Boolean = false)
    fun toggleSelection(kind: PhotoGroupScanKind, path: String)
    fun selectAll(kind: PhotoGroupScanKind)
    fun clearSelection(kind: PhotoGroupScanKind)
    fun setKeepBestShots(kind: PhotoGroupScanKind, enabled: Boolean)
    fun deleteSelected(kind: PhotoGroupScanKind, onDone: (DeleteResult) -> Unit = {})
}
