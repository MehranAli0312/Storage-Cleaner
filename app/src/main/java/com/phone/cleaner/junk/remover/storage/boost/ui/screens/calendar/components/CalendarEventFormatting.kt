package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.EventRecurrence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceDay
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceFrequency
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** "August 2026" — the month card header. */
@Composable
internal fun rememberMonthLabel(monthStartMs: Long): String {
    val pattern = stringResource(R.string.calendar_month_format)
    return rememberFormatted(pattern, monthStartMs)
}

/**
 * "Aug 21,2026 . 8:00 AM" for a timed event, or just the date for an all-day one, which
 * has no meaningful clock time to show.
 */
@Composable
internal fun rememberEventDateLabel(startMs: Long, isAllDay: Boolean): String {
    val pattern = stringResource(
        if (isAllDay) R.string.calendar_event_date_format
        else R.string.calendar_event_date_time_format,
    )
    return rememberFormatted(pattern, startMs)
}

/** "Repeat weekly. Fri", or null for a one-off event, which shows no chip at all. */
@Composable
internal fun rememberRecurrenceLabel(recurrence: EventRecurrence?): String? {
    if (recurrence == null) return null

    val frequencyLabel = stringResource(
        when (recurrence.frequency) {
            RecurrenceFrequency.DAILY -> R.string.calendar_repeat_daily
            RecurrenceFrequency.WEEKLY -> R.string.calendar_repeat_weekly
            RecurrenceFrequency.MONTHLY -> R.string.calendar_repeat_monthly
            RecurrenceFrequency.YEARLY -> R.string.calendar_repeat_yearly
        },
    )

    if (recurrence.daysOfWeek.isEmpty()) return frequencyLabel

    val separator = stringResource(R.string.calendar_repeat_day_separator)
    val days = recurrence.daysOfWeek.map { day -> stringResource(day.labelRes) }
    return stringResource(
        R.string.calendar_repeat_with_days,
        frequencyLabel,
        days.joinToString(separator),
    )
}

private val RecurrenceDay.labelRes: Int
    get() = when (this) {
        RecurrenceDay.SUNDAY -> R.string.calendar_day_sun
        RecurrenceDay.MONDAY -> R.string.calendar_day_mon
        RecurrenceDay.TUESDAY -> R.string.calendar_day_tue
        RecurrenceDay.WEDNESDAY -> R.string.calendar_day_wed
        RecurrenceDay.THURSDAY -> R.string.calendar_day_thu
        RecurrenceDay.FRIDAY -> R.string.calendar_day_fri
        RecurrenceDay.SATURDAY -> R.string.calendar_day_sat
    }

@Composable
private fun rememberFormatted(pattern: String, timeMs: Long): String = remember(pattern, timeMs) {
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timeMs))
}
