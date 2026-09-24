package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventDeleter
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CalendarRepository

class CalendarRepositoryImpl(
    private val calendarEventScanner: CalendarEventScanner,
    private val calendarEventDeleter: CalendarEventDeleter,
) : CalendarRepository {

    override suspend fun scanEvents(): List<CalendarEvent> = calendarEventScanner.scanEvents()

    override suspend fun deleteEvents(
        eventIds: List<Long>,
        onProgress: (processed: Int) -> Unit,
    ): List<CalendarEvent> {
        calendarEventDeleter.deleteEvents(eventIds, onProgress)
        return scanEvents()
    }
}
