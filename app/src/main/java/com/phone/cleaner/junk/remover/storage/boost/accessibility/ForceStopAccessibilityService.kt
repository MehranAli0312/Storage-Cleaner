package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAccessibility
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession

/**
 * Drives the App Info screen for Process Manager's Automatic Mode: taps Force stop, confirms
 * the system dialog, then returns to the app. Every action is gated on an active
 * [ProcessManagerSession] so the service stays inert outside the stop flow.
 */
class ForceStopAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var forceStopClicked = false
    private var forceStopWasEnabled = false
    private var lastActionAtMs = 0L
    private var lastTargetPackage = ""
    private var closingAppInfo = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!ProcessManagerSession.isFlowActive) {
            resetSessionState()
            return
        }
        if (event.packageName == packageName) return

        val targetPackage = ProcessManagerSession.currentTargetPackage
        if (targetPackage.isBlank()) return
        if (targetPackage != lastTargetPackage) {
            handler.removeCallbacksAndMessages(null)
            lastTargetPackage = targetPackage
            forceStopClicked = false
            forceStopWasEnabled = false
            closingAppInfo = false
        }

        val now = System.currentTimeMillis()
        if (now - lastActionAtMs < MIN_ACTION_GAP_MS) return

        val root = rootInActiveWindow ?: return
        if (root.packageName == packageName) return

        if (ProcessManagerAccessibility.isAutomaticClickAllowed()) {
            if (!forceStopClicked) {
                if (clickNodeByTexts(root, FORCE_STOP_TEXTS)) {
                    forceStopClicked = true
                    lastActionAtMs = now
                    return
                }
            } else if (clickPositiveButton(root) || clickNodeByTexts(root, CONFIRM_TEXTS)) {
                lastActionAtMs = now
                forceStopClicked = false
                closeAppInfo()
                return
            }
        }

        if (ProcessManagerAccessibility.isCloseAppInfoAllowed() && shouldCloseAppInfo(root)) {
            lastActionAtMs = now
            closeAppInfo()
        }
    }

    override fun onInterrupt() = Unit

    private fun shouldCloseAppInfo(root: AccessibilityNodeInfo): Boolean {
        if (closingAppInfo) return false
        return forceStopClicked || forceStopButtonBecameDisabled(root)
    }

    /** A greyed-out Force stop button means the app is already stopped — nothing left to do. */
    private fun forceStopButtonBecameDisabled(root: AccessibilityNodeInfo): Boolean {
        val node = findFirstNode(root, FORCE_STOP_TEXTS) ?: return false
        if (node.isEnabled) {
            forceStopWasEnabled = true
            return false
        }
        return forceStopWasEnabled
    }

    private fun closeAppInfo() {
        if (closingAppInfo) return
        closingAppInfo = true
        val target = lastTargetPackage
        handler.postDelayed({
            if (!ProcessManagerSession.isFlowActive) return@postDelayed
            if (ProcessManagerSession.currentTargetPackage != target) return@postDelayed
            bringOurAppToFront()
        }, CLOSE_APP_INFO_DELAY_MS)
    }

    private fun bringOurAppToFront() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    private fun resetSessionState() {
        handler.removeCallbacksAndMessages(null)
        forceStopClicked = false
        forceStopWasEnabled = false
        lastTargetPackage = ""
        closingAppInfo = false
    }

    private fun clickNodeByTexts(root: AccessibilityNodeInfo, texts: List<String>): Boolean {
        texts.forEach { text ->
            val matches = root.findAccessibilityNodeInfosByText(text).orEmpty()
            matches.forEach { node ->
                if (performClick(node)) return true
            }
        }
        return false
    }

    private fun findFirstNode(
        root: AccessibilityNodeInfo,
        texts: List<String>,
    ): AccessibilityNodeInfo? {
        texts.forEach { text ->
            val match = root.findAccessibilityNodeInfosByText(text).orEmpty().firstOrNull()
            if (match != null) return match
        }
        return null
    }

    private fun clickPositiveButton(root: AccessibilityNodeInfo): Boolean {
        val buttons = root.findAccessibilityNodeInfosByViewId("android:id/button1").orEmpty()
        return buttons.any { performClick(it) }
    }

    /** The label itself is rarely clickable; walk up until a clickable ancestor is found. */
    private fun performClick(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return false
    }

    private companion object {
        const val MIN_ACTION_GAP_MS = 400L
        const val CLOSE_APP_INFO_DELAY_MS = 400L

        val FORCE_STOP_TEXTS = listOf(
            "Force stop",
            "Force Stop",
            "FORCE STOP",
        )
        val CONFIRM_TEXTS = listOf(
            "OK",
            "Ok",
        )
    }
}
