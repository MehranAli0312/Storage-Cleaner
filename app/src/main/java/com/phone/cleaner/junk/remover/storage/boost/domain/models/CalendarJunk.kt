package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class CalendarJunkCategory {
    UNTITLED,

    REPEATING,

    PAST,
}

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
