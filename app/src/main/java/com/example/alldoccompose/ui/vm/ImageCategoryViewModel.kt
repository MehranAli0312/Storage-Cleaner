package com.example.alldoccompose.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.alldoccompose.domain.models.ImageCategory
import com.example.alldoccompose.domain.repo.ImageCategoryScanRepository
import com.example.alldoccompose.util.states.ImageCategoryUiState
import kotlinx.coroutines.flow.StateFlow

class ImageCategoryViewModel(
    private val imageCategoryScanRepository: ImageCategoryScanRepository,
) : ViewModel() {

    val uiState: StateFlow<ImageCategoryUiState> = imageCategoryScanRepository.uiState()

    fun ensureScan(context: Context, force: Boolean = false) {
        imageCategoryScanRepository.ensureScan(context, force)
    }

    fun getCategory(categoryId: String): ImageCategory? =
        imageCategoryScanRepository.getCategory(categoryId)
}
