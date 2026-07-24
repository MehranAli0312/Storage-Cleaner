package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.ImageCategory

sealed interface ImageCategoryUiState {

    @Keep
    data object Idle : ImageCategoryUiState

    @Keep
    data object Loading : ImageCategoryUiState

    @Keep
    data class Content(
        val categories: List<ImageCategory>,
        val scannedCount: Int = 0,
        val totalCount: Int = 0,
        val isPartial: Boolean = false,
    ) : ImageCategoryUiState {
        val isEmpty: Boolean get() = categories.isEmpty()
    }

    @Keep
    data class Error(val message: String) : ImageCategoryUiState

    @Keep
    data object PermissionRequired : ImageCategoryUiState
}
