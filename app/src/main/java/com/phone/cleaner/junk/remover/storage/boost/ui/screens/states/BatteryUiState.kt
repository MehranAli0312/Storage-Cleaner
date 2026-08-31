package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep

data class BatteryUiState(
    val level: Int = 0,
    val health: String = "—",
    val powerStatus: String = "—",
    val chargeStatus: String = "—",
    val technology: String = "—",
    val temperature: Float = 0f,
    val voltageMv: Int = 0,
    val capacity: Int = 0,
    /** Instantaneous current in mA; 0 if unavailable. Negative usually means discharging. */
    val currentMa: Int = 0,
    val selectedSteps: Set<BatteryOptimizeStep> = BatteryOptimizeStep.ordered.toSet(),
    val optimizeSteps: List<BatteryOptimizeStepUi> = BatteryOptimizeStep.ordered.map {
        BatteryOptimizeStepUi(step = it)
    },
    val isOptimizationRunning: Boolean = false,
    val isOptimizationComplete: Boolean = false,
) {
    val temperatureLabel: String
        get() = String.format("%.1f °C", temperature)

    val voltageLabel: String
        get() = if (voltageMv > 0) "$voltageMv mV" else "—"

    val capacityLabel: String
        get() = if (capacity > 0) "$capacity mAh" else "—"

    val currentLabel: String
        get() = if (currentMa != 0) "${kotlin.math.abs(currentMa)} mA" else "—"

    val levelLabel: String
        get() = if (level in 0..100) "$level%" else "—"

    val visibleOptimizeSteps: List<BatteryOptimizeStepUi>
        get() = optimizeSteps.filter { it.isVisible }

    val hasSelectedSteps: Boolean
        get() = selectedSteps.isNotEmpty()

    val tips: List<BatteryTip> = buildList {
        if (level in 1..20) add(BatteryTip.LOW_BATTERY)
        if (temperature >= 40f) add(BatteryTip.HIGH_TEMPERATURE)
        if (temperature in 1f..15f) add(BatteryTip.LOW_TEMPERATURE)
        if (powerStatus.contains("Unplugged", ignoreCase = true)) {
            add(BatteryTip.ENABLE_POWER_SAVING)
        }
        add(BatteryTip.REDUCE_BRIGHTNESS)
        add(BatteryTip.LIMIT_BACKGROUND)
    }.distinct()
}

enum class BatteryTip {
    LOW_BATTERY,
    HIGH_TEMPERATURE,
    LOW_TEMPERATURE,
    ENABLE_POWER_SAVING,
    REDUCE_BRIGHTNESS,
    LIMIT_BACKGROUND,
}
