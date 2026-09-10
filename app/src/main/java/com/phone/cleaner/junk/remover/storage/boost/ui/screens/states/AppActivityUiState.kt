package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

sealed interface AppActivityContent {

    data object Loading : AppActivityContent

    data object UsageAccessRequired : AppActivityContent

    data object NotificationAccessRequired : AppActivityContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : AppActivityContent

    data class Ready(
        val report: DayUsageReport,
        val week: List<DayUsageTotals>,
    ) : AppActivityContent
}

data class AppActivityUiState(
    val day: UsageDay,
    val metric: AppUsageMetric,
    val canMoveForward: Boolean = false,
    val content: AppActivityContent = AppActivityContent.Loading,
) {
    val ready: AppActivityContent.Ready? get() = content as? AppActivityContent.Ready
}
