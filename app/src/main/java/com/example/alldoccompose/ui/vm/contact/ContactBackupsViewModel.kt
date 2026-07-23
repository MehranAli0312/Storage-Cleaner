package com.example.alldoccompose.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.contact.usecase.CreateContactBackupUseCase
import com.example.alldoccompose.domain.contact.usecase.ListContactBackupsUseCase
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.AppPermissionChecker
import com.example.alldoccompose.util.states.contact.ContactBackupsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactBackupsViewModel(
    private val listContactBackupsUseCase: ListContactBackupsUseCase,
    private val createContactBackupUseCase: CreateContactBackupUseCase,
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
