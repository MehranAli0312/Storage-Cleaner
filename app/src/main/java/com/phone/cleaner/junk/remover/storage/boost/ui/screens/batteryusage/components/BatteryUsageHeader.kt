package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryEstimate
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus

private const val LOW_BATTERY_LEVEL = 20

/**
 * Live battery level with its progress bar, plus the selected day's screen-on total.
 * The estimate label only appears when the platform actually reports one.
 */
@Composable
internal fun BatteryUsageHeader(
    battery: BatteryUsageStatus,
    screenOnTimeMs: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.battery_usage_level, battery.level),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            BatteryEstimateLabel(battery = battery)
        }

        Spacer(Modifier.height(12.dp))

        BatteryLevelBar(
            level = battery.level,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.battery_usage_screen_on_time),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = usageDurationText(screenOnTimeMs),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BatteryEstimateLabel(battery: BatteryUsageStatus) {
    val text = when (val estimate = battery.estimate) {
        is BatteryEstimate.UntilFull -> stringResource(
            R.string.battery_usage_until_full,
            estimateDurationText(estimate.remainingMs),
        )

        is BatteryEstimate.UntilEmpty -> stringResource(
            R.string.battery_usage_time_left,
            estimateDurationText(estimate.remainingMs),
        )

        // Devices that report no usable estimate fall back to the plain charging state,
        // and to nothing at all while discharging, rather than to an invented number.
        BatteryEstimate.Unavailable ->
            if (battery.isCharging) stringResource(R.string.battery_usage_charging) else null
    }

    if (text != null) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
            ),
        )
    }
}

@Composable
private fun BatteryLevelBar(
    level: Int,
    modifier: Modifier = Modifier,
) {
    val fraction = (level / 100f).coerceIn(0f, 1f)
    val fillColor = if (level <= LOW_BATTERY_LEVEL) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(43.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(fillColor),
            )
        }
    }
}
