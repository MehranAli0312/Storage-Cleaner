package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekAction
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekStat
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private const val HEAVY_BADGE_ALPHA = 0.12f

@Composable
internal fun DataUsageQuickActionsDialog(
    usage: AppDataUsage,
    totalBytes: Long,
    isHeavy: Boolean,
    onDismiss: () -> Unit,
    onDetails: () -> Unit,
    onLimit: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    AppPeekDialog(
        packageName = usage.app.packageName,
        appName = usage.app.appName,
        badge = if (isHeavy) {
            AppPeekBadge(
                text = stringResource(R.string.data_usage_heavy),
                background = colorScheme.error.copy(alpha = HEAVY_BADGE_ALPHA),
                content = colorScheme.error,
            )
        } else {
            null
        },
        stats = listOfNotNull(
            AppPeekStat(
                label = stringResource(R.string.du_stat_data_used),
                value = usage.bytes.formatStorageSize(),
            ),
            sharePercentText(bytes = usage.bytes, totalBytes = totalBytes)?.let { share ->
                AppPeekStat(
                    label = stringResource(R.string.du_stat_share),
                    value = share,
                )
            },
        ),
        actions = listOf(
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_details,
                tint = Icon3DVioletEnd,
                label = stringResource(R.string.app_usage_app_details),
                onClick = onDetails,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_data_limit,
                tint = Icon3DAmberEnd,
                label = stringResource(R.string.data_usage_limit_in_settings),
                onClick = onLimit,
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
        ),
        onDismiss = onDismiss,
    )
}
