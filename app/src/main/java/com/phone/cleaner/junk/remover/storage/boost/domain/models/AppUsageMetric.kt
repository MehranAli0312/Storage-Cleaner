package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** Which measurement the App Usage screens rank, chart and headline by. */
enum class AppUsageMetric {
    SCREEN_TIME,
    NOTIFICATIONS,
    TIMES_OPENED,
}

/** Slot size a single app's chart is broken into. */
enum class AppUsageBreakdown {
    DAILY,
    HOURLY,
}
