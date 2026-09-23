package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunk
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

data class CalendarCleanerUiState(
    val isLoading: Boolean = true,
    val junk: CalendarJunk = CalendarJunk(),
    val selectedIds: Set<Long> = emptySet(),
    val openCategory: CalendarJunkCategory? = null,
    val accountFilter: String? = null,
) {
    val totalCount: Int get() = junk.totalCount

    val selectedCount: Int get() = selectedIds.size

    val accountCount: Int
        get() = junk.byCategory.values
            .flatten()
            .mapNotNullTo(mutableSetOf()) { event -> event.accountName.takeIf { it.isNotBlank() } }
            .size

    fun accountsIn(category: CalendarJunkCategory): List<Pair<String, Int>> =
        junk.events(category)
            .groupingBy { it.accountName }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }

    fun visibleEvents(category: CalendarJunkCategory): List<CalendarEvent> =
        junk.events(category).filter { accountFilter == null || it.accountName == accountFilter }

    fun selectedCount(category: CalendarJunkCategory): Int =
        junk.events(category).count { it.id in selectedIds }

    fun areAllSelected(events: List<CalendarEvent>): Boolean =
        events.isNotEmpty() && events.all { it.id in selectedIds }
}
