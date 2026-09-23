package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

@Immutable
internal sealed interface CalendarPage {
    data object Access : CalendarPage

    data object Hub : CalendarPage

    data class Detail(val category: CalendarJunkCategory) : CalendarPage
}
