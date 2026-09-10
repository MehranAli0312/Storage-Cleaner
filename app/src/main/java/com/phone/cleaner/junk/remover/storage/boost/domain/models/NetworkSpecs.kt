package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class WifiStandard {
    LEGACY,
    WIFI_4,
    WIFI_5,
    WIFI_6,
    WIFI_7,
    WIGIG,
}

data class NetworkSpecs(
    val isConnected: Boolean,
    val transport: NetworkTransport?,
    val wifiStandard: WifiStandard?,
    val ipAddress: String?,
    val macAddress: String?,
    val ssid: String?,
    val linkSpeedMbps: Int?,
)
