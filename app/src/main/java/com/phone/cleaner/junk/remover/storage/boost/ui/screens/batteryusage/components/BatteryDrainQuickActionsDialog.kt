package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekAction
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekStat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainSeverity
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd

private const val BADGE_BACKGROUND_ALPHA = 0.12f

@Composable
internal fun BatteryDrainQuickActionsDialog(
    app: AppUsageInfo,
    severity: BatteryDrainSeverity,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onHibernate: () -> Unit,
) {
    val accent = severity.accentColor()
    AppPeekDialog(
        packageName = app.packageName,
        appName = app.appName,
        badge = AppPeekBadge(
            text = stringResource(severity.titleRes),
            background = accent.copy(alpha = BADGE_BACKGROUND_ALPHA),
            content = accent,
        ),
        stats = listOf(
            AppPeekStat(
                label = stringResource(R.string.bu_stat_battery_used),
                value = usagePercentText(app.usagePercent),
            ),
            AppPeekStat(
                label = stringResource(R.string.app_usage_metric_screen_time),
                value = usageDurationText(app.foregroundTimeMs),
            ),
        ),
        actions = listOf(
            AppPeekAction(
                iconRes = R.drawable.ic_app_action_stop,
                tint = Icon3DRoseEnd,
                label = stringResource(R.string.bu_action_hibernate),
                onClick = onHibernate,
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
