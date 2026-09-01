package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent

interface CalendarRepository {

    /** Every event on the device the user can act on, newest first. */
    suspend fun scanEvents(): List<CalendarEvent>

    /** Deletes events from the calendar then returns a fresh scan. */
    suspend fun deleteEvents(eventIds: List<Long>): List<CalendarEvent>
}
