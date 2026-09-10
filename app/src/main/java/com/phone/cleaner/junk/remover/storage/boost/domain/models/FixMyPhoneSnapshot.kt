package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class FixMyPhoneApp(
    val packageName: String,
    val appName: String,
)

enum class FixMyPhoneMetric {
    FREE_STORAGE,
    BRIGHTNESS,
    SCREEN_TIMEOUT,
    RUNNING_APPS,
}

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

    fun valueOf(metric: FixMyPhoneMetric): Long? = when (metric) {
        FixMyPhoneMetric.FREE_STORAGE -> storage?.availableBytes
        FixMyPhoneMetric.BRIGHTNESS -> brightnessPercent?.toLong()
        FixMyPhoneMetric.SCREEN_TIMEOUT -> screenTimeoutMs
        FixMyPhoneMetric.RUNNING_APPS -> runningAppCount?.toLong()
    }
}
