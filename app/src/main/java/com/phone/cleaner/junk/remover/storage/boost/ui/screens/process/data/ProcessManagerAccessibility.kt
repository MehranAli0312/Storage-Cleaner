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

    fun openAccessibilitySettings(context: Context) {
        val component = ComponentName(context, ForceStopAccessibilityService::class.java)
            .flattenToString()
        val args = Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, component) }

        val intents = mutableListOf<Intent>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            intents += Intent(ACTION_ACCESSIBILITY_DETAILS_SETTINGS).apply {
                putExtra(Intent.EXTRA_COMPONENT_NAME, component)
                putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
                putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
            }
        }
        intents += Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            putExtra(EXTRA_FRAGMENT_ARG_KEY, component)
            putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, args)
        }
        intents += Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

        intents.forEach { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    fun isAutomaticClickAllowed(): Boolean {
        return ProcessManagerSession.isFlowActive
    }

    private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS =
        "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGUMENTS = ":settings:show_fragment_args"
}
