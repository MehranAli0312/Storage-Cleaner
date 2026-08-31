package com.phone.cleaner.junk.remover.storage.boost.util.states.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.DuplicateContactGroup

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
