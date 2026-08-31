package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep

enum class BatteryOptimizeStepStatus {
    /** Not yet shown in the UI. */
    HIDDEN,

    /** Visible, work in progress. */
    RUNNING,

    /** Visible, applied successfully. */
    COMPLETED,

    /** Visible, skipped (e.g. missing WRITE_SETTINGS). */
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
