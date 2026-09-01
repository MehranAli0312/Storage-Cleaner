package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunk
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

/**
 * One scan shared by the hub and whichever category list is open on top of it.
 *
 * [selectedIds] belongs to [openCategory] alone — it is cleared whenever a different category
 * is opened, so ticks made in Past cannot be deleted from Repeating.
 */
data class CalendarCleanerUiState(
    val isLoading: Boolean = true,
    val junk: CalendarJunk = CalendarJunk(),
    val openCategory: CalendarJunkCategory? = null,
    val selectedIds: Set<Long> = emptySet(),
) {
    val totalCount: Int get() = junk.totalCount

    val isEmpty: Boolean get() = !isLoading && junk.isEmpty

    val selectedCount: Int get() = selectedIds.size

    /** The events of whichever category is currently open, empty on the hub itself. */
    val openCategoryEvents: List<CalendarEvent>
        get() = openCategory?.let { junk.events(it) }.orEmpty()

    val isOpenCategoryFullySelected: Boolean
        get() = openCategoryEvents.isNotEmpty() &&
            openCategoryEvents.all { it.id in selectedIds }
}
