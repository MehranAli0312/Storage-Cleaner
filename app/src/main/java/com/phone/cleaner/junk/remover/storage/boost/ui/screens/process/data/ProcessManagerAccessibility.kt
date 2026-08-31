package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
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
        context.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** Only Automatic Mode may tap Force stop on the user's behalf. */
    fun isAutomaticClickAllowed(): Boolean {
        return ProcessManagerSession.isFlowActive && ProcessManagerSession.automaticMode
    }

    /** Manual mode still returns to the app once the user is done with App Info. */
    fun isCloseAppInfoAllowed(): Boolean {
        return ProcessManagerSession.isFlowActive
    }
}
