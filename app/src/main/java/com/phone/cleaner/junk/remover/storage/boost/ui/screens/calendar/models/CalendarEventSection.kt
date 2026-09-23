package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceFrequency
import java.util.Calendar

@Immutable
internal sealed interface CalendarSectionHeader {
    data class Month(val monthStartMs: Long) : CalendarSectionHeader

    data class Frequency(val frequency: RecurrenceFrequency) : CalendarSectionHeader
}

@Immutable
internal data class CalendarEventSection(
    val key: String,
    val header: CalendarSectionHeader,
    val events: List<CalendarEvent>,
)

internal fun List<CalendarEvent>.toSections(category: CalendarJunkCategory): List<CalendarEventSection> =
    if (category == CalendarJunkCategory.REPEATING) groupByFrequency() else groupByMonth()

private fun List<CalendarEvent>.groupByFrequency(): List<CalendarEventSection> {
    val byFrequency = groupBy { it.recurrence?.frequency ?: RecurrenceFrequency.DAILY }
    return RecurrenceFrequency.entries.mapNotNull { frequency ->
        byFrequency[frequency]?.let { events ->
            CalendarEventSection(
                key = "frequency_${frequency.name}",
                header = CalendarSectionHeader.Frequency(frequency),
                events = events,
            )
        }
    }
}

private fun List<CalendarEvent>.groupByMonth(): List<CalendarEventSection> {
    val calendar = Calendar.getInstance()
    return groupBy { event -> monthStart(calendar, event.startMs) }
        .toList()
        .sortedByDescending { (monthStartMs, _) -> monthStartMs }
        .map { (monthStartMs, events) ->
            CalendarEventSection(
                key = "month_$monthStartMs",
                header = CalendarSectionHeader.Month(monthStartMs),
                events = events,
            )
        }
}

private fun monthStart(calendar: Calendar, timeMs: Long): Long {
    calendar.timeInMillis = timeMs
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
