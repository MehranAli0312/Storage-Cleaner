package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.states.DuplicateMediaUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DuplicateAudioViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
    private val deleteFilesUseCase: DeleteFilesUseCase,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DuplicateMediaUiState>(DuplicateMediaUiState.Loading)
    val uiState: StateFlow<DuplicateMediaUiState> = _uiState.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    private val _keepBestShots = MutableStateFlow(false)
    val keepBestShots: StateFlow<Boolean> = _keepBestShots.asStateFlow()

    private var scanJob: Job? = null

    private var scannedVersion: Long? = null

    fun loadDuplicates(context: Context, force: Boolean = false) {
        if (!isStoragePermissionGranted(context)) {
            _uiState.value = DuplicateMediaUiState.PermissionRequired
            return
        }

        val currentVersion = mediaLibraryVersionTracker.version(MediaLibraryKind.AUDIOS)
        val isStale = scannedVersion != currentVersion
        if (!force && !isStale && _uiState.value is DuplicateMediaUiState.Content) return

        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.value = DuplicateMediaUiState.Loading
            _selectedPaths.value = emptySet()

            runCatching { getMediaFilesUseCase.getDuplicateAudios() }
                .onSuccess { groups ->
                    scannedVersion = currentVersion
                    _uiState.value = DuplicateMediaUiState.Content(groups)
                    if (_keepBestShots.value) selectDuplicatesKeepingBest(groups)
                }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    _uiState.value =
                        DuplicateMediaUiState.Error(e.message ?: "Something went wrong")
                }
        }
    }

    fun toggleSelection(path: String) {
        _keepBestShots.value = false
        _selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    fun setSelection(paths: Collection<String>, selected: Boolean) {
        _keepBestShots.value = false
        _selectedPaths.update { current ->
            if (selected) current + paths else current - paths.toSet()
        }
    }

    fun selectAll() {
        val groups = (_uiState.value as? DuplicateMediaUiState.Content)?.groups ?: return
        _keepBestShots.value = false
        _selectedPaths.value = groups.flatMap { group -> group.files.map { it.path } }.toSet()
    }

    fun clearSelection() {
        _keepBestShots.value = false
        _selectedPaths.value = emptySet()
    }

    fun setKeepBestShots(enabled: Boolean) {
        _keepBestShots.value = enabled
        val groups = (_uiState.value as? DuplicateMediaUiState.Content)?.groups ?: return
        if (enabled) selectDuplicatesKeepingBest(groups) else _selectedPaths.value = emptySet()
    }

    private fun selectDuplicatesKeepingBest(groups: List<DuplicateGroup>) {
        _selectedPaths.value = groups.flatMap { group ->
            val best = group.files.maxByOrNull { it.sizeInBytes } ?: return@flatMap emptyList()
            group.files.filter { it.path != best.path }.map { it.path }
        }.toSet()
    }

    fun deleteSelected(): Boolean {
        val paths = _selectedPaths.value.toList()
        return cleanerSession.start(CleanerOperationKind.AUDIOS, paths.size) { onProgress ->
            val result = deleteFilesUseCase(paths, onProgress)
            val deleted = result.deletedPaths.toHashSet()

            val content = _uiState.value as? DuplicateMediaUiState.Content
            if (content != null && deleted.isNotEmpty()) {
                val remainingGroups = content.groups
                    .map { group -> DuplicateGroup(group.files.filterNot { it.path in deleted }) }
                    .filter { it.count > 1 }
                _uiState.value = DuplicateMediaUiState.Content(remainingGroups)
            }
            _selectedPaths.update { it - deleted }
            result.toCleanResult()
        }
    }

    private fun isStoragePermissionGranted(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }
}
