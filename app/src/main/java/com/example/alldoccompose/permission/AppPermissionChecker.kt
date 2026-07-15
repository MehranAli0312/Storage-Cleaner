package com.example.alldoccompose.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat

object AppPermissionChecker {

    fun isGranted(context: Context, permission: AppPermission): Boolean {
        return when (permission) {
            AppPermission.AllFilesAccess -> isAllFilesAccessGranted(context)
            AppPermission.ModifySystemSettings -> Settings.System.canWrite(context)
        }
    }

    fun allGranted(context: Context, permissions: List<AppPermission>): Boolean {
        return permissions.all { isGranted(context, it) }
    }

    private fun isAllFilesAccessGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ).all { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}
