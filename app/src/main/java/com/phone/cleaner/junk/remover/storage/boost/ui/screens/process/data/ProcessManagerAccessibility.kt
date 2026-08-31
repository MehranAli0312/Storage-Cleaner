package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import com.phone.cleaner.junk.remover.storage.boost.accessibility.ForceStopAccessibilityService

object ProcessManagerAccessibility {

    fun isForceStopServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(context, ForceStopAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val enabled = ComponentName.unflattenFromString(splitter.next())
            if (enabled == expected) return true
        }
        return false
    }

    /**
     * Opens our own service's accessibility page directly instead of dropping the user on the
     * accessibility list, where they would have to dig through "Installed apps" to find us.
     * The deep link is not honoured by every OEM, so the plain list stays as the fallback.
     */
    fun openAccessibilitySettings(context: Context) {
        val component = ComponentName(context, ForceStopAccessibilityService::class.java)
            .flattenToString()
        val args = Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, component) }

        val intents = mutableListOf<Intent>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Settings reads the target service off EXTRA_COMPONENT_NAME; without it the page
            // falls back to the plain list, which is exactly what we are trying to skip.
            intents += Intent(ACTION_ACCESSIBILITY_DETAILS_SETTINGS).apply {
                putExtra(Intent.EXTRA_COMPONENT_NAME, component)
                putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
                putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
            }
        }
        // Older versions still scroll to and highlight the row when given the same args.
        intents += Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
            putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
        }
        intents += Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

        intents.forEach { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            // An action the OEM does not ship throws, and the next intent takes over.
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    /** Force stop is only tapped on the user's behalf while a stop run is active. */
    fun isAutomaticClickAllowed(): Boolean {
        return ProcessManagerSession.isFlowActive
    }

    // Settings' own action and keys for pointing at a single row; not exposed through the SDK.
    private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS =
        "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGUMENTS = ":settings:show_fragment_args"
}
