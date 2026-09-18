package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PermissionRequestSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.AppCacheAccessStep

@Composable
internal fun AppCachePermissionSheet(
    step: AppCacheAccessStep?,
    onDismiss: () -> Unit,
    onOpenSettings: (AppCacheAccessStep) -> Unit,
) {
    if (step == null) return

    val appName = stringResource(R.string.app_name)

    when (step) {
        AppCacheAccessStep.UsageAccess -> PermissionRequestSheet(
            visible = true,
            permissionName = stringResource(R.string.usage_access),
            message = stringResource(R.string.app_cache_usage_access_message),
            steps = listOf(stringResource(R.string.accessibility_step_toggle)),
            onDismiss = onDismiss,
            onOpenSettings = { onOpenSettings(step) },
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
            onOpenSettings = { onOpenSettings(step) },
        )
    }
}
