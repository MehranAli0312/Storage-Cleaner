package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class ProcessPermissionSheetType(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    @param:StringRes @get:StringRes val labelRes: Int,
    val steps: List<ProcessAccessibilityStep>,
) {
    ACCESSIBILITY(
        iconRes = R.drawable.ic_accessibility_person,
        labelRes = R.string.accessibility,
        steps = ProcessAccessibilityStep.entries,
    ),
    USAGE_ACCESS(
        iconRes = R.drawable.ic_tool_glyph_screen_time,
        labelRes = R.string.usage_access,
        steps = listOf(ProcessAccessibilityStep.TOGGLE_ON),
    ),
}
