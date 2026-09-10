package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class FixMyPhoneActionTarget {
    JUNK_CLEANER,
    FILE_CLEANER,
    COMPRESS_MEDIA,
    APP_CLEANER,
    PROCESS_MANAGER,
    BATTERY_MANAGER,
    BATTERY_USAGE,
    APP_USAGE,
    APP_ACTIVITY,
    DATA_USAGE,
    INTERNET_SPEED_TEST,
    APP_DETAILS_SETTINGS,
    APP_DATA_USAGE_SETTINGS,
    PLAY_STORE,
    WIFI_SETTINGS,
    GRANT_USAGE_ACCESS,
    GRANT_NOTIFICATION_ACCESS,
}

val FixMyPhoneActionTarget.verifiableMetrics: Set<FixMyPhoneMetric>
    get() = when (this) {
        FixMyPhoneActionTarget.JUNK_CLEANER,
        FixMyPhoneActionTarget.FILE_CLEANER,
        FixMyPhoneActionTarget.COMPRESS_MEDIA,
        FixMyPhoneActionTarget.APP_CLEANER,
        -> setOf(FixMyPhoneMetric.FREE_STORAGE)

        FixMyPhoneActionTarget.BATTERY_MANAGER ->
            setOf(FixMyPhoneMetric.BRIGHTNESS, FixMyPhoneMetric.SCREEN_TIMEOUT)

        FixMyPhoneActionTarget.PROCESS_MANAGER -> setOf(FixMyPhoneMetric.RUNNING_APPS)

        else -> emptySet()
    }

data class FixMyPhoneAction(
    val target: FixMyPhoneActionTarget,
    val app: FixMyPhoneApp? = null,
)
