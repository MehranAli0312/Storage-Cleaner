package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheStats

internal class ClearCacheAutomator(
    private val service: AccessibilityService,
    private val settingsTexts: SettingsTexts,
) {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable { onTick() }

    private var activePackage = ""
    private var initialCacheBytes = 0L
    private var storageClicks = 0
    private var clearCacheClicks = 0
    private var confirmClicks = 0
    private var scrollAttempts = 0
    private var lastClickAtMs = 0L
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
        initialCacheBytes = 0L
        storageClicks = 0
        clearCacheClicks = 0
        confirmClicks = 0
        scrollAttempts = 0
        lastClickAtMs = 0L
        deadlineAtMs = 0L
        finishing = false
    }

    private fun isOwnFlowActive(): Boolean =
        CleanerAutomationSession.isFlowActive &&
            CleanerAutomationSession.task == CleanerAutomationTask.AppCache

    private fun beginTarget(packageName: String) {
        reset()
        activePackage = packageName
        initialCacheBytes = AppCacheStats.cacheBytes(service, packageName) ?: 0L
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

        if (clearCacheClicks > 0 && isCacheCleared()) {
            finishCurrent()
            return
        }
        val now = System.currentTimeMillis()
        if (now >= deadlineAtMs) {
            finishCurrent()
            return
        }

        val roots = AccessibilityNodeActions.readableRoots(service)

        if (dismissDangerousDialog(roots, now)) return

        if (clearCacheClicks > 0 && now - lastClickAtMs >= CONFIRM_GAP_MS) {
            val confirm = roots.firstNotNullOfOrNull { findClearCacheConfirm(it) }
            if (confirm != null && confirmClicks < MAX_CONFIRM_CLICKS &&
                AccessibilityNodeActions.performClick(confirm)
            ) {
                confirmClicks++
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        }

        val clearCache = findClearCache(roots)
        if (clearCache != null) {
            if (!AccessibilityNodeActions.isUsable(clearCache)) {
                if (clearCacheClicks > 0 || initialCacheBytes <= 0L) {
                    finishCurrent()
                    return
                }
            } else if (clearCacheClicks < MAX_CLEAR_CACHE_CLICKS &&
                now - lastClickAtMs >= CLICK_RETRY_GAP_MS &&
                AccessibilityNodeActions.performClick(clearCache)
            ) {
                clearCacheClicks++
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        } else if (storageClicks < MAX_STORAGE_CLICKS && now - lastClickAtMs >= CLICK_RETRY_GAP_MS) {
            val storage = findStorage(roots)
            if (storage != null && AccessibilityNodeActions.performClick(storage)) {
                storageClicks++
                scrollAttempts = 0
                lastClickAtMs = now
                scheduleTick(VERIFY_DELAY_MS)
                return
            }
        }

        if (clearCache == null &&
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

    private fun findClearCache(roots: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findActionInRoots(
            roots = roots,
            dedicatedViewIds = CLEAR_CACHE_VIEW_IDS,
            allowedTexts = settingsTexts.clearCache,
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

    private fun findClearCacheConfirm(root: AccessibilityNodeInfo): AccessibilityNodeInfo? =
        AccessibilityNodeActions.findSafeConfirmButton(
            root = root,
            dialogTexts = settingsTexts.clearCacheDialog,
            confirmTexts = settingsTexts.clearConfirm,
            deniedTexts = settingsTexts.dangerousActions,
        )

    private fun dismissDangerousDialog(
        roots: List<AccessibilityNodeInfo>,
        now: Long,
    ): Boolean {
        val dangerous = roots.any { root ->
            AccessibilityNodeActions.isDeniedOnlyDialog(
                root = root,
                deniedTexts = settingsTexts.dangerousActions,
                allowedDialogTexts = settingsTexts.clearCacheDialog,
            )
        }
        if (!dangerous) return false
        service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        lastClickAtMs = now
        scheduleTick(VERIFY_DELAY_MS)
        return true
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

    private fun isCacheCleared(): Boolean {
        val current = AppCacheStats.cacheBytes(service, activePackage) ?: return false
        return current == 0L || current < initialCacheBytes
    }

    private companion object {
        const val FIRST_TICK_DELAY_MS = 700L
        const val TICK_INTERVAL_MS = 350L
        const val CLICK_RETRY_GAP_MS = 1_200L
        const val CONFIRM_GAP_MS = 400L
        const val SCROLL_GAP_MS = 700L
        const val VERIFY_DELAY_MS = 700L
        const val STEP_DELAY_MS = 400L
        const val TARGET_TIMEOUT_MS = 20_000L
        const val MAX_STORAGE_CLICKS = 4
        const val MAX_CLEAR_CACHE_CLICKS = 3
        const val MAX_CONFIRM_CLICKS = 2
        const val MAX_SCROLL_ATTEMPTS = 6

        val CLEAR_CACHE_VIEW_IDS = listOf(
            "com.android.settings:id/clear_cache_button",
            "com.android.settings:id/clear_cache",
            "com.samsung.android.settings:id/clear_cache_button",
            "com.samsung.android.settings:id/clear_cache",
            "com.oplus.settings:id/clear_cache_button",
            "com.oneplus.settings:id/clear_cache_button",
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
