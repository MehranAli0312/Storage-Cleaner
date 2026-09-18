package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

internal class CleanerAutomationController(private val service: AccessibilityService) {

    private val settingsTexts = SettingsTexts(service)
    private val clearCacheAutomator = ClearCacheAutomator(service, settingsTexts)
    private val browserDataAutomator = BrowserDataAutomator(service, settingsTexts)
    private val overlay = AutomationProgressOverlay(service)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        scope.launch {
            CleanerAutomationSession.state.collect { state -> overlay.render(state) }
        }
    }

    val isActive: Boolean get() = CleanerAutomationSession.isFlowActive

    fun onEvent(event: AccessibilityEvent) {
        if (event.packageName == service.packageName) return
        when (CleanerAutomationSession.task) {
            CleanerAutomationTask.AppCache -> clearCacheAutomator.onEvent()
            CleanerAutomationTask.BrowserData -> browserDataAutomator.onEvent()
        }
    }

    fun release() {
        clearCacheAutomator.reset()
        browserDataAutomator.reset()
        overlay.hide()
        scope.cancel()
    }
}
