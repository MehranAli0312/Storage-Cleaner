package com.phone.cleaner.junk.remover.storage.boost.util.states.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord

sealed interface ContactListUiState {
    data object PermissionRequired : ContactListUiState
    data class Content(
        val contacts: List<ContactRecord>,
        val isScanning: Boolean = false,
    ) : ContactListUiState {
        val isEmpty: Boolean get() = contacts.isEmpty() && !isScanning
    }

    data class Error(val message: String) : ContactListUiState
}
