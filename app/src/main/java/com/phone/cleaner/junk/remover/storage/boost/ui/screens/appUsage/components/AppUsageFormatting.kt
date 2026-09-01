package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsageMeasure
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOUR_MS
import com.phone.cleaner.junk.remover.storage.boost.util.usage.MINUTE_MS
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDurationLabel
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeek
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

/**
 * The name of the tool this metric is the whole point of — the app bar title on the list.
 *
 * Times opened has no tool of its own: it is secondary text on a Screen time row, so it
 * falls back to the Screen time title rather than naming a screen that does not exist.
 */
@StringRes
internal fun AppUsageMetric.toolTitleRes(): Int = when (this) {
    AppUsageMetric.NOTIFICATIONS -> R.string.tool_notification_stats
    AppUsageMetric.SCREEN_TIME, AppUsageMetric.TIMES_OPENED -> R.string.tool_app_usage
}

/**
 * How one slot of [UsageTrendChart] is written down: "2h" / "45m" for a duration, the plain
 * figure for a count.
 *
 * Not a composable, because the chart takes a plain lambda — it draws whatever it is handed
 * and leaves the wording to whoever measured it.
 */
internal fun AppUsageMetric.chartAxisFormatter(context: Context): (Long) -> String = when (this) {
    AppUsageMetric.SCREEN_TIME -> { value ->
        if (value >= HOUR_MS) {
            context.getString(R.string.app_usage_chart_hours, (value / HOUR_MS).toInt())
        } else {
            context.getString(R.string.app_usage_chart_minutes, (value / MINUTE_MS).toInt())
        }
    }

    AppUsageMetric.NOTIFICATIONS, AppUsageMetric.TIMES_OPENED -> { value ->
        context.getString(R.string.app_usage_chart_count, value.toInt())
    }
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

/**
 * One app's line under its name: "1 hrs, 27 mins · Opened 8 times" / "14 notifications".
 *
 * Times opened rides along on the Screen time row because it is the number that explains
 * the duration — an hour across forty pick-ups is a different habit from an hour in one
 * sitting. It is never ranked on, so it never gets a line of its own.
 */
@Composable
internal fun metricRowText(metric: AppUsageMetric, measure: UsageMeasure): String = when (metric) {
    AppUsageMetric.SCREEN_TIME -> {
        val duration = usageDurationText(measure.screenTimeMs)
        if (measure.timesOpened > 0) {
            stringResource(
                R.string.app_usage_row_secondary,
                duration,
                stringResource(R.string.app_usage_opened_count, measure.timesOpened),
            )
        } else {
            duration
        }
    }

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

/**
 * "This week", or "12 May – 18 May" for any earlier one.
 *
 * The week the user is in gets its everyday name for the same reason a day does: it is the
 * one they are most likely to be looking at, and naming it saves them reading two dates to
 * work out that it is simply now.
 */
@Composable
internal fun weekRangeText(week: UsageWeek): String {
    val today = UsageDayFactory.dayContaining(System.currentTimeMillis())
    if (week.days.any { it.startMs == today.startMs }) {
        return stringResource(R.string.app_usage_this_week)
    }

    val pattern = stringResource(R.string.app_usage_week_day_format)
    return stringResource(
        R.string.app_usage_week_range,
        formatDay(week.days.first().startMs, pattern),
        formatDay(week.days.last().startMs, pattern),
    )
}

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
