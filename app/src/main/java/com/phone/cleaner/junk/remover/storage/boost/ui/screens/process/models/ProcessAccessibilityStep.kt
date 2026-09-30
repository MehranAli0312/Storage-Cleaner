package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class ProcessAccessibilityStep(
    @param:StringRes @get:StringRes val textRes: Int,
) {
    FIND_APP(R.string.accessibility_step_find_app),
    TOGGLE_ON(R.string.accessibility_step_toggle),
    ALLOW(R.string.accessibility_step_allow),
}
