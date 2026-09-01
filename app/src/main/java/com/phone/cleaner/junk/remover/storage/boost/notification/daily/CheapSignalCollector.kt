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

/**
 * The readings that cost nothing worth budgeting for, taken on every planner run.
 *
 * Everything here is a single system query or an in-memory tally the app already keeps —
 * no media library walk, no image labelling, no per-file work. That is what makes it safe
 * to run daily without waiting for the device to be charging and idle.
 *
 * A reading the device declines to give — usage access not granted, a service missing on
 * this OEM — is simply absent from the result. An absent signal drops its candidate out of
 * the pool, which is the correct outcome: better to say nothing than to guess a number.
 */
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

    /**
     * Free space on the internal volume, as a whole percent.
     *
     * The byte count rides along even though the copy prints the percentage: the
     * storage-drop boost compares this reading against an earlier one, and a percentage
     * that has moved by a point is far too coarse to tell a real drop from rounding.
     */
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

    /**
     * What every installed app is holding in cache, as the platform accounts for it.
     *
     * This is the accounted figure rather than a directory walk, which is the only version
     * of it that is cheap. No candidate is scored on it yet — Junk Cleaner's own total is
     * what `c_junk` reports — but it is the reading that would back one.
     *
     * The package list comes from the same scanner App Cleaner uses rather than from a
     * bare `getInstalledApplications`, which since Android 11 returns only what the
     * manifest's `queries` block makes visible. Sharing the list is what keeps this total
     * consistent with the one the screens show instead of quietly larger or smaller.
     */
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

    /**
     * How many notifications the device's apps posted over the last seven days.
     *
     * The tally comes from the listener the App Usage feature already runs, so it starts on
     * the day notification access was granted and counts nothing before that. A device that
     * has never granted it reports no reading at all rather than zero, because zero would
     * read as a quiet week.
     */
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

    /**
     * This month's mobile data as a percentage of last month's whole month.
     *
     * The platform never tells an app what the user's plan allows, so a "% of your plan"
     * figure would be invented. Last month's total is the one reference point the device
     * actually has, it is on the Data Usage screen beside this month's, and it answers the
     * question that matters: is this month running hotter than the last one.
     */
    private suspend fun dataUsagePercent(nowMs: Long): SignalReading? {
        if (!getDataUsageUseCase.isUsageAccessGranted()) return null

        val thisMonth = getDataUsageUseCase(NetworkType.MOBILE, UsagePeriod.THIS_MONTH)
        val lastMonth = getDataUsageUseCase(NetworkType.MOBILE, UsagePeriod.LAST_MONTH)
        if (lastMonth.totalBytes <= 0L || thisMonth.totalBytes <= 0L) return null

        val percent = ((thisMonth.totalBytes * 100.0) / lastMonth.totalBytes).toInt()
        return SignalReading.ofPercent(SignalType.DATA_USAGE_PERCENT, percent, nowMs)
    }

    /** Installed apps the user has not opened in the last 30 days. */
    private suspend fun unusedAppsCount(nowMs: Long): SignalReading? {
        if (!UsageAccessHelper.isGranted(context)) return null

        val cutoff = nowMs - TimeUnit.DAYS.toMillis(UNUSED_APP_DAYS)
        val count = getAppsUseCase.getUserInstalledApps()
            .count { app -> app.lastUsedTimeMs in 1 until cutoff }
        return SignalReading.ofCount(SignalType.UNUSED_APPS_COUNT, count, nowMs)
    }

    /**
     * One failing reading must not cost the run its other five.
     *
     * These are system queries on hardware the app does not control; an OEM that throws
     * from one of them should cost that signal and nothing else.
     */
    private inline fun read(block: () -> SignalReading?): SignalReading? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private companion object {

        /** The window `c_blocked` reports over, matching the "this week" in its copy. */
        const val NOTIFICATION_WINDOW_DAYS = 7

        const val UNUSED_APP_DAYS = 30L
    }
}
