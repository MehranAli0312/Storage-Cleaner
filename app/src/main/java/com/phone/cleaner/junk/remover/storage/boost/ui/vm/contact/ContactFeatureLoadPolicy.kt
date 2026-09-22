package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker

internal object ContactFeatureLoadPolicy {

    fun shouldSkipReload(
        force: Boolean,
        hasLoadedData: Boolean,
        isScanning: Boolean,
        loadedVersion: Long?,
        currentVersion: Long,
    ): Boolean {
        return !force && hasLoadedData && !isScanning && loadedVersion == currentVersion
    }

    fun permissionDenied(context: Context): Boolean {
        return !AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)
    }
}
