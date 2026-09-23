package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.EventRecurrence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceDay
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceFrequency
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SKELETON_MONTH_YEAR = "MMMMyyyy"
private const val SKELETON_SHORT_MONTH_YEAR = "MMMyyyy"
private const val SKELETON_SHORT_MONTH = "MMM"
private const val SKELETON_DAY = "dd"
private const val SKELETON_WEEKDAY = "EEEE"
private const val SKELETON_FULL_DATE = "EEEdMMMyyyy"

@Composable
internal fun rememberSkeletonLabel(skeleton: String, timeMs: Long): String = remember(skeleton, timeMs) {
    val locale = Locale.getDefault()
    val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
    SimpleDateFormat(pattern, locale).format(Date(timeMs))
}

@Composable
internal fun rememberMonthYearLabel(timeMs: Long): String = rememberSkeletonLabel(SKELETON_MONTH_YEAR, timeMs)

@Composable
internal fun rememberShortMonthYearLabel(timeMs: Long): String = rememberSkeletonLabel(SKELETON_SHORT_MONTH_YEAR, timeMs)

@Composable
internal fun rememberShortMonthLabel(timeMs: Long): String =
    rememberSkeletonLabel(SKELETON_SHORT_MONTH, timeMs).uppercase(Locale.getDefault())

@Composable
internal fun rememberDayOfMonthLabel(timeMs: Long): String = rememberSkeletonLabel(SKELETON_DAY, timeMs)

@Composable
internal fun rememberWeekdayLabel(timeMs: Long): String =
    rememberSkeletonLabel(SKELETON_WEEKDAY, timeMs).uppercase(Locale.getDefault())

@Composable
internal fun rememberTimeLabel(event: CalendarEvent): String {
    if (event.isAllDay) return stringResource(R.string.calendar_all_day)
    val context = LocalContext.current
    return remember(event.startMs) { DateFormat.getTimeFormat(context).format(Date(event.startMs)) }
}

@Composable
internal fun rememberEventMetaLabel(event: CalendarEvent): String {
    val time = rememberTimeLabel(event)
    if (event.accountName.isBlank()) return time
    return stringResource(R.string.calendar_event_meta, time, event.accountName.bidiIsolate())
}

@Composable
internal fun rememberFullDateLabel(event: CalendarEvent): String {
    val date = rememberSkeletonLabel(SKELETON_FULL_DATE, event.startMs)
    return stringResource(R.string.calendar_event_meta, date, rememberTimeLabel(event))
}

@Composable
internal fun rememberRelativeLabel(timeMs: Long): String = remember(timeMs) {
    DateUtils.getRelativeTimeSpanString(
        timeMs,
        System.currentTimeMillis(),
        DateUtils.DAY_IN_MILLIS,
    ).toString()
}

@Composable
internal fun rememberRecurrenceChipLabel(recurrence: EventRecurrence?): String? {
    if (recurrence == null) return null
    if (recurrence.daysOfWeek.isEmpty()) return stringResource(recurrence.frequency.everyRes)
    val separator = stringResource(R.string.calendar_repeat_day_separator)
    return recurrence.daysOfWeek.map { day -> stringResource(day.labelRes) }.joinToString(separator)
}

@Composable
internal fun rememberRecurrenceLabel(recurrence: EventRecurrence?): String? {
    if (recurrence == null) return null
    val everyLabel = stringResource(recurrence.frequency.everyRes)
    if (recurrence.daysOfWeek.isEmpty()) return everyLabel
    return stringResource(
        R.string.calendar_repeat_with_days,
        everyLabel,
        rememberRecurrenceChipLabel(recurrence).orEmpty(),
    )
}

@get:StringRes
internal val RecurrenceFrequency.titleRes: Int
    get() = when (this) {
        RecurrenceFrequency.DAILY -> R.string.calendar_frequency_daily
        RecurrenceFrequency.WEEKLY -> R.string.calendar_frequency_weekly
        RecurrenceFrequency.MONTHLY -> R.string.calendar_frequency_monthly
        RecurrenceFrequency.YEARLY -> R.string.calendar_frequency_yearly
    }

@get:StringRes
private val RecurrenceFrequency.everyRes: Int
    get() = when (this) {
        RecurrenceFrequency.DAILY -> R.string.calendar_every_day
        RecurrenceFrequency.WEEKLY -> R.string.calendar_every_week
        RecurrenceFrequency.MONTHLY -> R.string.calendar_every_month
        RecurrenceFrequency.YEARLY -> R.string.calendar_every_year
    }

@get:StringRes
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
