package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkTransport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WifiStandard
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

class NetworkSpecsDataSource(
    private val context: Context,
    private val connectivityChecker: NetworkConnectivityChecker,
) {

    fun getNetworkSpecs(): NetworkSpecs {
        val status = connectivityChecker.currentStatus()
        val transport = (status as? NetworkStatus.Connected)?.transport
        val wifiInfo = wifiInfo().takeIf { transport == NetworkTransport.WIFI }

        return NetworkSpecs(
            isConnected = status.isConnected,
            transport = transport,
            wifiStandard = wifiInfo?.let(::wifiStandard),
            ipAddress = ipAddress(),
            macAddress = macAddress(),
            ssid = wifiInfo?.ssid(),
            linkSpeedMbps = wifiInfo?.linkSpeed?.takeIf { it > 0 },
        )
    }

    private fun ipAddress(): String? {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return null

        return runCatching {
            val network = connectivityManager.activeNetwork ?: return@runCatching null
            connectivityManager.getLinkProperties(network)
                ?.linkAddresses
                ?.map { it.address }
                ?.filterIsInstance<Inet4Address>()
                ?.firstOrNull { !it.isLoopbackAddress }
                ?.hostAddress
        }.getOrNull()
    }

    private fun macAddress(): String? = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null

        Collections.list(interfaces)
            .asSequence()
            .filter { it.isUp && !it.isLoopback }
            .mapNotNull { it.hardwareAddress }
            .map { bytes -> bytes.joinToString(":") { "%02X".format(it) } }
            .firstOrNull { it != ANONYMISED_MAC }
    }.getOrNull()

    private fun wifiStandard(wifiInfo: android.net.wifi.WifiInfo): WifiStandard? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null

        val standard = runCatching { wifiInfo.wifiStandard }.getOrNull() ?: return null

        return when (standard) {
            ScanResult.WIFI_STANDARD_LEGACY -> WifiStandard.LEGACY
            ScanResult.WIFI_STANDARD_11N -> WifiStandard.WIFI_4
            ScanResult.WIFI_STANDARD_11AC -> WifiStandard.WIFI_5
            ScanResult.WIFI_STANDARD_11AX -> WifiStandard.WIFI_6
            ScanResult.WIFI_STANDARD_11AD -> WifiStandard.WIGIG
            ScanResult.WIFI_STANDARD_11BE -> WifiStandard.WIFI_7
            else -> null
        }
    }

    @Suppress("DEPRECATION")
    private fun wifiInfo(): android.net.wifi.WifiInfo? = runCatching {
        val wifiManager = context.applicationContext
            .getSystemService(Context.WIFI_SERVICE) as? WifiManager
        wifiManager?.connectionInfo
    }.getOrNull()

    private fun android.net.wifi.WifiInfo.ssid(): String? = runCatching { ssid }
        .getOrNull()
        ?.removeSurrounding("\"")
        ?.takeIf { it.isNotBlank() && it != UNKNOWN_SSID }

    private companion object {

        const val UNKNOWN_SSID = "<unknown ssid>"

        const val ANONYMISED_MAC = "02:00:00:00:00:00"
    }
}
