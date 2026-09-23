package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListHeroCard
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val RibbonHeight = 10.dp

@Composable
internal fun BatteryDrainHero(
    screenOnTimeMs: Long,
    daySpanMs: Long,
    modifier: Modifier = Modifier,
) {
    val screenOnFraction = if (daySpanMs > 0L) {
        (screenOnTimeMs.toFloat() / daySpanMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = screenOnFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "batteryDrainRibbon",
    )
    val standbyMs = (daySpanMs - screenOnTimeMs).coerceAtLeast(0L)
    val screenOnColor = MaterialTheme.colorScheme.primary
    val standbyColor = AppTheme.extendedColors.pedestalShade

    AppListHeroCard(
        iconRes = R.drawable.ic_tool_glyph_battery_drain,
        palette = Icon3DPalette.Rose,
        label = stringResource(R.string.battery_drain_screen_on),
        value = usageDurationText(screenOnTimeMs),
        caption = stringResource(R.string.battery_drain_ribbon_title),
        modifier = modifier,
    ) {
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(RibbonHeight)
                .clip(CircleShape)
                .background(standbyColor),
        ) {
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(screenOnColor),
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            RibbonLegend(
                color = screenOnColor,
                label = stringResource(R.string.battery_drain_screen_on),
                value = usageDurationText(screenOnTimeMs),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            RibbonLegend(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                label = stringResource(R.string.battery_drain_standby),
                value = usageDurationText(standbyMs),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RibbonLegend(
    color: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            modifier = Modifier.padding(top = 3.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}
