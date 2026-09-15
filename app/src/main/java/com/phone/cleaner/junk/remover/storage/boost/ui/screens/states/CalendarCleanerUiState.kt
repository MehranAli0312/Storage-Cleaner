package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunk
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

data class CalendarCleanerUiState(
    val isLoading: Boolean = true,
    val junk: CalendarJunk = CalendarJunk(),
    val collapsedCategories: Set<CalendarJunkCategory> = emptySet(),
    val selectedIds: Set<Long> = emptySet(),
) {
    val totalCount: Int get() = junk.totalCount

    val selectedCount: Int get() = selectedIds.size

    fun isExpanded(category: CalendarJunkCategory): Boolean =
        category !in collapsedCategories && junk.count(category) > 0

    fun isCategoryFullySelected(category: CalendarJunkCategory): Boolean {
        val events = junk.events(category)
        return events.isNotEmpty() && events.all { it.id in selectedIds }
    }
}
