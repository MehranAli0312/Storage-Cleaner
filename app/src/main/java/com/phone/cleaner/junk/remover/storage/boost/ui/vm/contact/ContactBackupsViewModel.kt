package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.CreateContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.ListContactBackupsUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactBackupsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactBackupsViewModel(
    private val listContactBackupsUseCase: ListContactBackupsUseCase,
    private val createContactBackupUseCase: CreateContactBackupUseCase,
    private val deleteContactBackupUseCase: DeleteContactBackupUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactBackupsUiState>(
        ContactBackupsUiState.Content(backups = emptyList()),
    )
    val uiState: StateFlow<ContactBackupsUiState> = _uiState.asStateFlow()

    fun load(context: Context) {
        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactBackupsUiState.PermissionRequired
            return
        }

        viewModelScope.launch {
            runCatching { listContactBackupsUseCase() }
                .onSuccess { backups ->
                    _uiState.value = ContactBackupsUiState.Content(backups = backups)
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = ContactBackupsUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }

    /**
     * Deletes one saved backup. The list is re-read from the store afterwards so the row and the
     * "N Backups" header can never drift apart from what is actually on disk.
     */
    fun deleteBackup(backupId: String, onDeleted: () -> Unit = {}) {
        val current = _uiState.value as? ContactBackupsUiState.Content ?: return
        if (current.deletingBackupId != null) return

        _uiState.value = current.copy(deletingBackupId = backupId)

        viewModelScope.launch {
            runCatching {
                deleteContactBackupUseCase(backupId)
                listContactBackupsUseCase()
            }
                .onSuccess { backups ->
                    _uiState.value = ContactBackupsUiState.Content(
                        backups = backups,
                        isCreating = current.isCreating,
                        deletingBackupId = null,
                    )
                    onDeleted()
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = current.copy(deletingBackupId = null)
                }
        }
    }

    fun createBackup(context: Context, onCreated: (String) -> Unit = {}) {
        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactBackupsUiState.PermissionRequired
            return
        }

        val current = _uiState.value as? ContactBackupsUiState.Content ?: return
        if (current.isCreating) return

        _uiState.value = current.copy(isCreating = true)

        viewModelScope.launch {
            runCatching { createContactBackupUseCase() }
                .onSuccess { summary ->
                    _uiState.value = ContactBackupsUiState.Content(
                        backups = listContactBackupsUseCase(),
                        isCreating = false,
                    )
                    onCreated(summary.id)
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = ContactBackupsUiState.Content(
                        backups = current.backups,
                        isCreating = false,
                    )
                    _uiState.value = ContactBackupsUiState.Error(
                        error.message ?: "Backup failed",
                    )
                }
        }
    }
}
