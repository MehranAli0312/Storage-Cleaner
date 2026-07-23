package com.example.alldoccompose.util.states.contact

import com.example.alldoccompose.domain.contact.model.DuplicateContactGroup

sealed interface DuplicateContactsUiState {
    data object PermissionRequired : DuplicateContactsUiState
    data class Content(
        val groups: List<DuplicateContactGroup>,
        val isScanning: Boolean = false,
    ) : DuplicateContactsUiState {
        val isEmpty: Boolean get() = groups.isEmpty() && !isScanning
    }

    data class Error(val message: String) : DuplicateContactsUiState
}
