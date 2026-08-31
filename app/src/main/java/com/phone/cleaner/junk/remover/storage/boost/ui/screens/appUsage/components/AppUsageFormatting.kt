package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsageMeasure
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDurationLabel
import com.phone.cleaner.junk.remover.storage.boost.util.usage.toUsageDurationLabel
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date

@StringRes
internal fun AppUsageMetric.labelRes(): Int = when (this) {
    AppUsageMetric.SCREEN_TIME -> R.string.app_usage_metric_screen_time
    AppUsageMetric.NOTIFICATIONS -> R.string.app_usage_metric_notifications
    AppUsageMetric.TIMES_OPENED -> R.string.app_usage_metric_times_opened
}

@StringRes
internal fun AppUsageBreakdown.labelRes(): Int = when (this) {
    AppUsageBreakdown.DAILY -> R.string.app_usage_breakdown_daily
    AppUsageBreakdown.HOURLY -> R.string.app_usage_breakdown_hourly
}

/** "3 hrs, 10 mins" / "18 mins" / "Less than 1 min" / "—". */
@Composable
internal fun usageDurationText(durationMs: Long): String =
    when (val label = durationMs.toUsageDurationLabel()) {
        UsageDurationLabel.None -> stringResource(R.string.app_usage_unavailable)

        UsageDurationLabel.LessThanAMinute ->
            stringResource(R.string.app_usage_duration_less_than_minute)

        is UsageDurationLabel.Minutes ->
            stringResource(R.string.app_usage_duration_minutes, label.minutes)

        is UsageDurationLabel.HoursMinutes ->
            stringResource(R.string.app_usage_duration_hours, label.hours, label.minutes)
    }

/**
 * The big number above the chart: "3 hrs, 10 mins" / "75 Notifications" / "4 Unlocks".
 *
 * [value] is whatever [com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals.headlineValue]
 * returned for the metric, so times opened arrives here as the device unlock count.
 */
@Composable
internal fun metricHeadlineText(metric: AppUsageMetric, value: Long): String = when (metric) {
    AppUsageMetric.SCREEN_TIME -> usageDurationText(value)
    AppUsageMetric.NOTIFICATIONS ->
        stringResource(R.string.app_usage_notifications_total, value.toInt())

    AppUsageMetric.TIMES_OPENED ->
        stringResource(R.string.app_usage_unlocks_total, value.toInt())
}

/** One app's line under its name: "1 hrs, 27 mins" / "14 notifications" / "Opened 8 times". */
@Composable
internal fun metricRowText(metric: AppUsageMetric, measure: UsageMeasure): String = when (metric) {
    AppUsageMetric.SCREEN_TIME -> usageDurationText(measure.screenTimeMs)
    AppUsageMetric.NOTIFICATIONS ->
        stringResource(R.string.app_usage_notifications_count, measure.notificationCount)

    AppUsageMetric.TIMES_OPENED ->
        stringResource(R.string.app_usage_opened_count, measure.timesOpened)
}

/** "Wed, 29 Jul". */
@Composable
internal fun usageDayText(day: UsageDay): String =
    formatDay(day.startMs, stringResource(R.string.app_usage_date_format))

/**
 * "Today" / "Yesterday" / "Wed, 29 Jul".
 *
 * The two most recent days get their everyday names because that is how the design labels
 * the figure the user is most likely to be looking at.
 */
@Composable
internal fun relativeDayText(day: UsageDay): String {
    val today = UsageDayFactory.dayContaining(System.currentTimeMillis())
    val yesterday = UsageDayFactory.shifted(today, dayOffset = -1)

    return when (day.startMs) {
        today.startMs -> stringResource(R.string.app_usage_today)
        yesterday.startMs -> stringResource(R.string.app_usage_yesterday)
        else -> usageDayText(day)
    }
}

/** "Sun" … "Sat", for the labels under a weekly chart. */
@Composable
internal fun weekdayText(dayStartMs: Long): String =
    formatDay(dayStartMs, stringResource(R.string.app_usage_weekday_format))

@Composable
private fun formatDay(timeMs: Long, pattern: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return SimpleDateFormat(pattern, locale).format(Date(timeMs))
}

/**
 * Width the metric chip needs for its own label.
 *
 * The three labels differ enough in length that one width would either clip "Notification
 * received" or leave "Screen time" swimming in empty chip.
 */
internal fun AppUsageMetric.chipWidth(): Dp = when (this) {
    AppUsageMetric.SCREEN_TIME -> 118.dp
    AppUsageMetric.NOTIFICATIONS -> 168.dp
    AppUsageMetric.TIMES_OPENED -> 132.dp
}

/**
 * The headline on a single app's screen.
 *
 * It reads the app's own figure rather than the device's, so times opened says how often
 * this app was opened instead of how often the phone was unlocked.
 */
@Composable
internal fun appHeadlineText(metric: AppUsageMetric, measure: UsageMeasure): String =
    when (metric) {
        AppUsageMetric.SCREEN_TIME -> usageDurationText(measure.screenTimeMs)
        AppUsageMetric.NOTIFICATIONS ->
            stringResource(R.string.app_usage_notifications_total, measure.notificationCount)

        AppUsageMetric.TIMES_OPENED ->
            stringResource(R.string.app_usage_opened_count, measure.timesOpened)
    }
