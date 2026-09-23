package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface CalendarRowStatus {
    data class Found(val count: Int, val hint: String) : CalendarRowStatus

    data object Scanning : CalendarRowStatus

    data object Clean : CalendarRowStatus

    data class Locked(val hint: String) : CalendarRowStatus
}
