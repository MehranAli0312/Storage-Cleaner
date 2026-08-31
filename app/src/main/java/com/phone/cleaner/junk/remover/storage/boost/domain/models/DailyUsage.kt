package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * Everything measured for one day. [hourlyScreenOn] holds 24 fractions in `0f..1f`;
 * it is all zeros when the platform reports no screen events for the day.
 */
data class DailyUsage(
    val apps: List<AppUsageInfo> = emptyList(),
    val screenOnTimeMs: Long = 0L,
    val hourlyScreenOn: List<Float> = List(24) { 0f },
) {
    val isEmpty: Boolean get() = apps.isEmpty()
}
