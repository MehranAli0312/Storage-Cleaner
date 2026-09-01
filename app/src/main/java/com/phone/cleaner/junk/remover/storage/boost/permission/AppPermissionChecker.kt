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

    fun allGranted(context: Context, permissions: List<AppPermission>): Boolean {
        return permissions.all { isGranted(context, it) }
    }

    /**
     * After the user denies contacts permission twice (or selects "Don't ask again"),
     * the system dialog no longer appears — open app settings instead.
     */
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

    /** Calendar is the same one-dialog-then-settings story that contacts is. */
    fun shouldRequestCalendarRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = CalendarPermissionHelper.hasReadWriteCalendar(activity),
        permissions = CalendarPermissionHelper.readWritePermissions.toList(),
    )

    /**
     * Whether the system will still raise a dialog, or whether the only way left is
     * settings.
     *
     * The rationale flag is the platform's own answer to "would asking again do anything",
     * and it only becomes meaningful once the app has asked at least once — before that a
     * false reading would send a first-time user to settings for no reason.
     */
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

    /**
     * Whether this app is in the platform's list of enabled notification listeners.
     *
     * Notification access is not a manifest permission the user can be prompted for — it is
     * a per-app toggle in Settings, and this is the only way to ask about it.
     */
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
