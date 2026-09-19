package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.content.Context

internal class SettingsTexts(private val context: Context) {

    val storage: List<String> by lazy {
        resolve(STORAGE_STRING_NAMES, STORAGE_TEXTS)
    }

    val clearCache: List<String> by lazy {
        resolve(CLEAR_CACHE_STRING_NAMES, CLEAR_CACHE_TEXTS)
    }

    val clearStorage: List<String> by lazy {
        resolve(CLEAR_STORAGE_STRING_NAMES, CLEAR_STORAGE_TEXTS)
    }

    val forceStop: List<String> by lazy {
        resolve(FORCE_STOP_STRING_NAMES, FORCE_STOP_TEXTS)
    }

    val confirm: List<String> by lazy {
        (
            AccessibilityNodeActions.packageTexts(context, SETTINGS_PACKAGE, CONFIRM_STRING_NAMES) +
                AccessibilityNodeActions.packageTexts(context, ANDROID_PACKAGE, CONFIRM_STRING_NAMES) +
                forceStop +
                CONFIRM_TEXTS
            ).distinct()
    }

    private fun resolve(names: List<String>, fallbacks: List<String>): List<String> =
        (AccessibilityNodeActions.packageTexts(context, SETTINGS_PACKAGE, names) + fallbacks).distinct()

    private companion object {
        const val SETTINGS_PACKAGE = "com.android.settings"
        const val ANDROID_PACKAGE = "android"

        val STORAGE_STRING_NAMES = listOf(
            "storage_settings_for_app",
            "storage_label",
            "storage_settings",
        )
        val CLEAR_CACHE_STRING_NAMES = listOf(
            "clear_cache_btn_text",
        )
        val CLEAR_STORAGE_STRING_NAMES = listOf(
            "clear_user_data_text",
            "manage_space_text",
        )
        val FORCE_STOP_STRING_NAMES = listOf(
            "force_stop",
            "force_stop_dlg_title",
        )
        val CONFIRM_STRING_NAMES = listOf(
            "okay",
            "ok",
            "dlg_ok",
            "yes",
        )

        val STORAGE_TEXTS = listOf(
            "Storage & cache",
            "Storage and cache",
            "Storage",
        )
        val CLEAR_CACHE_TEXTS = listOf(
            "Clear cache",
        )
        val CLEAR_STORAGE_TEXTS = listOf(
            "Clear storage",
            "Clear data",
            "Manage space",
            "Manage storage",
        )
        val FORCE_STOP_TEXTS = listOf(
            "Force stop",
            "Force close",
            "Stop app",
        )
        val CONFIRM_TEXTS = listOf(
            "OK",
            "Ok",
            "Yes",
            "Stop",
        )
    }
}
