package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

/** What the app activity details screen has to show for the selected day and metric. */
sealed interface AppActivityContent {

    data object Loading : AppActivityContent

    /** Nothing can be measured at all until Usage Access is granted. */
    data object UsageAccessRequired : AppActivityContent

    /**
     * The notification tally is not being kept. Only Notification stats reads it, so this
     * is the first thing that tool asks for and never appears on Screen time.
     */
    data object NotificationAccessRequired : AppActivityContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : AppActivityContent

    data class Ready(
        val report: DayUsageReport,
        val week: List<DayUsageTotals>,
    ) : AppActivityContent
}

data class AppActivityUiState(
    val day: UsageDay,
    /** Fixed by the tool that opened the screen; nothing on it can change the metric. */
    val metric: AppUsageMetric,
    val canMoveForward: Boolean = false,
    val content: AppActivityContent = AppActivityContent.Loading,
) {
    val ready: AppActivityContent.Ready? get() = content as? AppActivityContent.Ready
}
