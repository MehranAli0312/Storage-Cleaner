package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent

interface CalendarRepository {

    suspend fun scanEvents(): List<CalendarEvent>

    suspend fun deleteEvents(
        eventIds: List<Long>,
        onProgress: (processed: Int) -> Unit,
    ): List<CalendarEvent>
}
