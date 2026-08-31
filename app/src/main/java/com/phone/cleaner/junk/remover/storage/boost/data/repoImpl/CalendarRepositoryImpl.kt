package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventDeleter
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventGrouper
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEventGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CalendarRepository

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
