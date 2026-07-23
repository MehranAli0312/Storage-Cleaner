package com.example.alldoccompose.ui.vm.contact

import android.content.Context
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.AppPermissionChecker

internal object ContactFeatureLoadPolicy {

    fun shouldSkipReload(force: Boolean, hasLoadedData: Boolean, isScanning: Boolean): Boolean {
        return !force && hasLoadedData && !isScanning
    }

    fun permissionDenied(context: Context): Boolean {
        return !AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)
    }
}
