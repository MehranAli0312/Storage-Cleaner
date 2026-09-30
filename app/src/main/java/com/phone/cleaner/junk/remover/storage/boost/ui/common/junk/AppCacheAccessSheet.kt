package com.phone.cleaner.junk.remover.storage.boost.ui.common.junk

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilitySettings
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerAccessibilitySheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models.ProcessPermissionSheetType

@Composable
fun AppCacheAccessSheet(
    step: AppCacheAccessStep?,
    onDismiss: () -> Unit,
    canOpenSettings: () -> Boolean = { true },
) {
    if (step == null) return

    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current

    val openSettings: () -> Unit = {
        if (canOpenSettings()) {
            onDismiss()
            when (step) {
                AppCacheAccessStep.UsageAccess -> permissionManager.openPermissionSettings(
                    context,
                    AppPermission.UsageAccess,
                )

                AppCacheAccessStep.Accessibility -> CleanerAccessibilitySettings.open(context)
            }
        }
    }

    when (step) {
        AppCacheAccessStep.UsageAccess -> ProcessManagerAccessibilitySheet(
            visible = true,
            onDismiss = onDismiss,
            onOpenSettings = openSettings,
            type = ProcessPermissionSheetType.USAGE_ACCESS,
            message = stringResource(R.string.app_cache_usage_access_message),
            privacyNote = null,
        )

        AppCacheAccessStep.Accessibility -> ProcessManagerAccessibilitySheet(
            visible = true,
            onDismiss = onDismiss,
            onOpenSettings = openSettings,
            type = ProcessPermissionSheetType.ACCESSIBILITY,
            message = stringResource(R.string.app_cache_accessibility_message),
            privacyNote = null,
        )
    }
}
