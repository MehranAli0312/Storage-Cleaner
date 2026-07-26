package com.example.alldoccompose.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.ImageCategory
import com.example.alldoccompose.domain.repo.ImageCategoryScanRepository
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.states.ImageCategoryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ImageCategoryViewModel(
    private val imageCategoryScanRepository: ImageCategoryScanRepository,
) : ViewModel() {

    val uiState: StateFlow<ImageCategoryUiState> = imageCategoryScanRepository.uiState()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    fun ensureScan(context: Context, force: Boolean = false) {
        imageCategoryScanRepository.ensureScan(context, force)
    }

    fun getCategory(categoryId: String): ImageCategory? =
        imageCategoryScanRepository.getCategory(categoryId)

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

    fun deleteSelected(onDone: (DeleteResult) -> Unit = {}) {
        val paths = _selectedPaths.value.toList()
        if (paths.isEmpty()) return

        viewModelScope.launch {
            val result = imageCategoryScanRepository.deleteFiles(paths)
            _selectedPaths.update { it - result.deletedPaths.toSet() }
            onDone(result)
        }
    }
}
