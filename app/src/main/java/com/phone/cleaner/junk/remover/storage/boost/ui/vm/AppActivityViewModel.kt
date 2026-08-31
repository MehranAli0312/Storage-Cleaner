package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityUiState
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

/**
 * The day-by-day breakdown behind the overview: one day at a time, ranked by whichever
 * metric the filter is on.
 */
class AppActivityViewModel(
    private val getAppUsageUseCase: GetAppUsageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState = _uiState.asStateFlow()

    /** Only the day and metric currently being loaded may publish a result. */
    private var loadJob: Job? = null

    init {
        load(_uiState.value.day, _uiState.value.metric)
    }

    fun selectMetric(metric: AppUsageMetric) {
        if (metric == _uiState.value.metric) return
        load(_uiState.value.day, metric)
    }

    fun previousDay() {
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = -1), _uiState.value.metric)
    }

    fun nextDay() {
        if (!_uiState.value.canMoveForward) return
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = 1), _uiState.value.metric)
    }

    fun refresh() {
        load(_uiState.value.day, _uiState.value.metric)
    }

    private fun load(day: UsageDay, metric: AppUsageMetric) {
        // A day or metric change abandons the read in flight: a week of usage events is
        // slow enough that a stale one could otherwise land after the new selection.
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.value = AppActivityUiState(
                day = day,
                metric = metric,
                canMoveForward = UsageDayFactory.canMoveForward(day, System.currentTimeMillis()),
                content = AppActivityContent.Loading,
            )

            if (!getAppUsageUseCase.isUsageAccessGranted()) {
                setContent(AppActivityContent.UsageAccessRequired)
                return@launch
            }

            if (metric == AppUsageMetric.NOTIFICATIONS &&
                !getAppUsageUseCase.isNotificationAccessGranted()
            ) {
                setContent(AppActivityContent.NotificationAccessRequired)
                return@launch
            }

            val content = runCatching {
                AppActivityContent.Ready(
                    report = getAppUsageUseCase.dayReport(day),
                    week = getAppUsageUseCase.weekTotals(day),
                )
            }.fold(
                // A day with no measured app is still a readable day: the chart, the
                // headline and the date stepper all have something to say, so it stays
                // Ready with an empty list rather than replacing the screen.
                onSuccess = { ready -> ready },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    // Access can be revoked between the check above and the query.
                    if (throwable is SecurityException) {
                        AppActivityContent.UsageAccessRequired
                    } else {
                        AppActivityContent.Error(R.string.app_usage_error)
                    }
                },
            )

            coroutineContext.ensureActive()
            setContent(content)
        }
    }

    private fun setContent(content: AppActivityContent) {
        _uiState.update { it.copy(content = content) }
    }

    private fun initialState(): AppActivityUiState {
        val today = UsageDayFactory.dayContaining(System.currentTimeMillis())
        return AppActivityUiState(day = today, canMoveForward = false)
    }
}
