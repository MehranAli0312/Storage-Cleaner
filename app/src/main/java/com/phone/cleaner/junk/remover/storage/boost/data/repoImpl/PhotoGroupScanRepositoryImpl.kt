package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.ContentResolver
import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.PhotoGroupSummaryStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupSummary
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PhotoGroupScanRepositoryImpl(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
    private val contentResolver: ContentResolver,
    private val summaryStore: PhotoGroupSummaryStore,
) : PhotoGroupScanRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private class ScanSession {
        val state = MutableStateFlow<DuplicateMediaUiState>(DuplicateMediaUiState.Idle)
        val summary = MutableStateFlow<PhotoGroupSummary?>(null)
        val selectedPaths = MutableStateFlow<Set<String>>(emptySet())
        val keepBestShots = MutableStateFlow(false)
        var job: Job? = null

        var scannedVersion: Long? = null

        var scanningVersion: Long? = null
    }

    private val sessions = PhotoGroupScanKind.entries.associateWith { ScanSession() }

    private val deferredScanKinds = setOf(
        PhotoGroupScanKind.BLUR_PHOTOS,
        PhotoGroupScanKind.SIMILAR_VIDEO,
    )

    init {
        scope.launch {
            summaryStore.readAll().forEach { (kind, cached) ->
                val session = sessions.getValue(kind)
                if (session.summary.value == null) session.summary.value = cached
            }
        }
    }

    override fun uiState(kind: PhotoGroupScanKind): StateFlow<DuplicateMediaUiState> =
        sessions.getValue(kind).state.asStateFlow()

    override fun summary(kind: PhotoGroupScanKind): StateFlow<PhotoGroupSummary?> =
        sessions.getValue(kind).summary.asStateFlow()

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

        val currentVersion = libraryVersionFor(kind)
        val isStale = session.scannedVersion != currentVersion
        val isScanUpToDate = session.job?.isActive == true && session.scanningVersion == currentVersion

        if (!force) {
            if (!isStale && session.state.value is DuplicateMediaUiState.Content) return
            if (isScanUpToDate) return
        }

        session.job?.cancel()
        session.scanningVersion = currentVersion

        session.job = scope.launch {
            awaitPrecedingScans(kind)
            val showLoading = session.state.value !is DuplicateMediaUiState.Content || force
            if (showLoading) {
                session.state.value = DuplicateMediaUiState.Loading
            }
            session.selectedPaths.value = emptySet()

            runCatching {
                var latest = emptyList<DuplicateGroup>()
                scanGroups(kind).collect { groups ->
                    latest = groups
                    publishGroups(kind, session, groups, persistSummary = false)
                }
                latest
            }
                .onSuccess { groups ->
                    session.scannedVersion = currentVersion
                    publishGroups(kind, session, groups, persistSummary = true)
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
        val session = sessions.getValue(kind)
        session.keepBestShots.value = false
        session.selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    override fun setSelection(kind: PhotoGroupScanKind, paths: Collection<String>, selected: Boolean) {
        val session = sessions.getValue(kind)
        session.keepBestShots.value = false
        session.selectedPaths.update { current ->
            if (selected) current + paths else current - paths.toSet()
        }
    }

    override fun selectAll(kind: PhotoGroupScanKind) {
        val session = sessions.getValue(kind)
        val groups = (session.state.value as? DuplicateMediaUiState.Content)?.groups ?: return
        session.keepBestShots.value = false
        session.selectedPaths.value = groups.flatMap { group -> group.files.map { it.path } }.toSet()
    }

    override fun clearSelection(kind: PhotoGroupScanKind) {
        val session = sessions.getValue(kind)
        session.keepBestShots.value = false
        session.selectedPaths.value = emptySet()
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
                FileDeleter.deleteFiles(paths, contentResolver)
            }
            val deleted = result.deletedPaths.toHashSet()

            val content = session.state.value as? DuplicateMediaUiState.Content
            if (content != null && deleted.isNotEmpty()) {
                publishGroups(
                    kind = kind,
                    session = session,
                    groups = remainingGroupsAfterDelete(kind, content.groups, deleted),
                    persistSummary = true,
                )
            }
            session.selectedPaths.update { it - deleted }
            onDone(result)
        }
    }

    override fun dropDeletedPaths(kind: PhotoGroupScanKind, deleted: Set<String>) {
        if (deleted.isEmpty()) return
        val session = sessions.getValue(kind)
        val content = session.state.value as? DuplicateMediaUiState.Content ?: return
        scope.launch {
            publishGroups(
                kind = kind,
                session = session,
                groups = remainingGroupsAfterDelete(kind, content.groups, deleted),
                persistSummary = true,
            )
            session.selectedPaths.update { it - deleted }
        }
    }

    private suspend fun awaitPrecedingScans(kind: PhotoGroupScanKind) {
        if (kind !in deferredScanKinds) return
        sessions
            .filterKeys { it !in deferredScanKinds }
            .values
            .mapNotNull { it.job }
            .forEach { it.join() }
    }

    private suspend fun publishGroups(
        kind: PhotoGroupScanKind,
        session: ScanSession,
        groups: List<DuplicateGroup>,
        persistSummary: Boolean,
    ) {
        session.state.value = DuplicateMediaUiState.Content(groups)

        val summary = PhotoGroupSummary(
            itemCount = groups.sumOf { it.count },
            totalSizeBytes = groups.sumOf { it.totalSizeInBytes },
            thumbnailPath = groups.firstNotNullOfOrNull { it.files.firstOrNull() }?.path,
        )
        session.summary.value = summary
        if (persistSummary) summaryStore.write(kind, summary)
    }

    private fun libraryVersionFor(kind: PhotoGroupScanKind): Long = when (kind) {
        PhotoGroupScanKind.SIMILAR,
        PhotoGroupScanKind.BLUR_PHOTOS,
        PhotoGroupScanKind.DUPLICATE,
        PhotoGroupScanKind.ALL_PHOTOS,
        PhotoGroupScanKind.SCREENSHOT_PHOTOS,
        -> mediaLibraryVersionTracker.version(MediaLibraryKind.IMAGES)

        PhotoGroupScanKind.DUPLICATE_VIDEO,
        PhotoGroupScanKind.SIMILAR_VIDEO,
        PhotoGroupScanKind.ALL_VIDEOS,
        PhotoGroupScanKind.SCREEN_RECORDINGS,
        -> mediaLibraryVersionTracker.version(MediaLibraryKind.VIDEOS)

        PhotoGroupScanKind.TRASH_PHOTOS -> mediaLibraryVersionTracker.version
    }

    private fun scanGroups(kind: PhotoGroupScanKind): Flow<List<DuplicateGroup>> = when (kind) {
        PhotoGroupScanKind.SIMILAR -> getMediaFilesUseCase.similarImages()

        PhotoGroupScanKind.BLUR_PHOTOS -> getMediaFilesUseCase.blurImages()

        PhotoGroupScanKind.DUPLICATE -> flow {
            emit(getMediaFilesUseCase.getDuplicateImages())
        }

        PhotoGroupScanKind.DUPLICATE_VIDEO -> flow {
            emit(getMediaFilesUseCase.getDuplicateVideos())
        }

        PhotoGroupScanKind.SIMILAR_VIDEO -> getMediaFilesUseCase.similarVideos()

        PhotoGroupScanKind.ALL_PHOTOS -> flow {
            emit(asSingleGroup(getMediaFilesUseCase.getAllImagesSorted()))
        }

        PhotoGroupScanKind.ALL_VIDEOS -> flow {
            emit(asSingleGroup(getMediaFilesUseCase.getAllVideosSorted()))
        }

        PhotoGroupScanKind.SCREENSHOT_PHOTOS -> flow {
            emit(asSingleGroup(getMediaFilesUseCase.getScreenshotPhotos()))
        }

        PhotoGroupScanKind.SCREEN_RECORDINGS -> flow {
            emit(asSingleGroup(getMediaFilesUseCase.getScreenRecordings()))
        }

        PhotoGroupScanKind.TRASH_PHOTOS -> flow {
            emit(asSingleGroup(getMediaFilesUseCase.getTrashPhotos()))
        }
    }

    private fun asSingleGroup(files: List<MediaFile>): List<DuplicateGroup> =
        if (files.isEmpty()) emptyList() else listOf(DuplicateGroup(files))

    private fun remainingGroupsAfterDelete(
        kind: PhotoGroupScanKind,
        groups: List<DuplicateGroup>,
        deleted: Set<String>,
    ): List<DuplicateGroup> {
        return when (kind) {
            PhotoGroupScanKind.BLUR_PHOTOS,
            PhotoGroupScanKind.ALL_PHOTOS,
            PhotoGroupScanKind.ALL_VIDEOS,
            PhotoGroupScanKind.SCREENSHOT_PHOTOS,
            PhotoGroupScanKind.SCREEN_RECORDINGS,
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
