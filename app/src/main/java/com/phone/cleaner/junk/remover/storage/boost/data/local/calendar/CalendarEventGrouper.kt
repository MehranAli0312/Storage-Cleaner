package com.phone.cleaner.junk.remover.storage.boost.data.local.calendar

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEventGroup
import java.util.Calendar
import java.util.TimeZone

/** Sorts events into the month cards the screen draws, newest month first. */
internal object CalendarEventGrouper {

    fun group(
        events: List<CalendarEvent>,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): List<CalendarEventGroup> {
        if (events.isEmpty()) return emptyList()

        val calendar = Calendar.getInstance(timeZone)

        return events
            .groupBy { event -> startOfMonth(calendar, event.startMs) }
            .map { (monthStartMs, monthEvents) ->
                CalendarEventGroup(
                    monthStartMs = monthStartMs,
                    events = monthEvents.sortedByDescending { it.startMs },
                )
            }
            .sortedByDescending { it.monthStartMs }
    }

    private fun startOfMonth(calendar: Calendar, timeMs: Long): Long = calendar.run {
        timeInMillis = timeMs
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        timeInMillis
    }
}
