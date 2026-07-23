package com.example.alldoccompose.util.states.contact

import com.example.alldoccompose.domain.contact.model.ContactHubCounts

sealed interface ContactsHubUiState {
    data object PermissionRequired : ContactsHubUiState
    data class Content(
        val counts: ContactHubCounts,
        val isRefreshing: Boolean = false,
    ) : ContactsHubUiState

    data class Error(val message: String) : ContactsHubUiState
}
