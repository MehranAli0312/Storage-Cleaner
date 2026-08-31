package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.ProcessManagerApps
import com.example.alldoccompose.domain.usecase.GetAppsUseCase
import com.example.alldoccompose.ui.screens.states.ProcessManagerUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProcessManagerViewModel(
    private val getAppsUseCase: GetAppsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcessManagerUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var hasLoaded = false

    /** Scans once per screen session; returning from the stop flow must not rescan. */
    fun loadApps() {
        if (hasLoaded || loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val apps = try {
                getAppsUseCase.getProcessManagerApps()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ProcessManagerApps()
            }
            hasLoaded = true
            _uiState.update {
                it.copy(
                    installedApps = apps.installedApps,
                    systemApps = apps.systemApps,
                    vitalApps = apps.vitalApps,
                    isLoading = false,
                )
            }
        }
    }

    /** Drops apps stopped by the running flow without triggering another package scan. */
    fun removeStoppedApps(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                installedApps = state.installedApps.filterNot { it.packageName in packageNames },
                systemApps = state.systemApps.filterNot { it.packageName in packageNames },
                vitalApps = state.vitalApps.filterNot { it.packageName in packageNames },
            )
        }
    }
}
