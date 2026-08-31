package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

/** What one app's usage screen has to show for the selected day, metric and breakdown. */
sealed interface AppUsageDetailContent {

    data object Loading : AppUsageDetailContent

    data object UsageAccessRequired : AppUsageDetailContent

    /** Only the notification metric is blocked; the chart has nothing to draw from. */
    data object NotificationAccessRequired : AppUsageDetailContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : AppUsageDetailContent

    data class Ready(val series: AppUsageSeries) : AppUsageDetailContent
}

/**
 * [appName] is held outside [content] so the title bar can name the app while a day is
 * still loading, rather than flicking between the package name and the label on every
 * change of day.
 */
data class AppUsageDetailUiState(
    val packageName: String,
    val day: UsageDay,
    val metric: AppUsageMetric = AppUsageMetric.SCREEN_TIME,
    val breakdown: AppUsageBreakdown = AppUsageBreakdown.DAILY,
    val appName: String = "",
    val canMoveForward: Boolean = false,
    val content: AppUsageDetailContent = AppUsageDetailContent.Loading,
)
