package com.phone.cleaner.junk.remover.storage.boost.data.local.dataUsage

import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsageRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Per-app and per-day traffic from the platform's own accounting.
 *
 * Every figure here is received plus sent, as reported by [NetworkStatsManager]. Reads are
 * gated on Usage Access; without it the platform throws rather than returning zero, and
 * that difference is what lets the UI ask for permission instead of showing an empty month
 * as though it were a quiet one.
 */
class NetworkUsageDataSource(
    private val context: Context,
) {

    private val statsManager: NetworkStatsManager?
        get() = context.getSystemService(Context.NETWORK_STATS_SERVICE) as? NetworkStatsManager

    /** Device total for the window, including traffic no installed app accounts for. */
    suspend fun totalBytes(networkType: NetworkType, range: UsageRange): Long =
        withContext(Dispatchers.IO) {
            deviceBytes(networkType, range.startMs, range.endMs)
        }

    /**
     * One total per day of the month. Days that have not happened yet return zero, which
     * is what keeps the chart the shape of the whole month.
     */
    suspend fun dailyBytes(networkType: NetworkType, range: UsageRange): List<Long> =
        withContext(Dispatchers.IO) {
            range.dayStarts.map { dayStart ->
                currentCoroutineContext().ensureActive()

                val dayEnd = (dayStart + DAY_MILLIS - 1).coerceAtMost(range.endMs)
                if (dayEnd <= dayStart) 0L else deviceBytes(networkType, dayStart, dayEnd)
            }
        }

    /**
     * Traffic per UID for the window.
     *
     * Reported against the UID rather than the package because that is how the kernel
     * accounts for it; several packages can share one UID, and the caller resolves which
     * installed app to show.
     */
    suspend fun bytesByUid(networkType: NetworkType, range: UsageRange): Map<Int, Long> =
        withContext(Dispatchers.IO) {
            val manager = statsManager ?: return@withContext emptyMap()
            val byUid = mutableMapOf<Int, Long>()

            @Suppress("DEPRECATION")
            manager.querySummary(
                networkType.toLegacyType(),
                null,
                range.startMs,
                range.endMs,
            ).use { stats ->
                val bucket = NetworkStats.Bucket()
                while (stats.hasNextBucket()) {
                    currentCoroutineContext().ensureActive()
                    stats.getNextBucket(bucket)
                    byUid[bucket.uid] =
                        (byUid[bucket.uid] ?: 0L) + bucket.rxBytes + bucket.txBytes
                }
            }

            byUid
        }

    private fun deviceBytes(networkType: NetworkType, startMs: Long, endMs: Long): Long {
        val manager = statsManager ?: return 0L

        @Suppress("DEPRECATION")
        val bucket = manager.querySummaryForDevice(
            networkType.toLegacyType(),
            // Null covers every subscriber, which avoids needing the phone-state
            // permission just to identify one.
            null,
            startMs,
            endMs,
        )
        return bucket.rxBytes + bucket.txBytes
    }

    @Suppress("DEPRECATION")
    private fun NetworkType.toLegacyType(): Int = when (this) {
        NetworkType.WIFI -> ConnectivityManager.TYPE_WIFI
        NetworkType.MOBILE -> ConnectivityManager.TYPE_MOBILE
    }

    private companion object {
        const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    }
}
