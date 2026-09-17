package com.phone.cleaner.junk.remover.storage.boost.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarPermissionHelper

object AppPermissionChecker {

    fun isGranted(context: Context, permission: AppPermission): Boolean {
        return when (permission) {
            AppPermission.AllFilesAccess -> isAllFilesAccessGranted(context)
            AppPermission.ModifySystemSettings -> Settings.System.canWrite(context)
            AppPermission.ReadContacts -> isContactsAccessGranted(context)
            AppPermission.UsageAccess -> UsageAccessHelper.isGranted(context)
            AppPermission.NotificationAccess -> isNotificationAccessGranted(context)
            AppPermission.CalendarAccess -> CalendarPermissionHelper.hasReadWriteCalendar(context)
        }
    }

    fun shouldRequestContactsRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = isContactsAccessGranted(activity),
        permissions = listOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
        ),
    )

    fun shouldRequestCalendarRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = CalendarPermissionHelper.hasReadWriteCalendar(activity),
        permissions = CalendarPermissionHelper.readWritePermissions.toList(),
    )

    fun shouldRequestLegacyStorageRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = isAllFilesAccessGranted(activity),
        permissions = StoragePermissionCompat.legacyStoragePermissions.toList(),
    )

    private fun shouldRequestRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
        isGranted: Boolean,
        permissions: List<String>,
    ): Boolean {
        if (isGranted) return false
        if (!hasAttemptedRequest) return true

        return permissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }

    private fun isNotificationAccessGranted(context: Context): Boolean = runCatching {
        context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context)
    }.getOrDefault(false)

    private fun isContactsAccessGranted(context: Context): Boolean {
        return listOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
        ).all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun isAllFilesAccessGranted(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }
}
