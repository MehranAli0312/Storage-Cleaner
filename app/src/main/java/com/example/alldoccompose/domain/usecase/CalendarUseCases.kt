package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.CalendarEventGroup
import com.example.alldoccompose.domain.repo.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetCalendarEventsUseCase(
    private val repository: CalendarRepository,
) {
    operator fun invoke(): Flow<List<CalendarEventGroup>> = flow {
        emit(repository.scanEvents())
    }.flowOn(Dispatchers.IO)
}

class DeleteCalendarEventsUseCase(
    private val calendarRepository: CalendarRepository,
) {
    suspend operator fun invoke(eventIds: List<Long>): List<CalendarEventGroup> =
        calendarRepository.deleteEvents(eventIds)
}
