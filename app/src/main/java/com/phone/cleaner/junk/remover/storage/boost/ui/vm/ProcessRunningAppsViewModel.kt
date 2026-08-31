package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.ProcessRunningUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProcessRunningAppsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProcessRunningUiState(
            remainingApps = ProcessManagerSession.selectedApps,
            totalCount = ProcessManagerSession.selectedApps.size,
        ),
    )
    val uiState = _uiState.asStateFlow()

    private var settingsOpenedAtMs = 0L
    private var ignoreBackUntilMs = 0L
    private var wasStoppedBeforeOpen = false
    private var resultHandledForPackage: String? = null

    fun onOpeningSettings(packageName: String, wasStoppedBefore: Boolean) {
        if (_uiState.value.isCompleted || _uiState.value.isAborted) return
        wasStoppedBeforeOpen = wasStoppedBefore
        resultHandledForPackage = null
        settingsOpenedAtMs = System.currentTimeMillis()
        ProcessManagerSession.currentTargetPackage = packageName
        ProcessManagerSession.wasStoppedBeforeOpen = wasStoppedBefore
        _uiState.update { it.copy(awaitingPackage = packageName) }
    }

    /** An immediate resume means App Info never actually surfaced — wait it out instead. */
    fun shouldHandleResume(): Boolean {
        val awaiting = _uiState.value.awaitingPackage ?: return false
        if (resultHandledForPackage == awaiting) return false
        val elapsed = System.currentTimeMillis() - settingsOpenedAtMs
        return elapsed >= MIN_SETTINGS_VISIBLE_MS
    }

    fun onSettingsResult(wasForceStopped: Boolean) {
        val awaiting = _uiState.value.awaitingPackage ?: return
        if (_uiState.value.isCompleted || _uiState.value.isAborted) return
        if (resultHandledForPackage == awaiting) return
        resultHandledForPackage = awaiting
        ignoreBackUntilMs = System.currentTimeMillis() + IGNORE_BACK_AFTER_RESUME_MS
        _uiState.update { it.copy(awaitingPackage = null) }

        val actuallyStopped = wasForceStopped || wasStoppedBeforeOpen
        advance(stopped = actuallyStopped)
    }

    /** The back press that dismissed App Info must not also cancel the run. */
    fun onBackPressed() {
        if (System.currentTimeMillis() < ignoreBackUntilMs) return
        if (_uiState.value.awaitingPackage != null) return
        abort()
    }

    fun abort() {
        if (_uiState.value.isCompleted || _uiState.value.isAborted) return
        ProcessManagerSession.isFlowActive = false
        ProcessManagerSession.currentTargetPackage = ""
        ProcessManagerSession.wasStoppedBeforeOpen = false
        _uiState.update { it.copy(isAborted = true, awaitingPackage = null) }
    }

    private fun advance(stopped: Boolean) {
        val processedApp = _uiState.value.currentApp
        val remaining = _uiState.value.remainingApps.drop(1)
        val processedCount = _uiState.value.processedCount + 1
        val stoppedCount = _uiState.value.stoppedCount + if (stopped) 1 else 0
        ProcessManagerSession.stoppedCount = stoppedCount
        if (stopped && processedApp != null) {
            ProcessManagerSession.markStopped(processedApp.packageName)
        }
        if (remaining.isEmpty()) {
            ProcessManagerSession.isFlowActive = false
            ProcessManagerSession.currentTargetPackage = ""
            _uiState.update {
                it.copy(
                    remainingApps = remaining,
                    processedCount = processedCount,
                    stoppedCount = stoppedCount,
                    isCompleted = true,
                    awaitingPackage = null,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    remainingApps = remaining,
                    processedCount = processedCount,
                    stoppedCount = stoppedCount,
                    awaitingPackage = null,
                )
            }
        }
    }

    override fun onCleared() {
        if (!_uiState.value.isCompleted) {
            ProcessManagerSession.isFlowActive = false
        }
        super.onCleared()
    }

    private companion object {
        const val MIN_SETTINGS_VISIBLE_MS = 250L
        const val IGNORE_BACK_AFTER_RESUME_MS = 1_200L
    }
}
