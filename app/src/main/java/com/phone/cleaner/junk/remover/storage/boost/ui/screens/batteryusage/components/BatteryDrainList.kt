package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainSeverity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition

private val DrainBadgeShape = RoundedCornerShape(10.dp)
private const val PERCENT_SCALE = 100f
private const val BADGE_BACKGROUND_ALPHA = 0.12f

internal fun LazyListScope.batteryDrainSections(
    groups: List<BatteryDrainGroup>,
    onAppClick: (AppUsageInfo, BatteryDrainSeverity) -> Unit,
    onAppPeek: (AppUsageInfo) -> Unit,
) {
    groups.forEach { group ->
        item(key = "header-${group.severity.name}", contentType = "drain_header") {
            BatteryDrainSectionHeader(severity = group.severity)
        }

        itemsIndexed(
            items = group.apps,
            key = { _, app -> "${group.severity.name}-${app.packageName}" },
            contentType = { _, _ -> "drain_app" },
        ) { index, app ->
            val accent = group.severity.accentColor()
            AppListRow(
                packageName = app.packageName,
                title = app.appName.ifBlank { app.packageName },
                subtitle = appScreenTimeText(app.foregroundTimeMs),
                shape = listPosition(index, group.apps.size).shape(),
                share = app.usagePercent / PERCENT_SCALE,
                shareColor = accent,
                onClick = { onAppClick(app, group.severity) },
                onLongClick = { onAppPeek(app) },
            ) {
                DrainBadge(percent = app.usagePercent, accent = accent)
            }
        }

        item(key = "spacer-${group.severity.name}", contentType = "drain_spacer") {
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun BatteryDrainSectionHeader(severity: BatteryDrainSeverity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(severity.accentColor()),
        )

        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(severity.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = stringResource(severity.hintRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DrainBadge(
    percent: Float,
    accent: Color,
) {
    Text(
        text = usagePercentText(percent),
        modifier = Modifier
            .clip(DrainBadgeShape)
            .background(accent.copy(alpha = BADGE_BACKGROUND_ALPHA))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = accent,
        ),
        maxLines = 1,
    )
}

@Composable
internal fun BatteryDrainSeverity.accentColor(): Color = when (this) {
    BatteryDrainSeverity.Heavy -> MaterialTheme.colorScheme.error
    BatteryDrainSeverity.Moderate -> MaterialTheme.colorScheme.primary
    BatteryDrainSeverity.Fine -> MaterialTheme.colorScheme.onSurfaceVariant
}
