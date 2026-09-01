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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryEstimate
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus

private const val LOW_BATTERY_LEVEL = 20

/**
 * The live battery reading, kept to one compact strip: level, its bar and the platform's own
 * estimate. Deliberately not a hero — the apps below are what the screen is about, and the
 * strip is only here so the reader knows what the drain is being spent from.
 */
@Composable
internal fun BatteryUsageHeader(
    battery: BatteryUsageStatus,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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

        Spacer(Modifier.height(10.dp))

        BatteryLevelBar(level = battery.level)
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
            .height(8.dp)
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
