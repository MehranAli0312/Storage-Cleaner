package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDailyUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageUiState
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

class BatteryUsageViewModel(
    private val getDailyUsageUseCase: GetDailyUsageUseCase,
    private val nowProvider: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState = _uiState.asStateFlow()

    /** Only the day currently being loaded may publish results. */
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            getDailyUsageUseCase.observeBatteryStatus().collect { status ->
                _uiState.update { state -> state.copy(battery = status) }
            }
        }
    }

    fun refresh() {
        load(_uiState.value.day)
    }

    fun selectPreviousDay() {
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = -1))
    }

    fun selectNextDay() {
        if (!_uiState.value.canMoveForward) return
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = 1))
    }

    private fun load(day: UsageDay) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val now = nowProvider()
            _uiState.update { state ->
                state.copy(
                    day = day,
                    canMoveForward = UsageDayFactory.canMoveForward(day, now),
                    daySpanMs = day.queryEndMs(now) - day.startMs,
                    content = BatteryUsageContent.Loading,
                )
            }

            if (!getDailyUsageUseCase.isUsageAccessGranted()) {
                setContent(BatteryUsageContent.PermissionRequired)
                return@launch
            }

            val content = runCatching { getDailyUsageUseCase(day) }
                .fold(
                    onSuccess = { usage ->
                        if (usage.isEmpty) {
                            BatteryUsageContent.Empty
                        } else {
                            BatteryUsageContent.Ready(usage)
                        }
                    },
                    onFailure = { throwable ->
                        if (throwable is CancellationException) throw throwable
                        BatteryUsageContent.Error(R.string.battery_usage_error)
                    },
                )

            coroutineContext.ensureActive()
            setContent(content)
        }
    }

    private fun setContent(content: BatteryUsageContent) {
        _uiState.update { state -> state.copy(content = content) }
    }

    private fun initialState(): BatteryUsageUiState {
        val now = nowProvider()
        val today = UsageDayFactory.dayContaining(now)
        return BatteryUsageUiState(
            day = today,
            canMoveForward = false,
            daySpanMs = today.queryEndMs(now) - today.startMs,
        )
    }
}
