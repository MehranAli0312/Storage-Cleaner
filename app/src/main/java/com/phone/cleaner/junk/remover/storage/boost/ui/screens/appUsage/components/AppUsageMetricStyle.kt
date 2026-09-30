package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

internal fun AppUsageMetric.heroPalette(): Icon3DPalette = when (this) {
    AppUsageMetric.NOTIFICATIONS -> Icon3DPalette.Amber
    AppUsageMetric.SCREEN_TIME, AppUsageMetric.TIMES_OPENED -> Icon3DPalette.Ocean
}
