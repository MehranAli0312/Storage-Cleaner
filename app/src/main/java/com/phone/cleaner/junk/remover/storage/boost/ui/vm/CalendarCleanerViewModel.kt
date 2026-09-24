package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.toCalendarJunk
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteCalendarEventsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetCalendarEventsUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalendarCleanerViewModel(
    private val getCalendarEventsUseCase: GetCalendarEventsUseCase,
    private val deleteCalendarEventsUseCase: DeleteCalendarEventsUseCase,
    private val cleanerSession: CleanerSession,
    private val nowProvider: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarCleanerUiState())
    val uiState: StateFlow<CalendarCleanerUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    fun loadEvents() {
        scanJob?.cancel()
        _uiState.update { it.copy(isLoading = true) }
        scanJob = viewModelScope.launch {
            getCalendarEventsUseCase()
                .catch { _uiState.update { state -> state.copy(isLoading = false) } }
                .collect { events -> applyScan(events) }
        }
    }

    fun openCategory(category: CalendarJunkCategory) {
        _uiState.update { it.copy(openCategory = category, accountFilter = null) }
    }

    fun closeCategory() {
        _uiState.update { it.copy(openCategory = null, accountFilter = null) }
    }

    fun selectAccount(accountName: String?) {
        _uiState.update { it.copy(accountFilter = accountName) }
    }

    fun toggleEvent(eventId: Long) {
        _uiState.update { state ->
            state.copy(
                selectedIds = if (eventId in state.selectedIds) {
                    state.selectedIds - eventId
                } else {
                    state.selectedIds + eventId
                },
            )
        }
    }

    fun toggleEvents(eventIds: Collection<Long>) {
        if (eventIds.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                selectedIds = if (state.selectedIds.containsAll(eventIds)) {
                    state.selectedIds - eventIds.toSet()
                } else {
                    state.selectedIds + eventIds
                },
            )
        }
    }

    fun deleteSelected(): Boolean = deleteEvents(_uiState.value.selectedIds.toList())

    fun deleteCategory(category: CalendarJunkCategory): Boolean =
        deleteEvents(_uiState.value.junk.events(category).map { it.id })

    private fun deleteEvents(ids: List<Long>): Boolean {
        val eventIds = ids.distinct()
        return cleanerSession.start(CleanerOperationKind.CALENDAR_EVENTS, eventIds.size) { onProgress ->
            val events = deleteCalendarEventsUseCase(eventIds, onProgress)
            applyScan(events, clearSelection = true)
            val remainingIds = events.mapTo(mutableSetOf()) { it.id }
            val deletedCount = eventIds.count { it !in remainingIds }
            CleanResult(deletedCount = deletedCount, failedCount = eventIds.size - deletedCount)
        }
    }

    private fun applyScan(
        events: List<CalendarEvent>,
        clearSelection: Boolean = false,
    ) {
        val junk = events.toCalendarJunk(nowProvider())

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                junk = junk,
                selectedIds = if (clearSelection) {
                    emptySet()
                } else {
                    state.selectedIds.intersect(junk.allEventIds)
                },
                openCategory = state.openCategory?.takeIf { junk.count(it) > 0 },
            )
        }
    }
}
