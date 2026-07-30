package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.SortByAiCategory

sealed interface SortByAiUiState {

    @Keep
    data object Idle : SortByAiUiState

    @Keep
    data object Loading : SortByAiUiState

    @Keep
    data class Content(
        val categories: List<SortByAiCategory>,
        val scannedCount: Int = 0,
        val totalCount: Int = 0,
        val isPartial: Boolean = false,
    ) : SortByAiUiState {
        val isEmpty: Boolean get() = categories.isEmpty()
    }

    @Keep
    data class Error(val message: String) : SortByAiUiState

    @Keep
    data object PermissionRequired : SortByAiUiState
}
