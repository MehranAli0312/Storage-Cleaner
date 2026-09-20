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

    val freeUpSpace: List<String> by lazy {
        FREE_UP_SPACE_TEXTS
    }

    val forceStop: List<String> by lazy {
        resolve(FORCE_STOP_STRING_NAMES, FORCE_STOP_TEXTS)
    }

    val uninstall: List<String> by lazy {
        resolve(UNINSTALL_STRING_NAMES, UNINSTALL_TEXTS)
    }

    val dangerousActions: List<String> by lazy {
        (uninstall + forceStop).distinct()
    }

    val clearCacheDialog: List<String> by lazy {
        (clearCache + CLEAR_CACHE_DIALOG_TEXTS).distinct()
    }

    val clearStorageDialog: List<String> by lazy {
        (clearStorage + freeUpSpace + CLEAR_STORAGE_DIALOG_TEXTS).distinct()
    }

    val clearConfirm: List<String> by lazy {
        (
            packageTexts(CONFIRM_STRING_NAMES) +
                AccessibilityNodeActions.packageTexts(context, ANDROID_PACKAGE, CONFIRM_STRING_NAMES) +
                CLEAR_CONFIRM_TEXTS
            ).distinct()
    }

    val confirm: List<String> by lazy {
        (
            packageTexts(CONFIRM_STRING_NAMES) +
                AccessibilityNodeActions.packageTexts(context, ANDROID_PACKAGE, CONFIRM_STRING_NAMES) +
                forceStop +
                FORCE_STOP_CONFIRM_TEXTS
            ).distinct()
    }

    private fun resolve(names: List<String>, fallbacks: List<String>): List<String> =
        (packageTexts(names) + fallbacks)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    private fun packageTexts(names: List<String>): List<String> =
        SETTINGS_PACKAGES.flatMap { packageName ->
            AccessibilityNodeActions.packageTexts(context, packageName, names)
        }

    private companion object {
        const val ANDROID_PACKAGE = "android"

        val SETTINGS_PACKAGES = listOf(
            "com.android.settings",
            "com.samsung.android.settings",
            "com.oneplus.settings",
            "com.oplus.settings",
            "com.coloros.settings",
            "com.iqoo.secure",
        )

        val STORAGE_STRING_NAMES = listOf(
            "storage_settings_for_app",
            "storage_label",
            "storage_settings",
            "storage_use",
            "storage_usage",
            "app_storage",
            "storage_used",
            "storage_settings_title",
            "storage_application_title",
        )
        val CLEAR_CACHE_STRING_NAMES = listOf(
            "clear_cache_btn_text",
            "clear_cache",
            "clear_cache_button_text",
            "clear_cached_data",
        )
        val CLEAR_STORAGE_STRING_NAMES = listOf(
            "clear_user_data_text",
            "manage_space_text",
            "clear_user_data",
            "clear_data",
            "clear_storage",
        )
        val FORCE_STOP_STRING_NAMES = listOf(
            "force_stop",
            "force_stop_dlg_title",
        )
        val UNINSTALL_STRING_NAMES = listOf(
            "uninstall_text",
            "uninstall_application_text",
            "uninstall_application_title",
            "app_info_uninstall",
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
            "Storage usage",
            "Storage used",
            "App storage",
            "Apps storage",
            "Internal storage",
            "Phone storage",
            "Mobile storage",
            "Storage space",
            "Storage",
        )
        val CLEAR_CACHE_TEXTS = listOf(
            "Clear cache",
            "Clear cached data",
            "Clear Cache",
            "Empty cache",
            "Delete cache",
        )
        val CLEAR_STORAGE_TEXTS = listOf(
            "Clear storage",
            "Clear data",
            "Manage space",
            "Manage storage",
            "Clear all data",
        )
        val FREE_UP_SPACE_TEXTS = listOf(
            "Free up space",
            "Clear all data",
        )
        val CLEAR_CACHE_DIALOG_TEXTS = listOf(
            "Clear cached data",
            "Clear cache?",
            "Delete cache",
        )
        val CLEAR_STORAGE_DIALOG_TEXTS = listOf(
            "Delete app data",
            "Clear all data",
            "Clear storage?",
            "Delete data",
        )
        val CLEAR_CONFIRM_TEXTS = listOf(
            "OK",
            "Ok",
            "Yes",
            "Delete",
            "Clear",
        )
        val FORCE_STOP_TEXTS = listOf(
            "Force stop",
            "Force close",
            "Stop app",
        )
        val UNINSTALL_TEXTS = listOf(
            "Uninstall",
            "Uninstall app",
            "Uninstall updates",
            "Delete app",
            "Remove app",
        )
        val FORCE_STOP_CONFIRM_TEXTS = listOf(
            "OK",
            "Ok",
            "Yes",
            "Stop",
        )
    }
}
