package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.data.local.PackageChangeVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUninstallQueue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppsViewModel(
    private val getAppsUseCase: GetAppsUseCase,
    private val packageChangeVersionTracker: PackageChangeVersionTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppsUiState>(AppsUiState.Loading)
    val uiState: StateFlow<AppsUiState> = _uiState.asStateFlow()

    private val _uninstallQueue = MutableStateFlow<AppUninstallQueue?>(null)
    val uninstallQueue: StateFlow<AppUninstallQueue?> = _uninstallQueue.asStateFlow()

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

    fun startUninstall(apps: List<AppInfo>) {
        val targets = apps.filter { it.packageName.isNotEmpty() }.distinctBy { it.packageName }
        if (targets.isEmpty() || _uninstallQueue.value != null) return
        _uninstallQueue.value = AppUninstallQueue(apps = targets)
    }

    fun onUninstallLaunched() {
        _uninstallQueue.update { it?.copy(isAwaitingResult = true) }
    }

    fun stopAfterCurrent() {
        _uninstallQueue.update { it?.copy(stopRequested = true) }
    }

    fun onUninstallResult(onFinished: (removedCount: Int, freedBytes: Long) -> Unit) {
        val app = _uninstallQueue.value?.current ?: return
        viewModelScope.launch {
            val removed = !getAppsUseCase.isAppInstalled(app.packageName)
            val queue = _uninstallQueue.value ?: return@launch
            val advanced = queue.copy(
                currentIndex = queue.currentIndex + 1,
                isAwaitingResult = false,
                removedPackages = if (removed) queue.removedPackages + app.packageName else queue.removedPackages,
            )
            if (!advanced.isFinished) {
                _uninstallQueue.value = advanced
                return@launch
            }
            _uninstallQueue.value = null
            dropApps(advanced.removedPackages)
            onFinished(advanced.removedCount, advanced.freedBytes)
        }
    }

    private fun dropApps(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        val content = _uiState.value as? AppsUiState.Content ?: return
        _uiState.value = AppsUiState.Content(
            content.apps.filterNot { it.packageName in packageNames },
        )
    }
}
