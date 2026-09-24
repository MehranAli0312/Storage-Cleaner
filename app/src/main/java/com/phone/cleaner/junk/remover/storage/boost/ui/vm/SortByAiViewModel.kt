package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SortByAiCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SortByAiRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SortByAiViewModel(
    private val sortByAiRepository: SortByAiRepository,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    val uiState: StateFlow<SortByAiUiState> = sortByAiRepository.uiState()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    fun ensureScan(context: Context, force: Boolean = false) {
        sortByAiRepository.ensureScan(context, force)
    }

    fun getCategory(categoryId: String): SortByAiCategory? =
        sortByAiRepository.getCategory(categoryId)

    fun toggleSelection(path: String) {
        _selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    fun selectAll(categoryId: String) {
        val category = getCategory(categoryId) ?: return
        _selectedPaths.update { it + category.files.map { f -> f.path } }
    }

    fun clearSelection() {
        _selectedPaths.value = emptySet()
    }

    fun deleteSelected(): Boolean {
        val paths = _selectedPaths.value.toList()
        return cleanerSession.start(CleanerOperationKind.PHOTOS, paths.size) { onProgress ->
            val result = sortByAiRepository.deleteFiles(paths, onProgress)
            _selectedPaths.update { it - result.deletedPaths.toSet() }
            result.toCleanResult()
        }
    }
}
