package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactBackupDetailUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.RestoreContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactBackupDetailUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactBackupDetailViewModel(
    private val getContactBackupDetailUseCase: GetContactBackupDetailUseCase,
    private val restoreContactBackupUseCase: RestoreContactBackupUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactBackupDetailUiState>(
        ContactBackupDetailUiState.Loading,
    )
    val uiState: StateFlow<ContactBackupDetailUiState> = _uiState.asStateFlow()

    fun load(context: Context, backupId: String) {
        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactBackupDetailUiState.PermissionRequired
            return
        }

        viewModelScope.launch {
            _uiState.value = ContactBackupDetailUiState.Loading
            runCatching { getContactBackupDetailUseCase(backupId) }
                .onSuccess { detail ->
                    _uiState.value = if (detail == null) {
                        ContactBackupDetailUiState.NotFound
                    } else {
                        ContactBackupDetailUiState.Content(
                            summary = detail.summary,
                            contacts = detail.contacts,
                        )
                    }
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = ContactBackupDetailUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }

    fun restore(context: Context, backupId: String, onDone: (restoredCount: Int) -> Unit) {
        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactBackupDetailUiState.PermissionRequired
            return
        }

        val content = _uiState.value as? ContactBackupDetailUiState.Content ?: return
        if (content.isRestoring) return

        _uiState.value = content.copy(isRestoring = true)

        viewModelScope.launch {
            runCatching { restoreContactBackupUseCase(backupId) }
                .onSuccess { result ->
                    val latest = _uiState.value as? ContactBackupDetailUiState.Content
                    if (latest != null) {
                        _uiState.value = latest.copy(isRestoring = false)
                    }
                    onDone(result.restoredCount)
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = content.copy(isRestoring = false)
                    _uiState.value = ContactBackupDetailUiState.Error(
                        error.message ?: "Restore failed",
                    )
                }
        }
    }
}
