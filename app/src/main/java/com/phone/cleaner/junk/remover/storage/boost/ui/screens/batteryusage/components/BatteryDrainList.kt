package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainSeverity

private const val ICON_BITMAP_SIZE = 128
private val CardShape = RoundedCornerShape(16.dp)

/**
 * The day's culprits, banded by how hard each app leaned on the battery.
 *
 * Emitted into the caller's list rather than scrolling on its own, so the header, the day
 * picker, the ribbon and the habits card all belong to one scroll instead of a list boxed
 * inside a page.
 */
internal fun LazyListScope.batteryDrainSections(
    groups: List<BatteryDrainGroup>,
    onAppClick: (AppUsageInfo, BatteryDrainSeverity) -> Unit,
) {
    groups.forEach { group ->
        item(key = "header-${group.severity.name}") {
            BatteryDrainSectionHeader(severity = group.severity)
        }

        item(key = "section-${group.severity.name}") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(vertical = 4.dp),
            ) {
                group.apps.forEachIndexed { index, app ->
                    BatteryDrainAppRow(
                        app = app,
                        severity = group.severity,
                        onClick = { onAppClick(app, group.severity) },
                    )
                    if (index < group.apps.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            thickness = 0.5.dp,
                        )
                    }
                }
            }
        }

        item(key = "spacer-${group.severity.name}") { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun BatteryDrainSectionHeader(severity: BatteryDrainSeverity) {
    val accent = severity.accentColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent),
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = stringResource(severity.titleRes),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = stringResource(severity.hintRes),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BatteryDrainAppRow(
    app: AppUsageInfo,
    severity: BatteryDrainSeverity,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app = app)

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = appScreenTimeText(app.foregroundTimeMs),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(8.dp))

        DrainBadge(percent = app.usagePercent, severity = severity)
    }
}

/** The share of the day's foreground time, tinted by the band the row sits in. */
@Composable
private fun DrainBadge(
    percent: Float,
    severity: BatteryDrainSeverity,
) {
    val accent = severity.accentColor()

    Text(
        text = usagePercentText(percent),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = accent,
        ),
    )
}

/** Red for what is worth acting on, brand blue for the middle band, muted for the rest. */
@Composable
internal fun BatteryDrainSeverity.accentColor(): Color = when (this) {
    BatteryDrainSeverity.Heavy -> MaterialTheme.colorScheme.error
    BatteryDrainSeverity.Moderate -> MaterialTheme.colorScheme.primary
    BatteryDrainSeverity.Fine -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun AppIcon(app: AppUsageInfo) {
    val iconBitmap = remember(app.icon) {
        app.icon?.toBitmap(width = ICON_BITMAP_SIZE, height = ICON_BITMAP_SIZE)?.asImageBitmap()
    }

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(7.dp)),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_junk_installed_apk),
                contentDescription = app.appName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}
