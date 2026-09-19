package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessStopState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

internal class AutomationOverlayController(private val service: AccessibilityService) {

    private val overlay = AutomationProgressOverlay(service, onStopClick = ::stopByUser)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        scope.launch {
            combine(
                CleanerAutomationSession.state,
                ProcessManagerSession.state,
            ) { cleanerState, processState -> overlayState(cleanerState, processState) }
                .distinctUntilChanged()
                .collect { state -> overlay.render(state) }
        }
    }

    fun release() {
        overlay.hide()
        scope.cancel()
    }

    private fun stopByUser() {
        if (CleanerAutomationSession.isFlowActive) {
            CleanerAutomationSession.stopByUser()
            return
        }
        if (ProcessManagerSession.isFlowActive) {
            ProcessManagerSession.stopByUser()
            AccessibilityNodeActions.bringAppToFront(service)
        }
    }

    private fun overlayState(
        cleanerState: CleanerAutomationState,
        processState: ProcessStopState,
    ): AutomationOverlayState = when {
        cleanerState.isActive -> AutomationOverlayState(
            isVisible = true,
            messageRes = when (cleanerState.task) {
                CleanerAutomationTask.AppCache -> R.string.cleaning_app_cache_progress
                CleanerAutomationTask.BrowserData -> R.string.cleaning_browser_data_progress
            },
            currentPosition = cleanerState.currentPosition,
            totalCount = cleanerState.totalCount,
        )

        processState.isActive -> AutomationOverlayState(
            isVisible = true,
            messageRes = R.string.hibernating_app_progress,
            currentPosition = processState.currentPosition,
            totalCount = processState.totalCount,
        )

        else -> AutomationOverlayState()
    }
}
