package com.phone.cleaner.junk.remover.storage.boost.ui.common.junk

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilitySettings
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PermissionRequestSheet

@Composable
fun AppCacheAccessSheet(
    step: AppCacheAccessStep?,
    onDismiss: () -> Unit,
    canOpenSettings: () -> Boolean = { true },
) {
    if (step == null) return

    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val appName = stringResource(R.string.app_name)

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
        AppCacheAccessStep.UsageAccess -> PermissionRequestSheet(
            visible = true,
            permissionName = stringResource(R.string.usage_access),
            message = stringResource(R.string.app_cache_usage_access_message),
            steps = listOf(stringResource(R.string.accessibility_step_toggle)),
            onDismiss = onDismiss,
            onOpenSettings = openSettings,
        )

        AppCacheAccessStep.Accessibility -> PermissionRequestSheet(
            visible = true,
            permissionName = stringResource(R.string.accessibility),
            message = stringResource(R.string.app_cache_accessibility_message),
            steps = listOf(
                stringResource(R.string.accessibility_step_find_app, appName),
                stringResource(R.string.accessibility_step_toggle),
                stringResource(R.string.accessibility_step_allow),
            ),
            onDismiss = onDismiss,
            onOpenSettings = openSettings,
        )
    }
}
