package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.DuplicateDocumentGroup

sealed interface DuplicateDocumentUiState {

    @Keep
    data object Loading : DuplicateDocumentUiState

    @Keep
    data class Content(val groups: List<DuplicateDocumentGroup>) : DuplicateDocumentUiState {
        val isEmpty: Boolean get() = groups.isEmpty()
    }

    @Keep
    data class Error(val message: String) : DuplicateDocumentUiState

    @Keep
    data object PermissionRequired : DuplicateDocumentUiState
}
