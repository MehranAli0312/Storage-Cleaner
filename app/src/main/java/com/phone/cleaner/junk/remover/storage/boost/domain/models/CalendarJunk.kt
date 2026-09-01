package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * The kinds of calendar clutter the cleaner offers, in the order the hub lists them.
 *
 * Every event lands in exactly one of these, so a count never covers the same row twice and
 * deleting from one category cannot silently shrink another.
 */
enum class CalendarJunkCategory {
    /** Saved with no name at all — nothing on the row says what it was for. */
    UNTITLED,

    /** A series that keeps coming back; deleting the row takes every occurrence with it. */
    REPEATING,

    /** Already happened and still sitting on the calendar. */
    PAST,
}

/**
 * One scan, split into the categories the hub draws. Categories nothing fell into are absent
 * from [byCategory] rather than present and empty, so the hub can simply skip what it does
 * not hold.
 */
data class CalendarJunk(
    val byCategory: Map<CalendarJunkCategory, List<CalendarEvent>> = emptyMap(),
) {
    val isEmpty: Boolean get() = byCategory.isEmpty()

    val totalCount: Int get() = byCategory.values.sumOf { it.size }

    val allEventIds: Set<Long>
        get() = byCategory.values.flatMapTo(mutableSetOf()) { events -> events.map { it.id } }

    fun events(category: CalendarJunkCategory): List<CalendarEvent> =
        byCategory[category].orEmpty()

    fun count(category: CalendarJunkCategory): Int = byCategory[category]?.size ?: 0
}

/**
 * Sorts a flat scan into the three buckets, newest first within each.
 *
 * The tests are ordered, and the first one that matches wins: an untitled weekly event is
 * clutter because it has no name, and saying so once is more useful than listing it under
 * every rule it happens to satisfy.
 *
 * A titled, one-off event still in the future is left out entirely. It is a meeting the user
 * means to keep, and a cleaner that offers to delete it is guessing.
 */
fun List<CalendarEvent>.toCalendarJunk(nowMs: Long): CalendarJunk {
    val byCategory = groupBy { event ->
        when {
            event.title.isBlank() -> CalendarJunkCategory.UNTITLED
            event.recurrence != null -> CalendarJunkCategory.REPEATING
            event.startMs < nowMs -> CalendarJunkCategory.PAST
            else -> null
        }
    }

    return CalendarJunk(
        byCategory = CalendarJunkCategory.entries
            .mapNotNull { category ->
                val events = byCategory[category]?.sortedByDescending { it.startMs }
                if (events.isNullOrEmpty()) null else category to events
            }
            .toMap(),
    )
}
