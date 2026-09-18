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

    fun findExactText(root: AccessibilityNodeInfo, texts: List<String>): AccessibilityNodeInfo? {
        return texts.asSequence()
            .flatMap { text ->
                root.findAccessibilityNodeInfosByText(text).orEmpty().asSequence()
                    .filter { node -> node.text?.toString()?.trim().equals(text, ignoreCase = true) }
            }
            .firstOrNull()
    }

    fun findInRoots(
        roots: List<AccessibilityNodeInfo>,
        texts: List<String>,
    ): AccessibilityNodeInfo? = roots.firstNotNullOfOrNull { findExactText(it, texts) }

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
}
