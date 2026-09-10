package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityUiState
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.DAYS_PER_WEEK
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

class AppActivityViewModel(
    private val getAppUsageUseCase: GetAppUsageUseCase,
    private val metric: AppUsageMetric,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(_uiState.value.day)
    }

    fun selectDayInWeek(index: Int) {
        val state = _uiState.value
        val day = UsageWeekFactory.weekContaining(state.day).days.getOrNull(index) ?: return
        if (day.startMs == state.day.startMs) return
        if (day.startMs > System.currentTimeMillis()) return

        load(day)
    }

    fun previousWeek() {
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = -DAYS_PER_WEEK))
    }

    fun nextWeek() {
        if (!_uiState.value.canMoveForward) return

        val next = UsageDayFactory.shifted(_uiState.value.day, dayOffset = DAYS_PER_WEEK)
        val now = System.currentTimeMillis()
        load(if (next.startMs > now) UsageDayFactory.dayContaining(now) else next)
    }

    fun refresh() {
        load(_uiState.value.day)
    }

    private fun load(day: UsageDay) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            val now = System.currentTimeMillis()

            _uiState.value = AppActivityUiState(
                day = day,
                metric = metric,
                canMoveForward = UsageWeekFactory.weekContaining(day).endMs <= now,
                content = AppActivityContent.Loading,
            )

            if (metric == AppUsageMetric.NOTIFICATIONS &&
                !getAppUsageUseCase.isNotificationAccessGranted()
            ) {
                setContent(AppActivityContent.NotificationAccessRequired)
                return@launch
            }

            if (!getAppUsageUseCase.isUsageAccessGranted()) {
                setContent(AppActivityContent.UsageAccessRequired)
                return@launch
            }

            val content = runCatching {
                AppActivityContent.Ready(
                    report = getAppUsageUseCase.dayReport(day),
                    week = getAppUsageUseCase.weekTotals(day),
                )
            }.fold(
                onSuccess = { ready -> ready },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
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
        return AppActivityUiState(day = today, metric = metric, canMoveForward = false)
    }
}
