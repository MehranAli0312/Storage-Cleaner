package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEventGroup

/** Single state for the calendar cleaner: one scan, grouped into month cards, plus the ticks. */
data class CalendarCleanerUiState(
    val isLoading: Boolean = true,
    val groups: List<CalendarEventGroup> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
) {
    val totalCount: Int get() = groups.sumOf { it.events.size }

    val isEmpty: Boolean get() = !isLoading && groups.isEmpty()

    val selectedCount: Int get() = selectedIds.size

    fun isGroupSelected(group: CalendarEventGroup): Boolean =
        group.events.isNotEmpty() && selectedIds.containsAll(group.eventIds)
}
