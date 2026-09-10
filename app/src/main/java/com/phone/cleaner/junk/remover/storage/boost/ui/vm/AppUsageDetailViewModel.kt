package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageDetailContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageDetailUiState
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

class AppUsageDetailViewModel(
    private val getAppUsageUseCase: GetAppUsageUseCase,
    packageName: String,
    metric: AppUsageMetric,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(packageName, metric))
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(_uiState.value.day, _uiState.value.breakdown)
    }

    fun selectBreakdown(breakdown: AppUsageBreakdown) {
        if (breakdown == _uiState.value.breakdown) return
        load(_uiState.value.day, breakdown)
    }

    fun selectDayInWeek(index: Int) {
        val state = _uiState.value
        if (state.breakdown != AppUsageBreakdown.DAILY) return

        val day = UsageWeekFactory.weekContaining(state.day).days.getOrNull(index) ?: return
        if (day.startMs == state.day.startMs) return
        if (day.startMs > System.currentTimeMillis()) return

        load(day = day, breakdown = state.breakdown)
    }

    fun previousSpan() {
        val state = _uiState.value
        load(
            day = UsageDayFactory.shifted(state.day, dayOffset = -state.breakdown.spanDays()),
            breakdown = state.breakdown,
        )
    }

    fun nextSpan() {
        val state = _uiState.value
        if (!state.canMoveForward) return

        val next = UsageDayFactory.shifted(state.day, dayOffset = state.breakdown.spanDays())
        val now = System.currentTimeMillis()
        load(
            day = if (next.startMs > now) UsageDayFactory.dayContaining(now) else next,
            breakdown = state.breakdown,
        )
    }

    fun refresh() {
        load(_uiState.value.day, _uiState.value.breakdown)
    }

    private fun load(day: UsageDay, breakdown: AppUsageBreakdown) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    day = day,
                    breakdown = breakdown,
                    canMoveForward = when (breakdown) {
                        AppUsageBreakdown.DAILY ->
                            UsageWeekFactory.weekContaining(day).endMs <=
                                System.currentTimeMillis()

                        AppUsageBreakdown.HOURLY -> UsageDayFactory.canMoveForward(
                            day = day,
                            nowMs = System.currentTimeMillis(),
                        )
                    },
                    content = AppUsageDetailContent.Loading,
                )
            }

            if (!getAppUsageUseCase.isUsageAccessGranted()) {
                setContent(AppUsageDetailContent.UsageAccessRequired)
                return@launch
            }

            val state = _uiState.value
            if (state.metric == AppUsageMetric.NOTIFICATIONS &&
                !getAppUsageUseCase.isNotificationAccessGranted()
            ) {
                setContent(AppUsageDetailContent.NotificationAccessRequired)
                return@launch
            }

            val content = runCatching {
                getAppUsageUseCase.appSeries(
                    packageName = state.packageName,
                    day = day,
                    breakdown = breakdown,
                )
            }.fold(
                onSuccess = AppUsageDetailContent::Ready,
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    if (throwable is SecurityException) {
                        AppUsageDetailContent.UsageAccessRequired
                    } else {
                        AppUsageDetailContent.Error(R.string.app_usage_error)
                    }
                },
            )

            coroutineContext.ensureActive()
            _uiState.update { current ->
                current.copy(
                    appName = (content as? AppUsageDetailContent.Ready)
                        ?.series?.app?.appName
                        ?.takeIf { it.isNotBlank() }
                        ?: current.appName,
                    content = content,
                )
            }
        }
    }

    private fun setContent(content: AppUsageDetailContent) {
        _uiState.update { it.copy(content = content) }
    }

    private fun initialState(
        packageName: String,
        metric: AppUsageMetric,
    ): AppUsageDetailUiState = AppUsageDetailUiState(
        packageName = packageName,
        day = UsageDayFactory.dayContaining(System.currentTimeMillis()),
        metric = metric,
        appName = packageName,
    )
}

private fun AppUsageBreakdown.spanDays(): Int = when (this) {
    AppUsageBreakdown.DAILY -> DAYS_PER_WEEK
    AppUsageBreakdown.HOURLY -> 1
}
