package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState
import com.example.common.showLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppsViewModel(
    private val getAppsUseCase: GetAppsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppsUiState())
    val uiState = _uiState.asStateFlow()

    fun loadUserInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val apps = getAppsUseCase.getUserInstalledApps()
            showLog("loadUserInstalledApps: ${apps.size}")
            _uiState.update {
                it.copy(
                    installedApps = apps,
                    isLoading = false
                )
            }
        }
    }

    fun onUninstallFinished(app: AppInfo, onUninstalled: () -> Unit) {
        viewModelScope.launch {
            if (getAppsUseCase.isAppInstalled(app.packageName)) {
                loadUserInstalledApps()
            } else {
                onUninstalled()
            }
        }
    }
}
