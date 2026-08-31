package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** An app named by a finding, carried by package so an action can open it. */
data class FixMyPhoneApp(
    val packageName: String,
    val appName: String,
)

/**
 * The readings a fix can be checked against afterwards.
 *
 * A metric only earns a place here if the device answers the same question a second time with
 * the same kind of number. Everything else a fix might improve — how quickly an app opens, how
 * long the battery now lasts — has no second reading to compare against, so it is never
 * reported as verified.
 */
enum class FixMyPhoneMetric {
    FREE_STORAGE,
    BRIGHTNESS,
    SCREEN_TIMEOUT,
    RUNNING_APPS,
}

/**
 * One pass over what the device will say about itself right now.
 *
 * Every measurement is optional because every measurement is something the platform may
 * refuse: a null means "not measured", never "zero", and no rule may read it as evidence.
 * Only the fields a problem actually needs are filled in, so a diagnosis never pays for a
 * reading it will not use.
 */
data class FixMyPhoneSnapshot(
    val capturedAtMs: Long = 0L,
    val storage: StorageSpecs? = null,
    val batteryLevelPercent: Int? = null,
    val batteryTemperatureCelsius: Float? = null,
    val batteryHealth: BatteryHealth? = null,
    val isCharging: Boolean = false,
    val brightnessPercent: Int? = null,
    val screenTimeoutMs: Long? = null,
    val cpuUtilizationPercent: Int? = null,
    val hasInternet: Boolean? = null,
    val networkTransport: NetworkTransport? = null,
    val linkSpeedMbps: Int? = null,
    val runningAppCount: Int? = null,
    val unusedAppCount: Int? = null,
    val screenTimeMs: Long? = null,
    val topScreenTimeApp: FixMyPhoneApp? = null,
    val topScreenTimeMs: Long? = null,
    val notificationCount: Int? = null,
    val topNotificationApp: FixMyPhoneApp? = null,
    val topNotificationCount: Int? = null,
    val mobileDataTotalBytes: Long? = null,
    val topMobileDataApp: FixMyPhoneApp? = null,
    val topMobileDataBytes: Long? = null,
    val hasUsageAccess: Boolean = false,
    val hasNotificationAccess: Boolean = false,
) {

    /** The comparable reading for [metric], or null when this pass did not measure it. */
    fun valueOf(metric: FixMyPhoneMetric): Long? = when (metric) {
        FixMyPhoneMetric.FREE_STORAGE -> storage?.availableBytes
        FixMyPhoneMetric.BRIGHTNESS -> brightnessPercent?.toLong()
        FixMyPhoneMetric.SCREEN_TIMEOUT -> screenTimeoutMs
        FixMyPhoneMetric.RUNNING_APPS -> runningAppCount?.toLong()
    }
}
