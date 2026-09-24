package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.DuplicateContactGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactFeatureUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.DuplicateContactsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

open class DuplicateContactsViewModel(
    private val getContactFeatureUseCase: GetContactFeatureUseCase,
    private val deleteContactsUseCase: DeleteContactsUseCase,
    private val cleanerSession: CleanerSession,
    private val featureFilter: ContactFeatureFilter,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DuplicateContactsUiState>(
        DuplicateContactsUiState.Content(groups = emptyList(), isScanning = false),
    )
    val uiState: StateFlow<DuplicateContactsUiState> = _uiState.asStateFlow()

    private val _selectedContactIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedContactIds: StateFlow<Set<Long>> = _selectedContactIds.asStateFlow()

    private val _keepOnePerGroup = MutableStateFlow(false)
    val keepOnePerGroup: StateFlow<Boolean> = _keepOnePerGroup.asStateFlow()

    private var scanJob: Job? = null
    private var loadedVersion: Long? = null

    fun loadDuplicates(context: Context, force: Boolean = false) {
        val current = _uiState.value
        val content = current as? DuplicateContactsUiState.Content
        val currentVersion = getContactFeatureUseCase.dataVersion
        if (ContactFeatureLoadPolicy.shouldSkipReload(
                force = force,
                hasLoadedData = content?.groups?.isNotEmpty() == true,
                isScanning = content?.isScanning == true,
                loadedVersion = loadedVersion,
                currentVersion = currentVersion,
            )
        ) {
            return
        }

        if (ContactFeatureLoadPolicy.permissionDenied(context)) {
            _uiState.value = DuplicateContactsUiState.PermissionRequired
            return
        }

        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.value = DuplicateContactsUiState.Content(
                groups = content?.groups.orEmpty(),
                isScanning = true,
            )
            _selectedContactIds.value = emptySet()

            getContactFeatureUseCase.observe(featureFilter, forceRefresh = force)
                .catch { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = DuplicateContactsUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
                .collect { progress ->
                    val groups =
                        (progress.result as? ContactFeatureResult.DuplicateGroups)?.groups.orEmpty()
                    if (!progress.isScanning) loadedVersion = currentVersion
                    _uiState.value = DuplicateContactsUiState.Content(
                        groups = groups,
                        isScanning = progress.isScanning,
                    )
                    if (!progress.isScanning && _keepOnePerGroup.value) {
                        selectDuplicatesKeepingOne(groups)
                    }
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
        val groups = contentGroups() ?: return
        _selectedContactIds.value = if (selected) {
            groups.flatMap { group -> group.contacts.map { it.id } }.toSet()
        } else {
            emptySet()
        }
    }

    fun setKeepOnePerGroup(enabled: Boolean) {
        _keepOnePerGroup.value = enabled
        val groups = contentGroups() ?: return
        if (enabled) {
            selectDuplicatesKeepingOne(groups)
        } else {
            _selectedContactIds.value = emptySet()
        }
    }

    fun deleteSelected(context: Context): Boolean {
        val ids = _selectedContactIds.value
        if (ids.isEmpty()) return false

        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = DuplicateContactsUiState.PermissionRequired
            return false
        }

        return cleanerSession.start(CleanerOperationKind.CONTACTS, ids.size) { onProgress ->
            val result = deleteContactsUseCase(ids, onProgress)

            val content = _uiState.value as? DuplicateContactsUiState.Content
            if (content != null && result.deletedCount > 0) {
                val remainingGroups = content.groups
                    .map { group ->
                        DuplicateContactGroup(
                            groupKey = group.groupKey,
                            displayLabel = group.displayLabel,
                            contacts = group.contacts.filterNot { it.id in result.deletedIds },
                        )
                    }
                    .filter { it.count > 1 }
                _uiState.value = DuplicateContactsUiState.Content(
                    groups = remainingGroups,
                    isScanning = false,
                )
            }

            if (result.deletedCount > 0) loadedVersion = getContactFeatureUseCase.dataVersion

            _selectedContactIds.update { it - result.deletedIds }
            result.toCleanResult()
        }
    }

    private fun selectDuplicatesKeepingOne(groups: List<DuplicateContactGroup>) {
        _selectedContactIds.value = groups.flatMap { group ->
            group.contacts.drop(1).map { it.id }
        }.toSet()
    }

    private fun contentGroups(): List<DuplicateContactGroup>? {
        return (_uiState.value as? DuplicateContactsUiState.Content)?.groups
    }
}
