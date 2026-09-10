package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.app.ActivityManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.notification.NotificationCountStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDataUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class CheapSignalCollector(
    private val context: Context,
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
    private val getDataUsageUseCase: GetDataUsageUseCase,
    private val getAppsUseCase: GetAppsUseCase,
    private val notificationCountStore: NotificationCountStore,
) {

    suspend fun collect(nowMs: Long): SignalSnapshot = withContext(Dispatchers.IO) {
        SignalSnapshot.of(
            listOfNotNull(
                read { freeStoragePercent(nowMs) },
                read { appCacheBytes(nowMs) },
                read { ramUsedPercent(nowMs) },
                read { notificationsThisWeek(nowMs) },
                read { dataUsagePercent(nowMs) },
                read { unusedAppsCount(nowMs) },
            ),
        )
    }

    private suspend fun freeStoragePercent(nowMs: Long): SignalReading? {
        val specs = getDeviceInfoUseCase.storageSpecs()
        val percent = specs.freePercent ?: return null
        return SignalReading(
            type = SignalType.FREE_STORAGE_PERCENT,
            value = percent.toDouble(),
            bytes = specs.availableBytes,
            count = percent,
            computedAt = nowMs,
        )
    }

    private suspend fun appCacheBytes(nowMs: Long): SignalReading? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        if (!UsageAccessHelper.isGranted(context)) return null

        val statsManager = context.getSystemService(Context.STORAGE_STATS_SERVICE)
            as? StorageStatsManager ?: return null
        val user = Process.myUserHandle()

        val total = getAppsUseCase.getUserInstalledApps().sumOf { app ->
            runCatching {
                statsManager.queryStatsForPackage(
                    StorageManager.UUID_DEFAULT,
                    app.packageName,
                    user,
                ).cacheBytes
            }.getOrDefault(0L)
        }
        if (total <= 0L) return null
        return SignalReading.ofBytes(SignalType.APP_CACHE_BYTES, total, nowMs)
    }

    private fun ramUsedPercent(nowMs: Long): SignalReading? {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE)
            as? ActivityManager ?: return null
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        if (memoryInfo.totalMem <= 0L) return null

        val used = (memoryInfo.totalMem - memoryInfo.availMem).coerceAtLeast(0L)
        val percent = ((used * 100.0) / memoryInfo.totalMem).toInt()
        return SignalReading.ofPercent(SignalType.RAM_USED_PERCENT, percent, nowMs)
    }

    private suspend fun notificationsThisWeek(nowMs: Long): SignalReading? {
        notificationCountStore.load()

        var total = 0
        var daysWithData = 0
        repeat(NOTIFICATION_WINDOW_DAYS) { dayIndex ->
            val dayStart = UsageDayFactory
                .dayContaining(nowMs - TimeUnit.DAYS.toMillis(dayIndex.toLong()))
                .startMs
            val dayTotals = notificationCountStore.totals(dayStart)
            if (dayTotals.isNotEmpty()) daysWithData++
            total += dayTotals.values.sum()
        }
        if (daysWithData == 0) return null
        return SignalReading.ofCount(SignalType.BLOCKED_NOTIFICATIONS_WEEK, total, nowMs)
    }

    private suspend fun dataUsagePercent(nowMs: Long): SignalReading? {
        if (!getDataUsageUseCase.isUsageAccessGranted()) return null

        val thisMonth = getDataUsageUseCase(NetworkType.MOBILE, UsagePeriod.THIS_MONTH)
        val lastMonth = getDataUsageUseCase(NetworkType.MOBILE, UsagePeriod.LAST_MONTH)
        if (lastMonth.totalBytes <= 0L || thisMonth.totalBytes <= 0L) return null

        val percent = ((thisMonth.totalBytes * 100.0) / lastMonth.totalBytes).toInt()
        return SignalReading.ofPercent(SignalType.DATA_USAGE_PERCENT, percent, nowMs)
    }

    private suspend fun unusedAppsCount(nowMs: Long): SignalReading? {
        if (!UsageAccessHelper.isGranted(context)) return null

        val cutoff = nowMs - TimeUnit.DAYS.toMillis(UNUSED_APP_DAYS)
        val count = getAppsUseCase.getUserInstalledApps()
            .count { app -> app.lastUsedTimeMs in 1 until cutoff }
        return SignalReading.ofCount(SignalType.UNUSED_APPS_COUNT, count, nowMs)
    }

    private inline fun read(block: () -> SignalReading?): SignalReading? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private companion object {

        const val NOTIFICATION_WINDOW_DAYS = 7

        const val UNUSED_APP_DAYS = 30L
    }
}
