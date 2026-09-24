package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetCalendarEventsUseCase(
    private val repository: CalendarRepository,
) {
    operator fun invoke(): Flow<List<CalendarEvent>> = flow {
        emit(repository.scanEvents())
    }.flowOn(Dispatchers.IO)
}

class DeleteCalendarEventsUseCase(
    private val calendarRepository: CalendarRepository,
) {
    suspend operator fun invoke(
        eventIds: List<Long>,
        onProgress: (processed: Int) -> Unit = {},
    ): List<CalendarEvent> = calendarRepository.deleteEvents(eventIds, onProgress)
}
