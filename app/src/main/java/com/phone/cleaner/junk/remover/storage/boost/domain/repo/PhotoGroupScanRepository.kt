package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import kotlinx.coroutines.flow.StateFlow

interface PhotoGroupScanRepository {
    fun uiState(kind: PhotoGroupScanKind): StateFlow<DuplicateMediaUiState>
    fun summary(kind: PhotoGroupScanKind): StateFlow<PhotoGroupSummary?>
    fun selectedPaths(kind: PhotoGroupScanKind): StateFlow<Set<String>>
    fun keepBestShots(kind: PhotoGroupScanKind): StateFlow<Boolean>

    fun ensureScan(context: Context, kind: PhotoGroupScanKind, force: Boolean = false)
    fun toggleSelection(kind: PhotoGroupScanKind, path: String)
    fun setSelection(kind: PhotoGroupScanKind, paths: Collection<String>, selected: Boolean)
    fun selectAll(kind: PhotoGroupScanKind)
    fun clearSelection(kind: PhotoGroupScanKind)
    fun setKeepBestShots(kind: PhotoGroupScanKind, enabled: Boolean)
    suspend fun deleteFiles(
        kind: PhotoGroupScanKind,
        paths: List<String>,
        onProgress: (processed: Int) -> Unit,
    ): DeleteResult
    fun dropDeletedPaths(kind: PhotoGroupScanKind, deleted: Set<String>)
}
