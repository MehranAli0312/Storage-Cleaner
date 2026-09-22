package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.data.local.PackageChangeVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppsViewModel(
    private val getAppsUseCase: GetAppsUseCase,
    private val packageChangeVersionTracker: PackageChangeVersionTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppsUiState>(AppsUiState.Loading)
    val uiState: StateFlow<AppsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    private var loadedVersion: Long? = null

    fun loadUserInstalledApps(force: Boolean = false) {
        if (!getAppsUseCase.isUsageAccessGranted()) {
            _uiState.value = AppsUiState.UsageAccessRequired
            return
        }

        val currentVersion = packageChangeVersionTracker.version
        val isStale = loadedVersion != currentVersion
        if (!force && !isStale && _uiState.value is AppsUiState.Content) return

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (_uiState.value !is AppsUiState.Content) {
                _uiState.value = AppsUiState.Loading
            }

            runCatching { getAppsUseCase.getUserInstalledApps() }
                .onSuccess { apps ->
                    loadedVersion = currentVersion
                    _uiState.value = AppsUiState.Content(apps)
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _uiState.value = AppsUiState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }

    fun onUninstallFinished(app: AppInfo, onUninstalled: () -> Unit) {
        viewModelScope.launch {
            if (getAppsUseCase.isAppInstalled(app.packageName)) {
                loadUserInstalledApps(force = true)
            } else {
                dropApp(app.packageName)
                onUninstalled()
            }
        }
    }

    private fun dropApp(packageName: String) {
        val content = _uiState.value as? AppsUiState.Content ?: return
        _uiState.value = AppsUiState.Content(
            content.apps.filterNot { it.packageName == packageName },
        )
    }
}
