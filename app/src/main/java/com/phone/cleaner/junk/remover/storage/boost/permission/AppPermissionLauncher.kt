package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

object AppPermissionLauncher {

    fun createSettingsIntent(context: Context, permission: AppPermission): Intent? {
        return when (permission) {
            AppPermission.AllFilesAccess -> createAllFilesAccessIntent(context)
            AppPermission.ModifySystemSettings -> createModifySettingsIntent(context)
            AppPermission.ReadContacts -> createAppDetailsSettingsIntent(context)
            AppPermission.UsageAccess -> createUsageAccessIntent(context)
            AppPermission.NotificationAccess -> createNotificationAccessIntent()
            AppPermission.CalendarAccess -> createAppDetailsSettingsIntent(context)
        }
    }

    /**
     * The notification-listener list in Settings.
     *
     * There is no per-app variant of this screen that every OEM honours, so the user lands
     * on the list and finds the app there.
     */
    private fun createNotificationAccessIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createUsageAccessIntent(context: Context): Intent {
        val directIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (directIntent.resolveActivity(context.packageManager) != null) {
            return directIntent
        }

        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createAppDetailsSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createAllFilesAccessIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null

        return Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createModifySettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
