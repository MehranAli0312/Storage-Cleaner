package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@DrawableRes
internal fun AppUsageMetric.heroGlyphRes(): Int = when (this) {
    AppUsageMetric.NOTIFICATIONS -> R.drawable.ic_tool_glyph_notification_stats
    AppUsageMetric.SCREEN_TIME, AppUsageMetric.TIMES_OPENED -> R.drawable.ic_tool_glyph_screen_time
}

internal fun AppUsageMetric.heroPalette(): Icon3DPalette = when (this) {
    AppUsageMetric.NOTIFICATIONS -> Icon3DPalette.Amber
    AppUsageMetric.SCREEN_TIME, AppUsageMetric.TIMES_OPENED -> Icon3DPalette.Ocean
}
