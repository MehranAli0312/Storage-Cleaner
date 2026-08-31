package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.CalendarEventGroup

interface CalendarRepository {

    /** Events on the device, grouped into the month cards the screen renders. */
    suspend fun scanEvents(): List<CalendarEventGroup>

    /** Deletes events from the calendar then returns a fresh scan. */
    suspend fun deleteEvents(eventIds: List<Long>): List<CalendarEventGroup>
}
