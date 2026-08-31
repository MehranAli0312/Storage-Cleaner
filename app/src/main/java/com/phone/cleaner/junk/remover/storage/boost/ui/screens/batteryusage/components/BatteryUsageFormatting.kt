package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDurationLabel
import com.phone.cleaner.junk.remover.storage.boost.util.usage.toUsageDurationLabel
import java.text.SimpleDateFormat
import java.util.Date

/** "1 h 22 min" / "18 min" / "Less than 1 min" / "—". */
@Composable
internal fun usageDurationText(durationMs: Long): String =
    when (val label = durationMs.toUsageDurationLabel()) {
        UsageDurationLabel.None -> stringResource(R.string.battery_usage_unavailable)

        UsageDurationLabel.LessThanAMinute ->
            stringResource(R.string.battery_usage_duration_less_than_minute)

        is UsageDurationLabel.Minutes ->
            stringResource(R.string.battery_usage_duration_minutes, label.minutes)

        is UsageDurationLabel.HoursMinutes ->
            stringResource(R.string.battery_usage_duration_hours, label.hours, label.minutes)
    }

/**
 * "1 h 22 min" / "18 min" / "Less than 1 min".
 *
 * Unlike [usageDurationText] there is no unavailable case: the platform only hands out an
 * estimate it can actually measure, so a zero-length one means the remaining time is under
 * the reporting granularity.
 */
@Composable
internal fun estimateDurationText(remainingMs: Long): String =
    when (val label = remainingMs.toUsageDurationLabel()) {
        UsageDurationLabel.None, UsageDurationLabel.LessThanAMinute ->
            stringResource(R.string.battery_usage_duration_less_than_minute)

        is UsageDurationLabel.Minutes ->
            stringResource(R.string.battery_usage_duration_minutes, label.minutes)

        is UsageDurationLabel.HoursMinutes ->
            stringResource(R.string.battery_usage_duration_hours, label.hours, label.minutes)
    }

/** "2 h 55 min on screen" / "18 min on screen" / "Less than 1 min on screen". */
@Composable
internal fun appScreenTimeText(foregroundTimeMs: Long): String =
    when (val label = foregroundTimeMs.toUsageDurationLabel()) {
        UsageDurationLabel.None, UsageDurationLabel.LessThanAMinute ->
            stringResource(R.string.battery_usage_app_time_less_than_minute)

        is UsageDurationLabel.Minutes ->
            stringResource(R.string.battery_usage_app_time_minutes, label.minutes)

        is UsageDurationLabel.HoursMinutes ->
            stringResource(R.string.battery_usage_app_time_hours, label.hours, label.minutes)
    }

@Composable
internal fun usageDayText(day: UsageDay): String {
    val pattern = stringResource(R.string.battery_usage_date_format)
    val locale = LocalConfiguration.current.locales[0]
    return SimpleDateFormat(pattern, locale).format(Date(day.startMs))
}

@Composable
internal fun usagePercentText(percent: Float): String {
    val locale = LocalConfiguration.current.locales[0]
    return stringResource(
        R.string.battery_usage_app_percent,
        String.format(locale, "%.1f", percent),
    )
}
