package com.phone.cleaner.junk.remover.storage.boost.util.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup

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
