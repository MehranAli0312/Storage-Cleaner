package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo

enum class BatteryDrainSeverity(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val hintRes: Int,
) {
    Heavy(R.string.battery_drain_heavy, R.string.battery_drain_heavy_hint),

    Moderate(R.string.battery_drain_moderate, R.string.battery_drain_other_hint),

    Fine(R.string.battery_drain_fine, R.string.battery_drain_other_hint),
}

private const val HEAVY_PERCENT = 15f
private const val MODERATE_PERCENT = 5f

data class BatteryDrainGroup(
    val severity: BatteryDrainSeverity,
    val apps: List<AppUsageInfo>,
)

internal fun AppUsageInfo.drainSeverity(): BatteryDrainSeverity = when {
    usagePercent >= HEAVY_PERCENT -> BatteryDrainSeverity.Heavy
    usagePercent >= MODERATE_PERCENT -> BatteryDrainSeverity.Moderate
    else -> BatteryDrainSeverity.Fine
}

internal fun List<AppUsageInfo>.groupedByDrain(): List<BatteryDrainGroup> {
    val bySeverity = groupBy { it.drainSeverity() }
    return BatteryDrainSeverity.entries.mapNotNull { severity ->
        val apps = bySeverity[severity]?.sortedByDescending { it.usagePercent }
        if (apps.isNullOrEmpty()) null else BatteryDrainGroup(severity, apps)
    }
}
