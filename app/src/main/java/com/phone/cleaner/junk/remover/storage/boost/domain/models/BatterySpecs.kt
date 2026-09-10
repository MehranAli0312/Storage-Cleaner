package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class BatteryChargeStatus {
    CHARGING,
    DISCHARGING,
    FULL,
    NOT_CHARGING,
    UNKNOWN,
}

enum class BatteryHealth {
    GOOD,
    OVERHEAT,
    DEAD,
    OVER_VOLTAGE,
    COLD,
    FAILURE,
    UNKNOWN,
}

data class BatterySpecs(
    val levelPercent: Int,
    val voltageMv: Int?,
    val status: BatteryChargeStatus,
    val health: BatteryHealth,
    val temperatureCelsius: Float?,
    val technology: String?,
    val currentNowMicroAmps: Int?,
)
