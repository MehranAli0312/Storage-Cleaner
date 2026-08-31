package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** Charging state as reported by `BatteryManager.EXTRA_STATUS`. */
enum class BatteryChargeStatus {
    CHARGING,
    DISCHARGING,
    FULL,
    NOT_CHARGING,
    UNKNOWN,
}

/** Battery condition as reported by `BatteryManager.EXTRA_HEALTH`. */
enum class BatteryHealth {
    GOOD,
    OVERHEAT,
    DEAD,
    OVER_VOLTAGE,
    COLD,
    FAILURE,
    UNKNOWN,
}

/**
 * A battery reading, straight from the platform's own broadcast.
 *
 * [currentNowMicroAmps] is only reported by devices whose fuel gauge exposes it, so it is
 * null elsewhere rather than zero — zero is a real answer meaning no current is flowing.
 */
data class BatterySpecs(
    val levelPercent: Int,
    val voltageMv: Int?,
    val status: BatteryChargeStatus,
    val health: BatteryHealth,
    val temperatureCelsius: Float?,
    val technology: String?,
    val currentNowMicroAmps: Int?,
)
