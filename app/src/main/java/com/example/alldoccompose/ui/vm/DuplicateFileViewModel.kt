package com.example.alldoccompose.ui.vm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.DuplicateDocumentGroup
import com.example.alldoccompose.domain.usecase.AllDocumentsUseCase
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.FileDeleter
import com.example.alldoccompose.util.states.DuplicateDocumentUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DuplicateFileViewModel(
    private val getAllDocumentsUseCase: AllDocumentsUseCase,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DuplicateDocumentUiState>(DuplicateDocumentUiState.Loading)
    val uiState: StateFlow<DuplicateDocumentUiState> = _uiState.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    private val _keepBestShots = MutableStateFlow(false)
    val keepBestShots: StateFlow<Boolean> = _keepBestShots.asStateFlow()

    private var scanJob: Job? = null

    fun loadDuplicates(context: Context, force: Boolean = false) {
        if (!force && _uiState.value is DuplicateDocumentUiState.Content) return

        if (!isStoragePermissionGranted(context)) {
            _uiState.value = DuplicateDocumentUiState.PermissionRequired
            return
        }

        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.value = DuplicateDocumentUiState.Loading
            _selectedPaths.value = emptySet()

            runCatching { getAllDocumentsUseCase.getDuplicateDocuments(context) }
                .onSuccess { groups ->
                    _uiState.value = DuplicateDocumentUiState.Content(groups)
                    if (_keepBestShots.value) selectDuplicatesKeepingBest(groups)
                }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    _uiState.value =
                        DuplicateDocumentUiState.Error(e.message ?: "Something went wrong")
                }
        }
    }

    fun toggleSelection(path: String) {
        _selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    fun selectAll() {
        val groups = (_uiState.value as? DuplicateDocumentUiState.Content)?.groups ?: return
        _selectedPaths.value = groups.flatMap { group -> group.files.map { it.path } }.toSet()
    }

    fun clearSelection() {
        _selectedPaths.value = emptySet()
    }

    fun setKeepBestShots(enabled: Boolean) {
        _keepBestShots.value = enabled
        val groups = (_uiState.value as? DuplicateDocumentUiState.Content)?.groups ?: return
        if (enabled) selectDuplicatesKeepingBest(groups) else _selectedPaths.value = emptySet()
    }

    /**
     * For each duplicate group keep the "best" copy (largest file) and mark the rest for deletion.
     */
    private fun selectDuplicatesKeepingBest(groups: List<DuplicateDocumentGroup>) {
        _selectedPaths.value = groups.flatMap { group ->
            val best = group.files.maxByOrNull { it.sizeInBytes } ?: return@flatMap emptyList()
            group.files.filter { it.path != best.path }.map { it.path }
        }.toSet()
    }

    fun deleteSelected(onDone: (DeleteResult) -> Unit = {}) {
        val paths = _selectedPaths.value.toList()
        if (paths.isEmpty()) return

        viewModelScope.launch {
            val result = FileDeleter.deleteFiles(paths)
            val deleted = result.deletedPaths.toHashSet()

            val content = _uiState.value as? DuplicateDocumentUiState.Content
            if (content != null && deleted.isNotEmpty()) {
                val remainingGroups = content.groups
                    .map { group ->
                        DuplicateDocumentGroup(group.files.filterNot { it.path in deleted })
                    }
                    .filter { it.count > 1 }
                _uiState.value = DuplicateDocumentUiState.Content(remainingGroups)
            }
            _selectedPaths.update { it - deleted }
            onDone(result)
        }
    }

    private fun isStoragePermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ).all { permission ->
                ContextCompat.checkSelfPermission(
                    context, permission
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}
