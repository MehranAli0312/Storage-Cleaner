package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactHubCountsUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactsHubUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactsHubViewModel(
    private val getContactHubCountsUseCase: GetContactHubCountsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactsHubUiState>(
        ContactsHubUiState.Content(counts = ContactHubCounts(), isRefreshing = true),
    )
    val uiState: StateFlow<ContactsHubUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var loadedVersion: Long? = null

    fun loadHub(context: Context, force: Boolean = false) {
        if (!AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            _uiState.value = ContactsHubUiState.PermissionRequired
            return
        }

        if (!force && loadJob?.isActive == true) return

        val currentVersion = getContactHubCountsUseCase.dataVersion
        if (!force &&
            loadedVersion == currentVersion &&
            _uiState.value is ContactsHubUiState.Content
        ) {
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { state ->
                when (state) {
                    is ContactsHubUiState.Content -> state.copy(isRefreshing = true)
                    else -> ContactsHubUiState.Content(
                        counts = ContactHubCounts(),
                        isRefreshing = true,
                    )
                }
            }

            runCatching { getContactHubCountsUseCase(forceRefresh = force) }
                .onSuccess { counts ->
                    loadedVersion = currentVersion
                    _uiState.value = ContactsHubUiState.Content(
                        counts = counts,
                        isRefreshing = false,
                    )
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = ContactsHubUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }
}
