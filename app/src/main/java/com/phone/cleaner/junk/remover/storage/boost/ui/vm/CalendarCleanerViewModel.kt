package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEventGroup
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
                .collect { groups -> applyScan(groups) }
        }
    }

    fun toggleGroupSelectAll(monthStartMs: Long) {
        _uiState.update { state ->
            val group = state.groups.firstOrNull { it.monthStartMs == monthStartMs }
                ?: return@update state
            val ids = group.eventIds
            state.copy(
                selectedIds = if (state.isGroupSelected(group)) {
                    state.selectedIds - ids
                } else {
                    state.selectedIds + ids
                },
            )
        }
    }

    fun toggleEvent(eventId: Long, selected: Boolean) {
        _uiState.update { state ->
            state.copy(
                selectedIds = if (selected) {
                    state.selectedIds + eventId
                } else {
                    state.selectedIds - eventId
                },
            )
        }
    }

    /**
     * Deletes the selected events from the device calendar.
     *
     * Calendar rows occupy no measurable storage, so this reports how many events actually
     * left the calendar instead of bytes freed, and the success screen says so. The count
     * comes from the rescan rather than from what was asked for, because a provider can
     * refuse a row and the screen must not claim more than it removed.
     */
    suspend fun deleteSelected(): Int {
        val ids = _uiState.value.selectedIds.toList()
        if (ids.isEmpty()) return 0
        val groups = deleteCalendarEventsUseCase(ids)
        applyScan(groups, clearSelection = true)
        val remainingIds = groups.allEventIds()
        return ids.count { it !in remainingIds }
    }

    private fun applyScan(
        groups: List<CalendarEventGroup>,
        clearSelection: Boolean = false,
    ) {
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                groups = groups,
                // A rescan can drop rows, so stale ticks must not survive it.
                selectedIds = if (clearSelection) {
                    emptySet()
                } else {
                    state.selectedIds.intersect(groups.allEventIds())
                },
            )
        }
    }
}

private fun List<CalendarEventGroup>.allEventIds(): Set<Long> =
    flatMapTo(mutableSetOf()) { it.eventIds }
