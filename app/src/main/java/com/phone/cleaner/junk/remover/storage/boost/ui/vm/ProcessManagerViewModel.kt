package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessManagerApps
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ProcessManagerPreferencesUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.ProcessManagerUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProcessManagerViewModel(
    private val getAppsUseCase: GetAppsUseCase,
    private val preferencesUseCase: ProcessManagerPreferencesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcessManagerUiState())
    val uiState = _uiState.asStateFlow()

    val skipStartIntro = preferencesUseCase.skipStartIntro().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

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
                // Vital apps are dropped rather than listed: the system will not stop them,
                // so a row for one is a row the user can do nothing with.
                it.copy(
                    apps = apps.installedApps + apps.systemApps,
                    isLoading = false,
                )
            }
        }
    }

    fun setSkipStartIntro() {
        viewModelScope.launch {
            preferencesUseCase.setSkipStartIntro(true)
        }
    }

    /** Drops apps stopped by the running flow without triggering another package scan. */
    fun removeStoppedApps(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            state.copy(apps = state.apps.filterNot { it.packageName in packageNames })
        }
    }
}
