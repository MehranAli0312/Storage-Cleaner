package com.phone.cleaner.junk.remover.storage.boost.util.states.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary

sealed interface ContactBackupsUiState {
    data object PermissionRequired : ContactBackupsUiState
    data class Content(
        val backups: List<ContactBackupSummary>,
        val isCreating: Boolean = false,
        /** Id of the backup currently being deleted, so only that row shows progress. */
        val deletingBackupId: String? = null,
    ) : ContactBackupsUiState

    data class Error(val message: String) : ContactBackupsUiState
}

sealed interface ContactBackupDetailUiState {
    data object Loading : ContactBackupDetailUiState
    data object PermissionRequired : ContactBackupDetailUiState
    data class Content(
        val summary: ContactBackupSummary,
        val contacts: List<BackedUpContact>,
        val isRestoring: Boolean = false,
    ) : ContactBackupDetailUiState

    data object NotFound : ContactBackupDetailUiState
    data class Error(val message: String) : ContactBackupDetailUiState
}
