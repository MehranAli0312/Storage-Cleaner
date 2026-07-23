package com.example.alldoccompose.util.states.contact

import com.example.alldoccompose.domain.contact.model.ContactRecord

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
