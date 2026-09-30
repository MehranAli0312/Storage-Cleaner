package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.ads.ExternalScreenLaunch
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAccessibility
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession

class ForceStopAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable { onTick() }

    private var activePackage = ""
    private var forceStopClicks = 0
    private var sawEnabledForceStop = false
    private var lastClickAtMs = 0L
    private var deadlineAtMs = 0L
    private var finishing = false
    private var cleanerAutomation: CleanerAutomationController? = null
    private var progressOverlay: AutomationOverlayController? = null
    private val settingsTexts by lazy { SettingsTexts(this) }

    override fun onServiceConnected() {
        super.onServiceConnected()
        cleanerAutomation = CleanerAutomationController(this)
        progressOverlay = AutomationOverlayController(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val cleaner = cleanerAutomation
        if (cleaner != null && cleaner.isActive) {
            cleaner.onEvent(event)
            return
        }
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
            scheduleTick(TICK_INTERVAL_MS)
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        resetSessionState()
        cleanerAutomation?.release()
        cleanerAutomation = null
        progressOverlay?.release()
        progressOverlay = null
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

        if (ProcessManagerAppActions.isForceStopped(this, activePackage)) {
            finishCurrent(stopped = true)
            return
        }
        val now = System.currentTimeMillis()
        if (now >= deadlineAtMs) {
            finishCurrent(stopped = false)
            return
        }

        val roots = AccessibilityNodeActions.readableRoots(this)
        if (forceStopClicks > 0 && now - lastClickAtMs >= CONFIRM_GAP_MS) {
            val confirm = roots.firstNotNullOfOrNull { findConfirmButton(it) }
            if (confirm != null && AccessibilityNodeActions.performClick(confirm)) {
                finishCurrent(stopped = true)
                return
            }
            if (roots.any {
                    AccessibilityNodeActions.isDeniedOnlyDialog(
                        root = it,
                        deniedTexts = settingsTexts.uninstall,
                        allowedDialogTexts = settingsTexts.forceStop,
                    )
                }
            ) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                forceStopClicks = 0
                sawEnabledForceStop = false
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        }

        val forceStop = roots.firstNotNullOfOrNull { findForceStopNode(it) }
        if (forceStop != null) {
            if (AccessibilityNodeActions.isUsable(forceStop)) {
                sawEnabledForceStop = true
                if (forceStopClicks < MAX_FORCE_STOP_CLICKS &&
                    now - lastClickAtMs >= CLICK_RETRY_GAP_MS &&
                    AccessibilityNodeActions.performClick(forceStop)
                ) {
                    forceStopClicks++
                    lastClickAtMs = now
                    scheduleTick(VERIFY_DELAY_MS)
                    return
                }
            } else if (sawEnabledForceStop || forceStopClicks > 0) {
                finishCurrent(stopped = true)
                return
            }
        }

        scheduleTick(TICK_INTERVAL_MS)
    }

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

    private fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
        ExternalScreenLaunch.mark()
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
        ExternalScreenLaunch.mark()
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

    private fun findForceStopNode(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        FORCE_STOP_DEDICATED_VIEW_IDS.forEach { viewId ->
            root.findAccessibilityNodeInfosByViewId(viewId).orEmpty()
                .firstOrNull { isAcceptableForceStopNode(it, requireForceStopLabel = false) }
                ?.let { return it }
        }

        FORCE_STOP_POSITIONAL_VIEW_IDS.forEach { viewId ->
            root.findAccessibilityNodeInfosByViewId(viewId).orEmpty()
                .firstOrNull { isAcceptableForceStopNode(it, requireForceStopLabel = true) }
                ?.let { return it }
        }

        val matches = settingsTexts.forceStop.flatMap { text ->
            root.findAccessibilityNodeInfosByText(text).orEmpty()
                .filter { AccessibilityNodeActions.labelEqualsAny(it, listOf(text)) }
        }.filter { isAcceptableForceStopNode(it, requireForceStopLabel = true) }

        return matches.firstOrNull { AccessibilityNodeActions.isButton(it) && AccessibilityNodeActions.isUsable(it) }
            ?: matches.firstOrNull { AccessibilityNodeActions.isUsable(it) }
            ?: matches.firstOrNull()
    }

    private fun isAcceptableForceStopNode(
        node: AccessibilityNodeInfo,
        requireForceStopLabel: Boolean,
    ): Boolean {
        if (AccessibilityNodeActions.labelContainsAny(node, settingsTexts.uninstall)) return false
        val label = AccessibilityNodeActions.nodeLabel(node)
        if (label.isEmpty()) return !requireForceStopLabel
        val isForceStopLabel =
            AccessibilityNodeActions.labelEqualsAny(node, settingsTexts.forceStop) ||
                AccessibilityNodeActions.labelContainsAny(node, settingsTexts.forceStop)
        if (isForceStopLabel) return true
        return !requireForceStopLabel
    }

    private fun findConfirmButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findSafeConfirmButton(
            root = root,
            dialogTexts = settingsTexts.forceStop,
            confirmTexts = settingsTexts.confirm,
            deniedTexts = settingsTexts.uninstall,
        )

    private companion object {
        const val FIRST_TICK_DELAY_MS = 700L
        const val TICK_INTERVAL_MS = 350L
        const val CLICK_RETRY_GAP_MS = 1_200L
        const val CONFIRM_GAP_MS = 300L
        const val VERIFY_DELAY_MS = 600L
        const val STEP_DELAY_MS = 400L
        const val TARGET_TIMEOUT_MS = 12_000L
        const val MAX_FORCE_STOP_CLICKS = 4

        val FORCE_STOP_DEDICATED_VIEW_IDS = listOf(
            "com.android.settings:id/forcestop_button",
            "com.android.settings:id/force_stop_button",
            "com.samsung.android.settings:id/forcestop_button",
            "com.samsung.android.settings:id/force_stop_button",
        )

        val FORCE_STOP_POSITIONAL_VIEW_IDS = listOf(
            "com.android.settings:id/right_button",
            "com.android.settings:id/left_button",
            "com.android.settings:id/middle_button",
        )
    }
}
