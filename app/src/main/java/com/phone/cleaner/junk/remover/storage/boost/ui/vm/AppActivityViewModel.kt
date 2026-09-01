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

/**
 * One day of app activity at a time, ranked by [metric].
 *
 * The metric is fixed for the life of the view model: it comes from which tool opened the
 * screen, so there is nothing to switch and nothing measured for a tool that is not open.
 */
class AppActivityViewModel(
    private val getAppUsageUseCase: GetAppUsageUseCase,
    private val metric: AppUsageMetric,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState = _uiState.asStateFlow()

    /** Only the day currently being loaded may publish a result. */
    private var loadJob: Job? = null

    init {
        load(_uiState.value.day)
    }

    /**
     * Picks a day out of the week already on screen.
     *
     * The chart is the day picker, so this is where a tap on it lands. A day that has not
     * happened is ignored rather than loaded: it holds nothing, and stepping onto it would
     * empty the screen for no reason the user could see.
     */
    fun selectDayInWeek(index: Int) {
        val state = _uiState.value
        val day = UsageWeekFactory.weekContaining(state.day).days.getOrNull(index) ?: return
        if (day.startMs == state.day.startMs) return
        if (day.startMs > System.currentTimeMillis()) return

        load(day)
    }

    /**
     * Moves a whole week at a time, which is the span the chart draws.
     *
     * Stepping by a day would have moved the selection inside a chart that mostly stayed
     * put; the two controls now change one thing each — the chart picks the day, this picks
     * the week it comes from.
     */
    fun previousWeek() {
        load(UsageDayFactory.shifted(_uiState.value.day, dayOffset = -DAYS_PER_WEEK))
    }

    fun nextWeek() {
        if (!_uiState.value.canMoveForward) return

        val next = UsageDayFactory.shifted(_uiState.value.day, dayOffset = DAYS_PER_WEEK)
        // A week forward can overshoot today; land on today rather than on an empty future.
        val now = System.currentTimeMillis()
        load(if (next.startMs > now) UsageDayFactory.dayContaining(now) else next)
    }

    fun refresh() {
        load(_uiState.value.day)
    }

    private fun load(day: UsageDay) {
        // A day change abandons the read in flight: a week of usage events is slow enough
        // that a stale one could otherwise land after the new selection.
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            val now = System.currentTimeMillis()

            _uiState.value = AppActivityUiState(
                day = day,
                metric = metric,
                // Week-level, because the stepper this drives moves a week: there is a later
                // week only once the one on screen has ended.
                canMoveForward = UsageWeekFactory.weekContaining(day).endMs <= now,
                content = AppActivityContent.Loading,
            )

            // Notification stats leads with its own permission: it is the one the user came
            // here to grant, and naming Usage Access first would ask for the wrong thing.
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
        return AppActivityUiState(day = today, metric = metric, canMoveForward = false)
    }
}
