package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep

enum class BatteryOptimizeStepStatus {
    HIDDEN,

    RUNNING,

    COMPLETED,

    SKIPPED,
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
