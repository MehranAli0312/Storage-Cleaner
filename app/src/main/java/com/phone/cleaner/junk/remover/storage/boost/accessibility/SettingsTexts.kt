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

    private fun resolve(names: List<String>, fallbacks: List<String>): List<String> =
        (AccessibilityNodeActions.packageTexts(context, SETTINGS_PACKAGE, names) + fallbacks).distinct()

    private companion object {
        const val SETTINGS_PACKAGE = "com.android.settings"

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
    }
}
