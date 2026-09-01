package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus
import java.util.Calendar

/** Hours the phone is normally left plugged in and forgotten. */
private const val OVERNIGHT_START_HOUR = 23
private const val OVERNIGHT_END_HOUR = 7

/**
 * The two habits this screen can honestly report from the battery intent it already reads:
 * how warm the battery is running, and whether it is being charged through the night.
 *
 * Nothing here counts charge cycles or charging sessions — Android exposes no reliable cycle
 * API, and a made-up count would read as fact.
 */
@Composable
internal fun BatteryHabitsCard(
    battery: BatteryUsageStatus,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val temperatureText = battery.temperatureCelsius?.let { celsius ->
        stringResource(
            R.string.battery_habits_temperature_value,
            String.format(locale, "%.1f", celsius),
        )
    } ?: stringResource(R.string.battery_usage_unavailable)

    // Recomputed whenever the battery broadcast lands, which is often enough for an
    // hour-of-day window and avoids a clock this screen would otherwise have to own.
    val isOvernightCharging = remember(battery) {
        battery.isCharging && isOvernightHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(14.dp),
    ) {
        Text(
            text = stringResource(R.string.battery_habits_title),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_battery_temp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = stringResource(R.string.battery_habits_temperature),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )

            Text(
                text = temperatureText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }

        if (isOvernightCharging) {
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    painter = painterResource(R.drawable.ic_red_info),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = stringResource(R.string.battery_habits_overnight),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

/** The window wraps past midnight, so it is two ranges rather than one. */
private fun isOvernightHour(hour: Int): Boolean =
    hour >= OVERNIGHT_START_HOUR || hour <= OVERNIGHT_END_HOUR
