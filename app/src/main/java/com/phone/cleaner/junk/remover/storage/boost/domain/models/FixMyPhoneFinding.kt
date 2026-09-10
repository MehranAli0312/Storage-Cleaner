package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class FixMyPhoneFindingId {
    LOW_STORAGE,
    STORAGE_FILLING_UP,
    HIGH_BATTERY_TEMPERATURE,
    WARM_WHILE_CHARGING,
    MANY_RUNNING_APPS,
    HIGH_CPU_LOAD,
    CPU_LOAD_UNAVAILABLE,
    HIGH_BRIGHTNESS,
    LONG_SCREEN_TIMEOUT,
    HEAVY_SCREEN_TIME_APP,
    UNUSED_APPS,
    NO_INTERNET,
    SLOW_WIFI_LINK,
    ON_MOBILE_DATA,
    HIGH_MOBILE_DATA,
    DATA_HEAVY_APP,
    MANY_NOTIFICATIONS,
    NOISY_APP,
    CRASHES_NOT_MEASURABLE,
    LAUNCH_TIME_NOT_MEASURABLE,
    USAGE_ACCESS_MISSING,
    NOTIFICATION_ACCESS_MISSING,
    NOTHING_MEASURED,
}

data class FixMyPhoneFinding(
    val id: FixMyPhoneFindingId,
    val confidence: FixMyPhoneConfidence,
    val actions: List<FixMyPhoneAction> = emptyList(),
    val app: FixMyPhoneApp? = null,
    val bytes: Long? = null,
    val percent: Int? = null,
    val count: Int? = null,
    val celsius: Float? = null,
    val durationMs: Long? = null,
)
