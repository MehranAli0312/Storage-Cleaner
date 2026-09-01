package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo

/**
 * How hard one app leaned on the battery, banded off the share of the day's foreground time
 * it already carries. No new measurement is taken: the bands only decide how a number the
 * screen already shows is presented and what tapping the row does.
 */
enum class BatteryDrainSeverity(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val hintRes: Int,
) {
    /** Worth acting on, so its rows lead into Hibernate Apps. */
    Heavy(R.string.battery_drain_heavy, R.string.battery_drain_heavy_hint),

    Moderate(R.string.battery_drain_moderate, R.string.battery_drain_other_hint),

    Fine(R.string.battery_drain_fine, R.string.battery_drain_other_hint),
}

private const val HEAVY_PERCENT = 15f
private const val MODERATE_PERCENT = 5f

/** One severity band with the apps that fell into it, ranked worst first. */
data class BatteryDrainGroup(
    val severity: BatteryDrainSeverity,
    val apps: List<AppUsageInfo>,
)

internal fun AppUsageInfo.drainSeverity(): BatteryDrainSeverity = when {
    usagePercent >= HEAVY_PERCENT -> BatteryDrainSeverity.Heavy
    usagePercent >= MODERATE_PERCENT -> BatteryDrainSeverity.Moderate
    else -> BatteryDrainSeverity.Fine
}

/**
 * Splits the day's apps into the three bands, in severity order. Bands nothing fell into are
 * left out entirely rather than rendered as an empty heading.
 */
internal fun List<AppUsageInfo>.groupedByDrain(): List<BatteryDrainGroup> {
    val bySeverity = groupBy { it.drainSeverity() }
    return BatteryDrainSeverity.entries.mapNotNull { severity ->
        val apps = bySeverity[severity]?.sortedByDescending { it.usagePercent }
        if (apps.isNullOrEmpty()) null else BatteryDrainGroup(severity, apps)
    }
}
