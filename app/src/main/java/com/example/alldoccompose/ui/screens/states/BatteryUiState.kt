package com.example.alldoccompose.ui.screens.states

import com.example.alldoccompose.domain.models.BatteryOptimizeStep

data class BatteryUiState(
    val level: Int = 0,
    val health: String = "—",
    val powerStatus: String = "—",
    val temperature: Float = 0f,
    val voltageMv: Int = 0,
    val capacity: Int = 0,
    val optimizeSteps: List<BatteryOptimizeStepUi> = BatteryOptimizeStep.ordered.map {
        BatteryOptimizeStepUi(step = it)
    },
    val isOptimizationComplete: Boolean = false,
) {
    val temperatureLabel: String
        get() = String.format("%.1f °C", temperature)

    val voltageLabel: String
        get() = if (voltageMv > 0) "$voltageMv mV" else "—"

    val capacityLabel: String
        get() = if (capacity > 0) "$capacity mAh" else "—"

    val visibleOptimizeSteps: List<BatteryOptimizeStepUi>
        get() = optimizeSteps.filter { it.isVisible }
}
