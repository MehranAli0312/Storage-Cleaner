package com.phone.cleaner.junk.remover.storage.boost.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object StoragePermissionCompat {

    val requiredMediaPermissions: Array<String>
        get() = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
            )

            else -> legacyStoragePermissions
        }

    val requiredAudioPermissions: Array<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            legacyStoragePermissions
        }

    private val legacyStoragePermissions: Array<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            )
        }

    val mediaPermissionRequest: Array<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            requiredMediaPermissions + Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        } else {
            requiredMediaPermissions
        }

    fun hasStorageAccess(context: Context): Boolean = allGranted(context, requiredMediaPermissions)

    fun hasAudioAccess(context: Context): Boolean = allGranted(context, requiredAudioPermissions)

    private fun allGranted(context: Context, permissions: Array<String>): Boolean =
        permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
        }
}
