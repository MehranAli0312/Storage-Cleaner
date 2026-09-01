package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay

/**
 * Battery time estimate reported by the platform, or [Unavailable] when the device
 * exposes nothing usable. Charging and discharging are mutually exclusive by
 * construction, so the UI can never be handed both at once.
 */
sealed interface BatteryEstimate {

    data object Unavailable : BatteryEstimate

    /** Time until the battery is full, while charging. */
    data class UntilFull(val remainingMs: Long) : BatteryEstimate

    /** Time until the battery is empty, from the system's own discharge prediction. */
    data class UntilEmpty(val remainingMs: Long) : BatteryEstimate
}

/**
 * The live battery reading the Battery Drain header and habits card render.
 *
 * [temperatureCelsius] is null on devices whose battery intent carries no usable reading,
 * so the habits card can say nothing rather than print a made-up degree.
 */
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
    /**
     * How much of [day] has actually happened. The drain ribbon divides screen-on against
     * this rather than against a flat 24 h, so today is not drawn as mostly standby purely
     * because the evening has not happened yet.
     */
    val daySpanMs: Long = 0L,
    val content: BatteryUsageContent = BatteryUsageContent.Loading,
    val battery: BatteryUsageStatus = BatteryUsageStatus(),
) {
    val usage: DailyUsage?
        get() = (content as? BatteryUsageContent.Ready)?.usage
}
