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

class NetworkUsageDataSource(
    private val context: Context,
) {

    private val statsManager: NetworkStatsManager?
        get() = context.getSystemService(Context.NETWORK_STATS_SERVICE) as? NetworkStatsManager

    suspend fun totalBytes(networkType: NetworkType, range: UsageRange): Long =
        withContext(Dispatchers.IO) {
            deviceBytes(networkType, range.startMs, range.endMs)
        }

    suspend fun dailyBytes(networkType: NetworkType, range: UsageRange): List<Long> =
        withContext(Dispatchers.IO) {
            range.dayStarts.map { dayStart ->
                currentCoroutineContext().ensureActive()

                val dayEnd = (dayStart + DAY_MILLIS - 1).coerceAtMost(range.endMs)
                if (dayEnd <= dayStart) 0L else deviceBytes(networkType, dayStart, dayEnd)
            }
        }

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
