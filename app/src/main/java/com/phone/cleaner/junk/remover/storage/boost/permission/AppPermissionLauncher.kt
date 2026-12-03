package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object AppPermissionLauncher {

    fun createSettingsRequest(context: Context): PermissionSettingsRequest =
        PermissionSettingsRequest(intent = createAppDetailsSettingsIntent(context))

    private fun createAppDetailsSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
