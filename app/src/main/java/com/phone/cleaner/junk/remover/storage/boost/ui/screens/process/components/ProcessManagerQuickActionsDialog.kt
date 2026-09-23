package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekAction
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekStat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.displayName
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.lastUsedText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.sizeBytes
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DTealEnd
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun ProcessManagerQuickActionsDialog(
    app: AppInfo,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onToggleSelect: () -> Unit,
    onGooglePlay: () -> Unit,
    onShareApk: () -> Unit,
    onUninstall: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    AppPeekDialog(
        packageName = app.packageName,
        appName = app.displayName(),
        stats = listOf(
            AppPeekStat(
                label = stringResource(R.string.am_stat_size),
                value = app.sizeBytes.formatStorageSize(),
            ),
            AppPeekStat(
                label = stringResource(R.string.am_stat_last_used),
                value = app.lastUsedText(),
            ),
            AppPeekStat(
                label = stringResource(R.string.am_stat_version),
                value = app.versionName.ifBlank { app.versionCode.toString() },
            ),
        ),
        actions = listOf(
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_select,
                tint = Icon3DTealEnd,
                label = stringResource(if (isSelected) R.string.am_action_deselect else R.string.am_action_select),
                onClick = onToggleSelect,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_open,
                tint = colorScheme.primary,
                label = stringResource(R.string.am_action_open),
                onClick = onOpen,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_info,
                tint = Icon3DIndigoEnd,
                label = stringResource(R.string.am_action_app_info),
                onClick = onAppInfo,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_store,
                tint = Green,
                label = stringResource(R.string.google_play),
                onClick = onGooglePlay,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_share,
                tint = Icon3DAmberEnd,
                label = stringResource(R.string.share_apk),
                onClick = onShareApk,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_uninstall,
                tint = colorScheme.error,
                label = stringResource(R.string.uninstall_button),
                labelColor = colorScheme.error,
                onClick = onUninstall,
            ),
        ),
        onDismiss = onDismiss,
    )
}
