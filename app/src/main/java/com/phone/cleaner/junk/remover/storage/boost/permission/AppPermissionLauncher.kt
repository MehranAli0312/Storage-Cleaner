package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

object AppPermissionLauncher {

    fun createSettingsRequest(context: Context, permission: AppPermission): PermissionSettingsRequest {
        return when (permission) {
            AppPermission.AllFilesAccess -> createStorageRequest(context)
            AppPermission.ModifySystemSettings -> PermissionSettingsRequest(
                intent = createModifySettingsIntent(context),
                guide = PermissionGuide.ModifySystemSettings,
            )
            AppPermission.ReadContacts -> PermissionSettingsRequest(
                intent = createAppDetailsSettingsIntent(context),
                guide = PermissionGuide.ContactsAppDetails,
            )
            AppPermission.UsageAccess -> createUsageAccessRequest(context)
            AppPermission.NotificationAccess -> PermissionSettingsRequest(
                intent = createNotificationAccessIntent(),
                guide = PermissionGuide.NotificationAccess,
            )
            AppPermission.CalendarAccess -> PermissionSettingsRequest(
                intent = createAppDetailsSettingsIntent(context),
                guide = PermissionGuide.CalendarAppDetails,
            )
        }
    }

    private fun createNotificationAccessIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createUsageAccessRequest(context: Context): PermissionSettingsRequest {
        val directIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (directIntent.resolveActivity(context.packageManager) != null) {
            return PermissionSettingsRequest(directIntent, PermissionGuide.UsageAccessDirect)
        }

        val listIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return PermissionSettingsRequest(listIntent, PermissionGuide.UsageAccessList)
    }

    private fun createAppDetailsSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun createStorageRequest(context: Context): PermissionSettingsRequest {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return PermissionSettingsRequest(
                intent = createAppDetailsSettingsIntent(context),
                guide = PermissionGuide.LegacyStorageAppDetails,
            )
        }

        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return PermissionSettingsRequest(intent, PermissionGuide.AllFilesAccess)
    }

    private fun createModifySettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
