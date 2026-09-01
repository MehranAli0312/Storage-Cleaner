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

/**
 * One app, measured by the metric the list was ranked on.
 *
 * The metric arrives from the screen the user tapped through and is not changed here: this
 * screen answers "what does that figure look like for this app", so switching it would
 * quietly answer a different question than the one that was asked.
 */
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

    /**
     * Picks a day out of the week the daily chart draws.
     *
     * Only the daily breakdown has days to pick: the hourly one is already inside a single
     * day, and its slots are hours the screen has no separate view of.
     */
    fun selectDayInWeek(index: Int) {
        val state = _uiState.value
        if (state.breakdown != AppUsageBreakdown.DAILY) return

        val day = UsageWeekFactory.weekContaining(state.day).days.getOrNull(index) ?: return
        if (day.startMs == state.day.startMs) return
        if (day.startMs > System.currentTimeMillis()) return

        load(day = day, breakdown = state.breakdown)
    }

    /**
     * Steps by whatever the chart is showing: a week when it draws days, a day when it draws
     * that day's hours. The stepper never moves the same span the chart already covers.
     */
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
        // A week forward can overshoot today; land on today rather than on an empty future.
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
                    // Matched to what the stepper moves, so a forward arrow is only live
                    // when there is another span of that size to move onto.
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
                    // Keeping the last known label stops the title bar falling back to the
                    // package name whenever a day with no measurement is opened.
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

/** How far one step of the date selector moves, given what the chart already covers. */
private fun AppUsageBreakdown.spanDays(): Int = when (this) {
    AppUsageBreakdown.DAILY -> DAYS_PER_WEEK
    AppUsageBreakdown.HOURLY -> 1
}
