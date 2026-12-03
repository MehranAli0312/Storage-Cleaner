package com.phone.cleaner.junk.remover.storage.boost.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object AppPermissionChecker {

    fun isGranted(context: Context, permission: AppPermission): Boolean {
        return when (permission) {
            AppPermission.MediaAccess -> StoragePermissionCompat.hasStorageAccess(context)
            AppPermission.AudioAccess -> StoragePermissionCompat.hasAudioAccess(context)
            AppPermission.ReadContacts -> isContactsAccessGranted(context)
        }
    }

    fun shouldRequestRuntime(
        activity: Activity,
        permission: AppPermission,
        hasAttemptedRequest: Boolean,
    ): Boolean = when (permission) {
        AppPermission.MediaAccess -> shouldRequestMediaRuntime(activity, hasAttemptedRequest)
        AppPermission.AudioAccess -> shouldRequestAudioRuntime(activity, hasAttemptedRequest)
        AppPermission.ReadContacts -> shouldRequestContactsRuntime(activity, hasAttemptedRequest)
    }

    private fun shouldRequestAudioRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = StoragePermissionCompat.hasAudioAccess(activity),
        permissions = StoragePermissionCompat.requiredAudioPermissions.toList(),
    )

    private fun shouldRequestContactsRuntime(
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

    private fun shouldRequestMediaRuntime(
        activity: Activity,
        hasAttemptedRequest: Boolean,
    ): Boolean = shouldRequestRuntime(
        activity = activity,
        hasAttemptedRequest = hasAttemptedRequest,
        isGranted = StoragePermissionCompat.hasStorageAccess(activity),
        permissions = StoragePermissionCompat.requiredMediaPermissions.toList(),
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

    private fun isContactsAccessGranted(context: Context): Boolean {
        return listOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
        ).all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }
}
