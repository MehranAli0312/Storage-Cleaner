package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport

/** What the App Usage overview has to show for today. */
sealed interface AppUsageOverviewContent {

    data object Loading : AppUsageOverviewContent

    /** The platform will not answer usage queries until Usage Access is granted. */
    data object PermissionRequired : AppUsageOverviewContent

    /** Access is granted and nothing has been used yet today. */
    data object Empty : AppUsageOverviewContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : AppUsageOverviewContent

    data class Ready(val report: DayUsageReport) : AppUsageOverviewContent
}

/**
 * [isNotificationAccessGranted] is carried separately from [content] because it changes
 * what one card on an otherwise complete screen can say, not whether the screen has
 * anything to show: without it there is no notification tally to report, and a count of
 * zero would claim a measurement that was never taken.
 */
data class AppUsageOverviewUiState(
    val isNotificationAccessGranted: Boolean = false,
    val content: AppUsageOverviewContent = AppUsageOverviewContent.Loading,
)
