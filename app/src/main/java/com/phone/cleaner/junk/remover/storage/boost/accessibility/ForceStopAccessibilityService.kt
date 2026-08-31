package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAccessibility
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession

/**
 * Drives the App Info screen for Process Manager: taps Force stop, confirms the system dialog and
 * then opens App Info for the next app of the run without leaving Settings. Our app is only brought
 * back to the front once the whole selection is done.
 *
 * The work runs on a poll rather than purely on accessibility events: some skins (Samsung's among
 * them) settle App Info without emitting another event, so a listener that only reacts to events
 * can sit on a ready page and never press anything. Each tick re-reads the current windows, and the
 * package's own stopped flag — not the click — is what decides whether an app counts as stopped.
 */
class ForceStopAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable { onTick() }

    private var activePackage = ""
    private var forceStopClicks = 0
    private var sawEnabledForceStop = false
    private var lastClickAtMs = 0L
    private var deadlineAtMs = 0L
    private var finishing = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!ProcessManagerSession.isFlowActive) {
            resetSessionState()
            return
        }
        if (event.packageName == packageName) return

        val targetPackage = ProcessManagerSession.currentTargetPackage
        if (targetPackage.isBlank()) return
        if (targetPackage != activePackage) {
            beginTarget(targetPackage)
        } else if (!finishing) {
            // A fresh event means the page moved on; look at it right away.
            scheduleTick(TICK_INTERVAL_MS)
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        resetSessionState()
        return super.onUnbind(intent)
    }

    private fun beginTarget(packageName: String) {
        activePackage = packageName
        forceStopClicks = 0
        sawEnabledForceStop = false
        lastClickAtMs = 0L
        finishing = false
        deadlineAtMs = System.currentTimeMillis() + TARGET_TIMEOUT_MS
        scheduleTick(FIRST_TICK_DELAY_MS)
    }

    private fun scheduleTick(delayMs: Long) {
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, delayMs)
    }

    private fun onTick() {
        if (!ProcessManagerSession.isFlowActive) {
            resetSessionState()
            return
        }
        val targetPackage = ProcessManagerSession.currentTargetPackage
        if (targetPackage.isBlank()) return
        if (targetPackage != activePackage) {
            beginTarget(targetPackage)
            return
        }
        if (finishing || !ProcessManagerAccessibility.isAutomaticClickAllowed()) return

        // The package's own flag is the only reliable proof, on any skin.
        if (ProcessManagerAppActions.isForceStopped(this, activePackage)) {
            finishCurrent(stopped = true)
            return
        }
        val now = System.currentTimeMillis()
        if (now >= deadlineAtMs) {
            finishCurrent(stopped = false)
            return
        }

        val roots = readableRoots()
        // The confirmation only matters once we asked for it; before that the same labels on the
        // page itself would be clicked as if they were a dialog.
        if (forceStopClicks > 0 && now - lastClickAtMs >= CONFIRM_GAP_MS) {
            val confirm = roots.firstNotNullOfOrNull { findConfirmButton(it) }
            if (confirm != null && performClick(confirm)) {
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        }

        val forceStop = roots.firstNotNullOfOrNull { findForceStopNode(it) }
        if (forceStop != null) {
            if (isUsable(forceStop)) {
                sawEnabledForceStop = true
                if (forceStopClicks < MAX_FORCE_STOP_CLICKS &&
                    now - lastClickAtMs >= CLICK_RETRY_GAP_MS &&
                    performClick(forceStop)
                ) {
                    forceStopClicks++
                    lastClickAtMs = now
                    scheduleTick(VERIFY_DELAY_MS)
                    return
                }
            } else if (sawEnabledForceStop || forceStopClicks > 0) {
                // A greyed-out Force stop button means the app is already stopped.
                finishCurrent(stopped = true)
                return
            }
        }

        scheduleTick(TICK_INTERVAL_MS)
    }

    /** Books the current app as handled and hands Settings straight over to the next one. */
    private fun finishCurrent(stopped: Boolean) {
        if (finishing) return
        finishing = true
        handler.removeCallbacks(tick)
        val handledPackage = activePackage

        handler.postDelayed({
            if (!ProcessManagerSession.isFlowActive) return@postDelayed
            if (ProcessManagerSession.currentTargetPackage != handledPackage) return@postDelayed

            val confirmed = stopped || ProcessManagerAppActions.isForceStopped(this, handledPackage)
            val next = ProcessManagerSession.completeCurrent(stopped = confirmed)
            if (next == null) {
                resetSessionState()
                bringOurAppToFront()
            } else {
                openAppInfo(next.packageName)
            }
        }, STEP_DELAY_MS)
    }

    /** Replaces the App Info page we are done with, so Settings never stacks up behind us. */
    private fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
        runCatching { startActivity(intent) }
            .onSuccess { beginTarget(packageName) }
            .onFailure {
                ProcessManagerSession.abort()
                bringOurAppToFront()
            }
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
        handler.removeCallbacks(tick)
        activePackage = ""
        forceStopClicks = 0
        sawEnabledForceStop = false
        lastClickAtMs = 0L
        deadlineAtMs = 0L
        finishing = false
    }

    /**
     * The focused window first: a confirmation dialog is its own window, and reading the page
     * behind it would tap a Force stop button the dialog is already asking about. Other windows
     * are only consulted when nothing is focused.
     */
    private fun readableRoots(): List<AccessibilityNodeInfo> {
        val active = rootInActiveWindow
        if (active != null && active.packageName != packageName) return listOf(active)

        return runCatching { windows }.getOrNull()
            ?.mapNotNull { window -> runCatching { window.root }.getOrNull() }
            ?.filter { it.packageName != packageName }
            .orEmpty()
    }

    private fun findForceStopNode(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        FORCE_STOP_VIEW_IDS.forEach { viewId ->
            val match = root.findAccessibilityNodeInfosByViewId(viewId).orEmpty().firstOrNull()
            if (match != null) return match
        }
        // Prefer a real button: the same label also shows up as a dialog title on some skins.
        val matches = FORCE_STOP_TEXTS.flatMap { text ->
            root.findAccessibilityNodeInfosByText(text).orEmpty()
        }
        return matches.firstOrNull { isButton(it) && isUsable(it) }
            ?: matches.firstOrNull { isUsable(it) }
            ?: matches.firstOrNull()
    }

    private fun findConfirmButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val positive = root.findAccessibilityNodeInfosByViewId(POSITIVE_BUTTON_ID).orEmpty()
        positive.firstOrNull { isUsable(it) }?.let { return it }

        return CONFIRM_TEXTS
            .flatMap { root.findAccessibilityNodeInfosByText(it).orEmpty() }
            .firstOrNull { isButton(it) && isUsable(it) }
    }

    private fun isButton(node: AccessibilityNodeInfo): Boolean {
        return node.className?.contains("Button", ignoreCase = true) == true
    }

    /** Enabled somewhere along the chain that would actually receive the tap. */
    private fun isUsable(node: AccessibilityNodeInfo): Boolean {
        if (!node.isEnabled) return false
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) return current.isEnabled
            current = current.parent
        }
        return false
    }

    /** The label itself is rarely clickable; walk up until a clickable ancestor is found. */
    private fun performClick(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable && current.isEnabled) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return false
    }

    private companion object {
        const val FIRST_TICK_DELAY_MS = 700L
        const val TICK_INTERVAL_MS = 350L
        const val CLICK_RETRY_GAP_MS = 1_200L
        const val CONFIRM_GAP_MS = 300L
        const val VERIFY_DELAY_MS = 600L
        const val STEP_DELAY_MS = 400L
        const val TARGET_TIMEOUT_MS = 12_000L
        const val MAX_FORCE_STOP_CLICKS = 4

        const val POSITIVE_BUTTON_ID = "android:id/button1"

        val FORCE_STOP_VIEW_IDS = listOf(
            "com.android.settings:id/force_stop_button",
            "com.android.settings:id/right_button",
            "com.samsung.android.settings:id/force_stop_button",
        )

        // findAccessibilityNodeInfosByText matches case-insensitively, so one spelling is enough
        // per wording; the variants cover skins that word the action differently.
        val FORCE_STOP_TEXTS = listOf(
            "Force stop",
            "Force close",
            "Stop app",
        )
        val CONFIRM_TEXTS = listOf(
            "OK",
            "Force stop",
            "Stop",
            "Yes",
        )
    }
}
