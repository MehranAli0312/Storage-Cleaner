package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** The Wi-Fi generation of a link, as the platform reports it from Android 11. */
enum class WifiStandard {
    LEGACY,
    WIFI_4,
    WIFI_5,
    WIFI_6,
    WIFI_7,
    WIGIG,
}

/**
 * The current link, as far as the platform will describe it.
 *
 * SSID and MAC are deliberately optional: Android withholds both from ordinary apps on
 * recent releases, and the screen says so rather than showing the placeholder the platform
 * hands back.
 */
data class NetworkSpecs(
    val isConnected: Boolean,
    val transport: NetworkTransport?,
    /** The Wi-Fi generation in use, on a link that reports one. */
    val wifiStandard: WifiStandard?,
    val ipAddress: String?,
    val macAddress: String?,
    val ssid: String?,
    val linkSpeedMbps: Int?,
)

/** One second of traffic across every interface, from the platform's own counters. */
data class NetworkThroughput(
    val receivedBytesPerSecond: Long,
    val sentBytesPerSecond: Long,
)
