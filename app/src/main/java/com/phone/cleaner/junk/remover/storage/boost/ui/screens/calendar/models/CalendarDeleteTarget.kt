package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

internal sealed interface CalendarDeleteTarget {
    data object Selection : CalendarDeleteTarget

    data class WholeCategory(val category: CalendarJunkCategory) : CalendarDeleteTarget
}
