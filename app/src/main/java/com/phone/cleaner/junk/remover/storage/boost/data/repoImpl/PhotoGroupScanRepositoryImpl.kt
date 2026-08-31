package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.ContentResolver
import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.FileDeleter
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PhotoGroupScanRepositoryImpl(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
    private val contentResolver: ContentResolver,
) : PhotoGroupScanRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private class ScanSession {
        val state = MutableStateFlow<DuplicateMediaUiState>(DuplicateMediaUiState.Idle)
        val selectedPaths = MutableStateFlow<Set<String>>(emptySet())
        val keepBestShots = MutableStateFlow(false)
        var job: Job? = null

        /** Media library version the cached result was produced from. */
        var scannedVersion: Long? = null

        /** Version the in-flight scan is running against. */
        var scanningVersion: Long? = null
    }

    private val sessions = PhotoGroupScanKind.entries.associateWith { ScanSession() }

    override fun uiState(kind: PhotoGroupScanKind): StateFlow<DuplicateMediaUiState> =
        sessions.getValue(kind).state.asStateFlow()

    override fun selectedPaths(kind: PhotoGroupScanKind): StateFlow<Set<String>> =
        sessions.getValue(kind).selectedPaths.asStateFlow()

    override fun keepBestShots(kind: PhotoGroupScanKind): StateFlow<Boolean> =
        sessions.getValue(kind).keepBestShots.asStateFlow()

    override fun ensureScan(context: Context, kind: PhotoGroupScanKind, force: Boolean) {
        val session = sessions.getValue(kind)

        if (!isStoragePermissionGranted(context)) {
            session.state.value = DuplicateMediaUiState.PermissionRequired
            return
        }

        // Version is captured up front, so a change landing mid-scan leaves the result stale and
        // the next visit rescans rather than trusting a snapshot that missed it.
        val currentVersion = mediaLibraryVersionTracker.version
        val isStale = session.scannedVersion != currentVersion
        val isScanUpToDate = session.job?.isActive == true && session.scanningVersion == currentVersion

        if (!force) {
            // A cached result or an in-flight scan for this exact library version is enough.
            if (!isStale && session.state.value is DuplicateMediaUiState.Content) return
            if (isScanUpToDate) return
        }

        session.job?.cancel()
        session.scanningVersion = currentVersion

        session.job = scope.launch {
            val showLoading = session.state.value !is DuplicateMediaUiState.Content || force
            if (showLoading) {
                session.state.value = DuplicateMediaUiState.Loading
            }
            // Paths from the previous scan may no longer exist, so start the selection over.
            session.selectedPaths.value = emptySet()

            runCatching { loadGroups(kind) }
                .onSuccess { groups ->
                    session.scannedVersion = currentVersion
                    session.state.value = DuplicateMediaUiState.Content(groups)
                    if (session.keepBestShots.value) {
                        selectDuplicatesKeepingBest(session, groups)
                    }
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    session.state.value = DuplicateMediaUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }

    override fun toggleSelection(kind: PhotoGroupScanKind, path: String) {
        sessions.getValue(kind).selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    override fun selectAll(kind: PhotoGroupScanKind) {
        val session = sessions.getValue(kind)
        val groups = (session.state.value as? DuplicateMediaUiState.Content)?.groups ?: return
        session.selectedPaths.value = groups.flatMap { group -> group.files.map { it.path } }.toSet()
    }

    override fun clearSelection(kind: PhotoGroupScanKind) {
        sessions.getValue(kind).selectedPaths.value = emptySet()
    }

    override fun setKeepBestShots(kind: PhotoGroupScanKind, enabled: Boolean) {
        val session = sessions.getValue(kind)
        session.keepBestShots.value = enabled
        val groups = (session.state.value as? DuplicateMediaUiState.Content)?.groups ?: return
        if (enabled) {
            selectDuplicatesKeepingBest(session, groups)
        } else {
            session.selectedPaths.value = emptySet()
        }
    }

    override fun deleteSelected(kind: PhotoGroupScanKind, onDone: (DeleteResult) -> Unit) {
        val session = sessions.getValue(kind)
        val paths = session.selectedPaths.value.toList()
        if (paths.isEmpty()) return

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                // Trashed rows arrive as content URIs, not readable file paths, so the
                // resolver is what actually removes them.
                FileDeleter.deleteFiles(paths, contentResolver)
            }
            val deleted = result.deletedPaths.toHashSet()

            val content = session.state.value as? DuplicateMediaUiState.Content
            if (content != null && deleted.isNotEmpty()) {
                session.state.value = DuplicateMediaUiState.Content(
                    remainingGroupsAfterDelete(kind, content.groups, deleted),
                )
            }
            session.selectedPaths.update { it - deleted }
            onDone(result)
        }
    }

    private suspend fun loadGroups(kind: PhotoGroupScanKind): List<DuplicateGroup> =
        when (kind) {
            PhotoGroupScanKind.SIMILAR -> getMediaFilesUseCase.getSimilarImages()
            PhotoGroupScanKind.DUPLICATE -> getMediaFilesUseCase.getDuplicateImages()
            PhotoGroupScanKind.DUPLICATE_VIDEO -> getMediaFilesUseCase.getDuplicateVideos()
            PhotoGroupScanKind.ALL_VIDEOS -> {
                val videos = getMediaFilesUseCase.getAllVideosSorted()
                if (videos.isEmpty()) emptyList() else listOf(DuplicateGroup(videos))
            }

            PhotoGroupScanKind.SCREENSHOT_PHOTOS -> {
                val photos = getMediaFilesUseCase.getScreenshotPhotos()
                if (photos.isEmpty()) emptyList() else listOf(DuplicateGroup(photos))
            }

            PhotoGroupScanKind.TRASH_PHOTOS -> {
                val photos = getMediaFilesUseCase.getTrashPhotos()
                if (photos.isEmpty()) emptyList() else listOf(DuplicateGroup(photos))
            }
        }

    private fun remainingGroupsAfterDelete(
        kind: PhotoGroupScanKind,
        groups: List<DuplicateGroup>,
        deleted: Set<String>,
    ): List<DuplicateGroup> {
        return when (kind) {
            PhotoGroupScanKind.ALL_VIDEOS,
            PhotoGroupScanKind.SCREENSHOT_PHOTOS,
            PhotoGroupScanKind.TRASH_PHOTOS,
            -> {
                val remaining = groups
                    .flatMap { it.files }
                    .filterNot { it.path in deleted }
                    .sortedByDescending { it.sizeInBytes }
                if (remaining.isEmpty()) emptyList() else listOf(DuplicateGroup(remaining))
            }

            else -> groups
                .map { group -> DuplicateGroup(group.files.filterNot { it.path in deleted }) }
                .filter { it.count > 1 }
        }
    }

    private fun selectDuplicatesKeepingBest(session: ScanSession, groups: List<DuplicateGroup>) {
        session.selectedPaths.value = groups.flatMap { group ->
            val best = group.files.maxByOrNull { it.sizeInBytes } ?: return@flatMap emptyList()
            group.files.filter { it.path != best.path }.map { it.path }
        }.toSet()
    }

    private fun isStoragePermissionGranted(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }
}
