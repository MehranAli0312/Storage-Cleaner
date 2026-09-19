package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

internal class CleanerAutomationController(private val service: AccessibilityService) {

    private val settingsTexts = SettingsTexts(service)
    private val clearCacheAutomator = ClearCacheAutomator(service, settingsTexts)
    private val browserDataAutomator = BrowserDataAutomator(service, settingsTexts)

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
    }
}
