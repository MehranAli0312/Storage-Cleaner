package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheStats

internal class BrowserDataAutomator(
    private val service: AccessibilityService,
    private val settingsTexts: SettingsTexts,
) {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable { onTick() }

    private var activePackage = ""
    private var initialDataBytes = 0L
    private var storageClicks = 0
    private var clearStorageClicks = 0
    private var freeUpSpaceClicks = 0
    private var confirmClicks = 0
    private var scrollAttempts = 0
    private var lastClickAtMs = 0L
    private var lastConfirmAtMs = 0L
    private var deadlineAtMs = 0L
    private var finishing = false

    fun onEvent() {
        val targetPackage = CleanerAutomationSession.currentTargetPackage
        if (!isOwnFlowActive() || targetPackage.isBlank()) {
            reset()
            return
        }
        if (targetPackage != activePackage) {
            beginTarget(targetPackage)
        } else if (!finishing) {
            scheduleTick(TICK_INTERVAL_MS)
        }
    }

    fun reset() {
        handler.removeCallbacks(tick)
        activePackage = ""
        initialDataBytes = 0L
        storageClicks = 0
        clearStorageClicks = 0
        freeUpSpaceClicks = 0
        confirmClicks = 0
        scrollAttempts = 0
        lastClickAtMs = 0L
        lastConfirmAtMs = 0L
        deadlineAtMs = 0L
        finishing = false
    }

    private fun isOwnFlowActive(): Boolean =
        CleanerAutomationSession.isFlowActive &&
            CleanerAutomationSession.task == CleanerAutomationTask.BrowserData

    private fun beginTarget(packageName: String) {
        reset()
        activePackage = packageName
        initialDataBytes = AppCacheStats.appDataBytes(service, packageName) ?: 0L
        deadlineAtMs = System.currentTimeMillis() + TARGET_TIMEOUT_MS
        scheduleTick(FIRST_TICK_DELAY_MS)
    }

    private fun scheduleTick(delayMs: Long) {
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, delayMs)
    }

    private fun onTick() {
        if (!isOwnFlowActive()) {
            reset()
            return
        }
        val targetPackage = CleanerAutomationSession.currentTargetPackage
        if (targetPackage.isBlank()) return
        if (targetPackage != activePackage) {
            beginTarget(targetPackage)
            return
        }
        if (finishing) return

        val now = System.currentTimeMillis()
        if (confirmClicks > 0 && (isDataCleared() || now - lastConfirmAtMs >= SETTLE_AFTER_CONFIRM_MS)) {
            finishCurrent()
            return
        }
        if (now >= deadlineAtMs) {
            finishCurrent()
            return
        }
        if (confirmClicks > 0) {
            scheduleTick(TICK_INTERVAL_MS)
            return
        }

        val roots = AccessibilityNodeActions.readableRoots(service)
        val clickable = now - lastClickAtMs >= CLICK_RETRY_GAP_MS

        if (dismissDangerousDialog(roots, now)) return

        if (hasTriggeredClear() && now - lastClickAtMs >= CONFIRM_GAP_MS) {
            val confirm = roots.firstNotNullOfOrNull { findClearStorageConfirm(it) }
            if (confirm != null && confirmClicks < MAX_CONFIRM_CLICKS &&
                AccessibilityNodeActions.performClick(confirm)
            ) {
                confirmClicks++
                lastClickAtMs = now
                lastConfirmAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        }

        if (clickable) {
            val freeUpSpace = findFreeUpSpace(roots)
            if (freeUpSpace != null && freeUpSpaceClicks < MAX_ACTION_CLICKS &&
                clickUsable(freeUpSpace)
            ) {
                freeUpSpaceClicks++
                scrollAttempts = 0
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }

            val clearStorage = findClearStorage(roots)
            if (clearStorage != null) {
                if (!AccessibilityNodeActions.isUsable(clearStorage) && initialDataBytes <= 0L) {
                    finishCurrent()
                    return
                }
                if (clearStorageClicks < MAX_ACTION_CLICKS && clickUsable(clearStorage)) {
                    clearStorageClicks++
                    scrollAttempts = 0
                    lastClickAtMs = now
                    scheduleTick(VERIFY_DELAY_MS)
                    return
                }
            } else if (!hasTriggeredClear() && storageClicks < MAX_STORAGE_CLICKS) {
                val storage = findStorage(roots)
                if (storage != null && AccessibilityNodeActions.performClick(storage)) {
                    storageClicks++
                    scrollAttempts = 0
                    lastClickAtMs = now
                    scheduleTick(VERIFY_DELAY_MS)
                    return
                }
            }
        }

        if (!hasTriggeredClear() &&
            scrollAttempts < MAX_SCROLL_ATTEMPTS &&
            now - lastClickAtMs >= SCROLL_GAP_MS &&
            AccessibilityNodeActions.scrollForward(roots)
        ) {
            scrollAttempts++
            lastClickAtMs = now
            scheduleTick(VERIFY_DELAY_MS)
            return
        }

        scheduleTick(TICK_INTERVAL_MS)
    }

    private fun hasTriggeredClear(): Boolean = clearStorageClicks > 0 || freeUpSpaceClicks > 0

    private fun clickUsable(node: AccessibilityNodeInfo): Boolean =
        AccessibilityNodeActions.isUsable(node) && AccessibilityNodeActions.performClick(node)

    private fun findFreeUpSpace(roots: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findActionInRoots(
            roots = roots,
            dedicatedViewIds = emptyList(),
            allowedTexts = settingsTexts.freeUpSpace,
            deniedTexts = settingsTexts.dangerousActions,
            allowPartialLabel = true,
        )

    private fun findClearStorage(roots: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findActionInRoots(
            roots = roots,
            dedicatedViewIds = CLEAR_STORAGE_VIEW_IDS,
            allowedTexts = settingsTexts.clearStorage,
            deniedTexts = settingsTexts.dangerousActions,
            allowPartialLabel = true,
        )

    private fun findStorage(roots: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findActionInRoots(
            roots = roots,
            dedicatedViewIds = STORAGE_VIEW_IDS,
            allowedTexts = settingsTexts.storage,
            deniedTexts = settingsTexts.dangerousActions,
            allowPartialLabel = true,
        )

    private fun findClearStorageConfirm(root: AccessibilityNodeInfo): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findSafeConfirmButton(
            root = root,
            dialogTexts = settingsTexts.clearStorageDialog,
            confirmTexts = settingsTexts.clearConfirm,
            deniedTexts = settingsTexts.uninstall,
        )

    private fun dismissDangerousDialog(
        roots: List<AccessibilityNodeInfo>,
        now: Long,
    ): Boolean {
        val dangerous = roots.any { root ->
            AccessibilityNodeActions.isDeniedOnlyDialog(
                root = root,
                deniedTexts = settingsTexts.dangerousActions,
                allowedDialogTexts = settingsTexts.clearStorageDialog,
            )
        }
        if (!dangerous) return false
        service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        clearStorageClicks = 0
        freeUpSpaceClicks = 0
        lastClickAtMs = now
        scheduleTick(VERIFY_DELAY_MS)
        return true
    }

    private fun isDataCleared(): Boolean {
        val current = AppCacheStats.appDataBytes(service, activePackage) ?: return false
        return current < initialDataBytes
    }

    private fun finishCurrent() {
        if (finishing) return
        finishing = true
        handler.removeCallbacks(tick)
        val handledPackage = activePackage

        handler.postDelayed({
            if (!isOwnFlowActive()) return@postDelayed
            if (CleanerAutomationSession.currentTargetPackage != handledPackage) return@postDelayed

            val next = AccessibilityNodeActions.moveToNextTarget(service)
            if (next == null) reset() else beginTarget(next)
        }, STEP_DELAY_MS)
    }

    private companion object {
        const val FIRST_TICK_DELAY_MS = 700L
        const val TICK_INTERVAL_MS = 350L
        const val CLICK_RETRY_GAP_MS = 1_200L
        const val CONFIRM_GAP_MS = 400L
        const val SCROLL_GAP_MS = 700L
        const val VERIFY_DELAY_MS = 700L
        const val STEP_DELAY_MS = 500L
        const val SETTLE_AFTER_CONFIRM_MS = 2_500L
        const val TARGET_TIMEOUT_MS = 24_000L
        const val MAX_STORAGE_CLICKS = 4
        const val MAX_ACTION_CLICKS = 3
        const val MAX_CONFIRM_CLICKS = 2
        const val MAX_SCROLL_ATTEMPTS = 6

        val CLEAR_STORAGE_VIEW_IDS = listOf(
            "com.android.settings:id/clear_data_button",
            "com.android.settings:id/clear_user_data",
            "com.samsung.android.settings:id/clear_data_button",
            "com.samsung.android.settings:id/clear_user_data",
            "com.oplus.settings:id/clear_data_button",
            "com.oneplus.settings:id/clear_data_button",
        )

        val STORAGE_VIEW_IDS = listOf(
            "com.android.settings:id/storage_settings",
            "com.android.settings:id/app_storage",
            "com.android.settings:id/storage_use",
            "com.samsung.android.settings:id/storage_settings",
            "com.oplus.settings:id/storage_settings",
            "com.oneplus.settings:id/storage_settings",
        )
    }
}
