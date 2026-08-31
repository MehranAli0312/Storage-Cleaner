package com.phone.cleaner.junk.remover.storage.boost.util.states.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts

sealed interface ContactsHubUiState {
    data object PermissionRequired : ContactsHubUiState
    data class Content(
        val counts: ContactHubCounts,
        val isRefreshing: Boolean = false,
    ) : ContactsHubUiState

    data class Error(val message: String) : ContactsHubUiState
}
