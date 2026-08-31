package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.content.Context
import android.net.ConnectivityManager
import android.net.TrafficStats
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkThroughput
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkTransport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WifiStandard
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

/**
 * Describes the link the device is actually using.
 *
 * Connectivity itself comes from [NetworkConnectivityChecker], the same source the speed
 * test screens read, so the two can never disagree about whether the device is online.
 * This adds the details that only matter here: address, link speed and Wi-Fi identity.
 *
 * SSID and MAC are withheld from ordinary apps on recent releases — the platform answers
 * with `<unknown ssid>` and a fixed placeholder MAC rather than an error. Both are
 * recognised here and reported as unavailable instead of being shown as if they were real.
 */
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

    /**
     * Traffic counted across every interface since boot.
     *
     * The counters are cumulative, so a rate is the difference between two readings taken
     * a known time apart; the caller owns that timing.
     */
    fun totalTrafficBytes(): TrafficCounters? {
        val received = TrafficStats.getTotalRxBytes()
        val sent = TrafficStats.getTotalTxBytes()

        if (received == TrafficStats.UNSUPPORTED.toLong() ||
            sent == TrafficStats.UNSUPPORTED.toLong()
        ) {
            return null
        }

        return TrafficCounters(receivedBytes = received, sentBytes = sent)
    }

    /**
     * The IPv4 address of the network the app would use.
     *
     * Read through `LinkProperties` — the address of the *active* link — rather than by
     * walking every interface, which would also turn up loopback and idle radios.
     */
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

    /**
     * The hardware address of an interface that is up and not loopback.
     *
     * From Android 6 apps are handed [ANONYMISED_MAC] instead of the real one; that value
     * is treated as no answer rather than shown.
     */
    private fun macAddress(): String? = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null

        Collections.list(interfaces)
            .asSequence()
            .filter { it.isUp && !it.isLoopback }
            .mapNotNull { it.hardwareAddress }
            .map { bytes -> bytes.joinToString(":") { "%02X".format(it) } }
            .firstOrNull { it != ANONYMISED_MAC }
    }.getOrNull()

    /**
     * The Wi-Fi generation of the link.
     *
     * Android only started reporting this at API 30, and even then a driver may answer
     * "unknown"; both cases are null rather than a guess at the oldest standard.
     */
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

    /** Strips the quoting the platform adds, and rejects its "unknown" placeholder. */
    private fun android.net.wifi.WifiInfo.ssid(): String? = runCatching { ssid }
        .getOrNull()
        ?.removeSurrounding("\"")
        ?.takeIf { it.isNotBlank() && it != UNKNOWN_SSID }

    data class TrafficCounters(val receivedBytes: Long, val sentBytes: Long) {

        /** Bytes per second between this reading and an earlier one. */
        fun rateSince(previous: TrafficCounters, elapsedMillis: Long): NetworkThroughput? {
            if (elapsedMillis <= 0L) return null

            val receivedDelta = (receivedBytes - previous.receivedBytes).coerceAtLeast(0L)
            val sentDelta = (sentBytes - previous.sentBytes).coerceAtLeast(0L)

            return NetworkThroughput(
                receivedBytesPerSecond = receivedDelta * MILLIS_PER_SECOND / elapsedMillis,
                sentBytesPerSecond = sentDelta * MILLIS_PER_SECOND / elapsedMillis,
            )
        }

        private companion object {
            const val MILLIS_PER_SECOND = 1_000L
        }
    }

    private companion object {

        /** What `WifiManager` reports when the caller may not see the real network name. */
        const val UNKNOWN_SSID = "<unknown ssid>"

        /** The fixed address every app is given in place of the real hardware one. */
        const val ANONYMISED_MAC = "02:00:00:00:00:00"
    }
}
