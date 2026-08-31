package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * One event as the cleaner lists it.
 *
 * A repeating event is a single entry here, not one per occurrence: [startMs] is when the
 * series begins and [recurrence] says how it repeats, so deleting the row takes the whole
 * series with it.
 */
data class CalendarEvent(
    val id: Long,
    val title: String,
    val startMs: Long,
    val isAllDay: Boolean,
    /** Calendar this event lives in — the account address the design shows on the third line. */
    val accountName: String,
    val recurrence: EventRecurrence? = null,
)

/** Events that start in the same month, which is the card the design draws them in. */
data class CalendarEventGroup(
    /** Start of the month in device local time, used both as identity and as the header date. */
    val monthStartMs: Long,
    val events: List<CalendarEvent>,
) {
    val eventIds: Set<Long> get() = events.mapTo(mutableSetOf()) { it.id }
}
