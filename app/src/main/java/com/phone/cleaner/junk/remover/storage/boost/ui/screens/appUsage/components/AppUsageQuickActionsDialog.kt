package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageEntry
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekAction
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekStat
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import java.text.NumberFormat

@Composable
internal fun AppUsageQuickActionsDialog(
    app: AppUsageEntry,
    metric: AppUsageMetric,
    onDismiss: () -> Unit,
    onDetails: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    AppPeekDialog(
        packageName = app.packageName,
        appName = app.appName,
        stats = listOf(
            AppPeekStat(
                label = stringResource(R.string.app_usage_metric_screen_time),
                value = usageDurationText(app.measure.screenTimeMs),
            ),
            AppPeekStat(
                label = stringResource(R.string.app_usage_metric_times_opened),
                value = numberFormat.format(app.measure.timesOpened),
            ),
            AppPeekStat(
                label = stringResource(R.string.au_stat_notifications),
                value = numberFormat.format(app.measure.notificationCount),
            ),
        ),
        actions = listOf(
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_details,
                tint = metric.heroPalette().end,
                label = stringResource(R.string.app_usage_app_details),
                onClick = onDetails,
            ),
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_open,
                tint = MaterialTheme.colorScheme.primary,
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
