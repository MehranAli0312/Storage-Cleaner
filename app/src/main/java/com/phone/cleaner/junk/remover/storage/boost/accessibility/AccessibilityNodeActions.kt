package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity

internal object AccessibilityNodeActions {

    fun readableRoots(service: AccessibilityService): List<AccessibilityNodeInfo> {
        val active = service.rootInActiveWindow
        if (active != null && active.packageName != service.packageName) return listOf(active)

        return runCatching { service.windows }.getOrNull()
            ?.mapNotNull { window -> runCatching { window.root }.getOrNull() }
            ?.filter { it.packageName != service.packageName }
            .orEmpty()
    }

    fun isButton(node: AccessibilityNodeInfo): Boolean {
        return node.className?.contains("Button", ignoreCase = true) == true
    }

    fun isUsable(node: AccessibilityNodeInfo): Boolean {
        if (!node.isEnabled) return false
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) return current.isEnabled
            current = current.parent
        }
        return false
    }

    fun performClick(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable && current.isEnabled) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return false
    }

    fun nodeLabel(node: AccessibilityNodeInfo): String {
        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        return node.contentDescription?.toString()?.trim().orEmpty()
    }

    fun labelEqualsAny(node: AccessibilityNodeInfo, texts: List<String>): Boolean {
        val label = nodeLabel(node)
        if (label.isEmpty()) return false
        return texts.any { label.equals(it, ignoreCase = true) }
    }

    fun labelContainsAny(node: AccessibilityNodeInfo, texts: List<String>): Boolean {
        val label = nodeLabel(node)
        if (label.isEmpty()) return false
        return texts.any { candidate ->
            candidate.isNotBlank() && label.contains(candidate, ignoreCase = true)
        }
    }

    fun rootContainsAnyLabel(root: AccessibilityNodeInfo, texts: List<String>): Boolean =
        texts.any { text ->
            if (text.isBlank()) return@any false
            root.findAccessibilityNodeInfosByText(text).orEmpty().any { node ->
                val label = nodeLabel(node)
                label.equals(text, ignoreCase = true) || label.contains(text, ignoreCase = true)
            }
        }

    fun findExactText(root: AccessibilityNodeInfo, texts: List<String>): AccessibilityNodeInfo? {
        return texts.asSequence()
            .flatMap { text ->
                root.findAccessibilityNodeInfosByText(text).orEmpty().asSequence()
                    .filter { node -> nodeLabel(node).equals(text, ignoreCase = true) }
            }
            .firstOrNull()
    }

    fun findInRoots(
        roots: List<AccessibilityNodeInfo>,
        texts: List<String>,
    ): AccessibilityNodeInfo? = roots.firstNotNullOfOrNull { findExactText(it, texts) }

    fun findActionNode(
        root: AccessibilityNodeInfo,
        dedicatedViewIds: List<String>,
        allowedTexts: List<String>,
        deniedTexts: List<String>,
        allowPartialLabel: Boolean = false,
    ): AccessibilityNodeInfo? {
        dedicatedViewIds.forEach { viewId ->
            root.findAccessibilityNodeInfosByViewId(viewId).orEmpty()
                .firstOrNull {
                    isAcceptableActionNode(
                        node = it,
                        allowedTexts = allowedTexts,
                        deniedTexts = deniedTexts,
                        requireAllowedLabel = false,
                        allowPartialLabel = allowPartialLabel,
                    )
                }
                ?.let { return it }
        }

        val matches = allowedTexts
            .flatMap { text -> root.findAccessibilityNodeInfosByText(text).orEmpty() }
            .distinctBy { it.windowId to it.hashCode() }
            .filter {
                isAcceptableActionNode(
                    node = it,
                    allowedTexts = allowedTexts,
                    deniedTexts = deniedTexts,
                    requireAllowedLabel = true,
                    allowPartialLabel = allowPartialLabel,
                )
            }
            .sortedByDescending { labelMatchScore(nodeLabel(it), allowedTexts, allowPartialLabel) }

        return matches.firstOrNull { isButton(it) && isUsable(it) }
            ?: matches.firstOrNull { isUsable(it) }
            ?: matches.firstOrNull()
    }

    fun findActionInRoots(
        roots: List<AccessibilityNodeInfo>,
        dedicatedViewIds: List<String>,
        allowedTexts: List<String>,
        deniedTexts: List<String>,
        allowPartialLabel: Boolean = false,
    ): AccessibilityNodeInfo? = roots.firstNotNullOfOrNull { root ->
        findActionNode(root, dedicatedViewIds, allowedTexts, deniedTexts, allowPartialLabel)
    }

    fun isAcceptableActionNode(
        node: AccessibilityNodeInfo,
        allowedTexts: List<String>,
        deniedTexts: List<String>,
        requireAllowedLabel: Boolean,
        allowPartialLabel: Boolean = false,
    ): Boolean {
        if (labelContainsAny(node, deniedTexts)) return false
        val label = nodeLabel(node)
        if (label.isEmpty()) return !requireAllowedLabel
        if (labelMatchScore(label, allowedTexts, allowPartialLabel) > 0) return true
        return !requireAllowedLabel
    }

    fun labelMatchScore(
        label: String,
        texts: List<String>,
        allowPartialLabel: Boolean,
    ): Int {
        if (label.isBlank() || texts.isEmpty()) return 0
        var best = 0
        texts.forEach { text ->
            if (text.isBlank()) return@forEach
            val score = when {
                label.equals(text, ignoreCase = true) -> 300 + text.length
                allowPartialLabel && label.startsWith(text, ignoreCase = true) -> 200 + text.length
                allowPartialLabel && label.length <= MAX_PARTIAL_LABEL_LENGTH &&
                    label.contains(text, ignoreCase = true) -> 100 + text.length
                else -> 0
            }
            if (score > best) best = score
        }
        return best
    }

    fun scrollForward(roots: List<AccessibilityNodeInfo>): Boolean =
        roots.any { root -> scrollForwardNode(root) }

    private fun scrollForwardNode(node: AccessibilityNodeInfo): Boolean {
        if (node.isScrollable &&
            node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
        ) {
            return true
        }
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            if (scrollForwardNode(child)) return true
        }
        return false
    }

    fun findSafeConfirmButton(
        root: AccessibilityNodeInfo,
        dialogTexts: List<String>,
        confirmTexts: List<String>,
        deniedTexts: List<String>,
        positiveButtonId: String = POSITIVE_BUTTON_ID,
    ): AccessibilityNodeInfo? {
        if (!rootContainsAnyLabel(root, dialogTexts)) return null
        if (isDeniedOnlyDialog(root, deniedTexts, dialogTexts)) return null

        root.findAccessibilityNodeInfosByViewId(positiveButtonId).orEmpty()
            .firstOrNull { node ->
                isUsable(node) && !labelContainsAny(node, deniedTexts)
            }
            ?.let { return it }

        return confirmTexts
            .flatMap { root.findAccessibilityNodeInfosByText(it).orEmpty() }
            .firstOrNull { node ->
                isButton(node) &&
                    isUsable(node) &&
                    !labelContainsAny(node, deniedTexts) &&
                    (labelEqualsAny(node, confirmTexts) || labelContainsAny(node, confirmTexts))
            }
    }

    fun isDeniedOnlyDialog(
        root: AccessibilityNodeInfo,
        deniedTexts: List<String>,
        allowedDialogTexts: List<String>,
        positiveButtonId: String = POSITIVE_BUTTON_ID,
        negativeButtonId: String = NEGATIVE_BUTTON_ID,
    ): Boolean {
        if (!rootContainsAnyLabel(root, deniedTexts)) return false
        if (rootContainsAnyLabel(root, allowedDialogTexts)) return false
        val hasPositive = root.findAccessibilityNodeInfosByViewId(positiveButtonId).orEmpty().isNotEmpty()
        val hasNegative = root.findAccessibilityNodeInfosByViewId(negativeButtonId).orEmpty().isNotEmpty()
        return hasPositive || hasNegative
    }

    fun packageTexts(context: Context, packageName: String, names: List<String>): List<String> =
        runCatching {
            val resources = context.packageManager.getResourcesForApplication(packageName)
            names.mapNotNull { name ->
                val id = resources.getIdentifier(name, "string", packageName)
                if (id == 0) null else resources.getString(id).trim().takeIf { it.isNotEmpty() }
            }
        }.getOrDefault(emptyList())

    fun moveToNextTarget(context: Context): String? {
        val next = CleanerAutomationSession.completeCurrent()
        if (next == null) {
            bringAppToFront(context)
            return null
        }
        if (openAppInfo(context, next)) return next

        CleanerAutomationSession.abort()
        bringAppToFront(context)
        return null
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun bringAppToFront(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private const val POSITIVE_BUTTON_ID = "android:id/button1"
    private const val NEGATIVE_BUTTON_ID = "android:id/button2"
    private const val MAX_PARTIAL_LABEL_LENGTH = 48
}
