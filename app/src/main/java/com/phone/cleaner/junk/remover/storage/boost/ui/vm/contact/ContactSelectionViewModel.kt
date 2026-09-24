package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactFeatureUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactListUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

open class ContactSelectionViewModel(
    private val getContactFeatureUseCase: GetContactFeatureUseCase,
    private val deleteContactsUseCase: DeleteContactsUseCase,
    private val cleanerSession: CleanerSession,
    private val featureFilter: ContactFeatureFilter,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactListUiState>(
        ContactListUiState.Content(contacts = emptyList(), isScanning = false),
    )
    val uiState: StateFlow<ContactListUiState> = _uiState.asStateFlow()

    private val _selectedContactIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedContactIds: StateFlow<Set<Long>> = _selectedContactIds.asStateFlow()

    private var loadJob: Job? = null
    private var loadedVersion: Long? = null

    fun loadContacts(context: Context, force: Boolean = false) {
        val current = _uiState.value
        val content = current as? ContactListUiState.Content
        val currentVersion = getContactFeatureUseCase.dataVersion
        if (ContactFeatureLoadPolicy.shouldSkipReload(
                force = force,
                hasLoadedData = content?.contacts?.isNotEmpty() == true,
                isScanning = content?.isScanning == true,
                loadedVersion = loadedVersion,
                currentVersion = currentVersion,
            )
        ) {
            return
        }

        if (ContactFeatureLoadPolicy.permissionDenied(context)) {
            _uiState.value = ContactListUiState.PermissionRequired
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ContactListUiState.Content(
                contacts = content?.contacts.orEmpty(),
                isScanning = true,
            )
            _selectedContactIds.value = emptySet()

            getContactFeatureUseCase.observe(featureFilter, forceRefresh = force)
                .catch { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = ContactListUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
                .collect { progress ->
                    val contacts =
                        (progress.result as? ContactFeatureResult.Contacts)?.contacts.orEmpty()
                    if (!progress.isScanning) loadedVersion = currentVersion
                    _uiState.value = ContactListUiState.Content(
                        contacts = contacts,
                        isScanning = progress.isScanning,
                    )
                }
        }
    }

    fun toggleSelection(contactId: Long) {
        _selectedContactIds.update { current ->
            if (contactId in current) current - contactId else current + contactId
        }
    }

    fun clearSelection() {
        _selectedContactIds.value = emptySet()
    }

    fun setSelectAll(selected: Boolean) {
        val contacts = contentContacts() ?: return
        _selectedContactIds.value = if (selected) {
            contacts.map { it.id }.toSet()
        } else {
            emptySet()
        }
    }

    fun deleteSelected(context: Context): Boolean {
        val ids = _selectedContactIds.value
        if (ids.isEmpty()) return false

        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactListUiState.PermissionRequired
            return false
        }

        return cleanerSession.start(CleanerOperationKind.CONTACTS, ids.size) { onProgress ->
            val result = deleteContactsUseCase(ids, onProgress)

            val content = _uiState.value as? ContactListUiState.Content
            if (content != null && result.deletedCount > 0) {
                val remaining = content.contacts.filterNot { it.id in result.deletedIds }
                _uiState.value = ContactListUiState.Content(
                    contacts = remaining,
                    isScanning = false,
                )
            }

            if (result.deletedCount > 0) loadedVersion = getContactFeatureUseCase.dataVersion

            _selectedContactIds.update { it - result.deletedIds }
            result.toCleanResult()
        }
    }

    private fun contentContacts(): List<ContactRecord>? {
        return (_uiState.value as? ContactListUiState.Content)?.contacts
    }
}
