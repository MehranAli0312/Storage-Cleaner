package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageEntry
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow

@Composable
internal fun AppUsageAppRow(
    app: AppUsageEntry,
    metric: AppUsageMetric,
    share: Float,
    shape: Shape,
    onClick: () -> Unit,
    onPeek: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppListRow(
        packageName = app.packageName,
        title = app.appName.ifBlank { app.packageName },
        subtitle = metricRowText(metric = metric, measure = app.measure),
        shape = shape,
        share = share,
        shareColor = metric.heroPalette().end,
        onClick = onClick,
        onLongClick = onPeek,
        modifier = modifier,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_setting_chevron),
            contentDescription = stringResource(R.string.app_usage_app_details),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
