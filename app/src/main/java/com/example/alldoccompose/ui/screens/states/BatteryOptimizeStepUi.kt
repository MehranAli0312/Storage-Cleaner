package com.example.alldoccompose.ui.screens.states

import com.example.alldoccompose.domain.models.BatteryOptimizeStep

enum class BatteryOptimizeStepStatus {
    /** Not yet shown in the UI. */
    HIDDEN,

    /** Visible, work in progress — checkbox unchecked. */
    RUNNING,

    /** Visible, done — checkbox checked. */
    COMPLETED,
}

data class BatteryOptimizeStepUi(
    val step: BatteryOptimizeStep,
    val status: BatteryOptimizeStepStatus = BatteryOptimizeStepStatus.HIDDEN,
) {
    val isVisible: Boolean
        get() = status != BatteryOptimizeStepStatus.HIDDEN

    val isCompleted: Boolean
        get() = status == BatteryOptimizeStepStatus.COMPLETED
}
