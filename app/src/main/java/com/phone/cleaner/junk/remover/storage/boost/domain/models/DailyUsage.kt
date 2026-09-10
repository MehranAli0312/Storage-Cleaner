package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class DailyUsage(
    val apps: List<AppUsageInfo> = emptyList(),
    val screenOnTimeMs: Long = 0L,
    val hourlyScreenOn: List<Float> = List(24) { 0f },
) {
    val isEmpty: Boolean get() = apps.isEmpty()
}
