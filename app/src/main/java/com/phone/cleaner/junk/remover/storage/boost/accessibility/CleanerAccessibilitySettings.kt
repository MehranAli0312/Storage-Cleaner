package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionGuide
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionSettingsLauncher
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionSettingsRequest

object CleanerAccessibilitySettings {

    fun open(context: Context) {
        val component = ComponentName(context, ForceStopAccessibilityService::class.java)
            .flattenToString()
        val args = Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, component) }

        val requests = mutableListOf<PermissionSettingsRequest>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            requests += PermissionSettingsRequest(
                intent = Intent(ACTION_ACCESSIBILITY_DETAILS_SETTINGS).apply {
                    putExtra(Intent.EXTRA_COMPONENT_NAME, component)
                    putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
                    putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
                },
                guide = PermissionGuide.CleanerAccessibilityDetails,
            )
        }
        requests += PermissionSettingsRequest(
            intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
                putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
            },
            guide = PermissionGuide.CleanerAccessibilityList,
        )
        requests += PermissionSettingsRequest(
            intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
            guide = PermissionGuide.CleanerAccessibilityList,
        )

        PermissionSettingsLauncher.open(context, requests)
    }

    private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS =
        "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGUMENTS = ":settings:show_fragment_args"
}
