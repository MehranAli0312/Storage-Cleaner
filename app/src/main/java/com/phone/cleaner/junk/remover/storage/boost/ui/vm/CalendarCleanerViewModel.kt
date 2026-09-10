package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.toCalendarJunk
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
    private val nowProvider: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarCleanerUiState())
    val uiState: StateFlow<CalendarCleanerUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null
    private var hasScanned = false

    fun loadEvents() {
        scanJob?.cancel()
        _uiState.update { it.copy(isLoading = true) }
        scanJob = viewModelScope.launch {
            getCalendarEventsUseCase()
                .catch { _uiState.update { state -> state.copy(isLoading = false) } }
                .collect { events -> applyScan(events) }
        }
    }

    fun loadEventsIfNeeded() {
        if (hasScanned || scanJob?.isActive == true) return
        loadEvents()
    }

    fun openCategory(category: CalendarJunkCategory) {
        _uiState.update { state ->
            if (state.openCategory == category) {
                state
            } else {
                state.copy(openCategory = category, selectedIds = emptySet())
            }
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

    fun toggleSelectAllInOpenCategory() {
        _uiState.update { state ->
            val ids = state.openCategoryEvents.mapTo(mutableSetOf()) { it.id }
            if (ids.isEmpty()) {
                state
            } else {
                state.copy(
                    selectedIds = if (state.isOpenCategoryFullySelected) {
                        state.selectedIds - ids
                    } else {
                        state.selectedIds + ids
                    },
                )
            }
        }
    }

    suspend fun deleteSelected(): Int {
        val ids = _uiState.value.selectedIds.toList()
        if (ids.isEmpty()) return 0
        val events = deleteCalendarEventsUseCase(ids)
        applyScan(events, clearSelection = true)
        val remainingIds = events.mapTo(mutableSetOf()) { it.id }
        return ids.count { it !in remainingIds }
    }

    private fun applyScan(
        events: List<CalendarEvent>,
        clearSelection: Boolean = false,
    ) {
        val junk = events.toCalendarJunk(nowProvider())
        hasScanned = true

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                junk = junk,
                selectedIds = if (clearSelection) {
                    emptySet()
                } else {
                    state.selectedIds.intersect(junk.allEventIds)
                },
            )
        }
    }
}
