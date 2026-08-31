package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.calendar.CalendarEventDeleter
import com.example.alldoccompose.data.local.calendar.CalendarEventGrouper
import com.example.alldoccompose.data.local.calendar.CalendarEventScanner
import com.example.alldoccompose.domain.models.CalendarEventGroup
import com.example.alldoccompose.domain.repo.CalendarRepository

class CalendarRepositoryImpl(
    private val calendarEventScanner: CalendarEventScanner,
    private val calendarEventDeleter: CalendarEventDeleter,
) : CalendarRepository {

    override suspend fun scanEvents(): List<CalendarEventGroup> =
        CalendarEventGrouper.group(calendarEventScanner.scanEvents())

    override suspend fun deleteEvents(eventIds: List<Long>): List<CalendarEventGroup> {
        calendarEventDeleter.deleteEvents(eventIds)
        return scanEvents()
    }
}
