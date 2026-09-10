package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

sealed interface BatteryEstimate {

    data object Unavailable : BatteryEstimate

    data class UntilFull(val remainingMs: Long) : BatteryEstimate

    data class UntilEmpty(val remainingMs: Long) : BatteryEstimate
}

data class BatteryUsageStatus(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val estimate: BatteryEstimate = BatteryEstimate.Unavailable,
    val temperatureCelsius: Float? = null,
)

sealed interface BatteryUsageContent {

    data object Loading : BatteryUsageContent

    data object PermissionRequired : BatteryUsageContent

    data object Empty : BatteryUsageContent

    data class Error(@param:StringRes @get:StringRes val messageRes: Int) : BatteryUsageContent

    data class Ready(val usage: DailyUsage) : BatteryUsageContent
}

data class BatteryUsageUiState(
    val day: UsageDay,
    val canMoveForward: Boolean = false,
    val daySpanMs: Long = 0L,
    val content: BatteryUsageContent = BatteryUsageContent.Loading,
    val battery: BatteryUsageStatus = BatteryUsageStatus(),
) {
    val usage: DailyUsage?
        get() = (content as? BatteryUsageContent.Ready)?.usage
}
