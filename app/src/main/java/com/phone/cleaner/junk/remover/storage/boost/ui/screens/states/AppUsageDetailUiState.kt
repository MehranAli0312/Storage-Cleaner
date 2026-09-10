package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

sealed interface AppUsageDetailContent {

    data object Loading : AppUsageDetailContent

    data object UsageAccessRequired : AppUsageDetailContent

    data object NotificationAccessRequired : AppUsageDetailContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : AppUsageDetailContent

    data class Ready(val series: AppUsageSeries) : AppUsageDetailContent
}

data class AppUsageDetailUiState(
    val packageName: String,
    val day: UsageDay,
    val metric: AppUsageMetric = AppUsageMetric.SCREEN_TIME,
    val breakdown: AppUsageBreakdown = AppUsageBreakdown.DAILY,
    val appName: String = "",
    val canMoveForward: Boolean = false,
    val content: AppUsageDetailContent = AppUsageDetailContent.Loading,
)
