package com.phone.cleaner.junk.remover.storage.boost.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object AppPermissionChecker {

    fun isGranted(context: Context, permission: AppPermission): Boolean {
        return when (permission) {
            AppPermission.AllFilesAccess -> isAllFilesAccessGranted(context)
            AppPermission.ModifySystemSettings -> Settings.System.canWrite(context)
            AppPermission.ReadContacts -> isContactsAccessGranted(context)
            AppPermission.UsageAccess -> UsageAccessHelper.isGranted(context)
            AppPermission.NotificationAccess -> isNotificationAccessGranted(context)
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
    ): Boolean {
        if (isContactsAccessGranted(activity)) return false
        if (!hasAttemptedRequest) return true

        val canExplainRead = ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.READ_CONTACTS,
        )
        val canExplainWrite = ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.WRITE_CONTACTS,
        )
        return canExplainRead || canExplainWrite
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
