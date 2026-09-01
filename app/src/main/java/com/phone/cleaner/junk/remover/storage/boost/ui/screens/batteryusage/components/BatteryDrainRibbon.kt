package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R

/** Shared with the loading skeleton so the band does not change height once it loads. */
internal val RibbonHeight = 10.dp

/**
 * One band for the selected day: the share of it the screen was on against the standby that
 * made up the rest. [daySpanMs] is only the part of the day that has actually happened, so
 * today is not drawn as mostly standby purely because the evening has not arrived.
 *
 * A day with nothing measured leaves the band empty instead of inventing a shape.
 */
@Composable
internal fun BatteryDrainRibbon(
    screenOnTimeMs: Long,
    daySpanMs: Long,
    modifier: Modifier = Modifier,
) {
    val screenOnFraction = if (daySpanMs > 0L) {
        (screenOnTimeMs.toFloat() / daySpanMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val standbyMs = (daySpanMs - screenOnTimeMs).coerceAtLeast(0L)
    val screenOnColor = MaterialTheme.colorScheme.primary
    val standbyColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.battery_drain_ribbon_title),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(RibbonHeight)
                .clip(RoundedCornerShape(RibbonHeight / 2))
                .background(standbyColor),
        ) {
            if (screenOnFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(screenOnFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(RibbonHeight / 2))
                        .background(screenOnColor),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            RibbonLegend(
                color = screenOnColor,
                label = stringResource(R.string.battery_drain_screen_on),
                value = usageDurationText(screenOnTimeMs),
            )

            Spacer(Modifier.width(16.dp))

            RibbonLegend(
                color = standbyColor,
                label = stringResource(R.string.battery_drain_standby),
                value = usageDurationText(standbyMs),
            )
        }
    }
}

@Composable
private fun RibbonLegend(
    color: Color,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )

        Spacer(Modifier.width(6.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
    }
}
