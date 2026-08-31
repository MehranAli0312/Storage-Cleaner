package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DailyUsage
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.usage.AppUsageCalculator
import com.phone.cleaner.junk.remover.storage.boost.util.usage.ScreenMarker
import com.phone.cleaner.junk.remover.storage.boost.util.usage.ScreenSessionCalculator
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * Reads per-app foreground time and screen sessions straight from `UsageStatsManager`.
 * Nothing is estimated here: when the platform has no data the corresponding field stays empty.
 */
class BatteryUsageDataSource(
    private val context: Context,
) {

    fun isUsageAccessGranted(): Boolean = UsageAccessHelper.isGranted(context)

    suspend fun loadDailyUsage(day: UsageDay): DailyUsage = withContext(Dispatchers.IO) {
        val usageStatsManager = context
            .getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: error("UsageStatsManager is unavailable on this device")

        val queryEndMs = day.queryEndMs(System.currentTimeMillis())
        if (queryEndMs <= day.startMs) return@withContext DailyUsage()

        val foregroundByPackage = ForegroundTimeQuery.totalsByPackage(
            usageStatsManager = usageStatsManager,
            startMs = day.startMs,
            endMs = queryEndMs,
        )
        coroutineContext.ensureActive()

        val apps = toAppUsageInfo(foregroundByPackage)
        coroutineContext.ensureActive()

        val sessions = ScreenSessionCalculator.toSessions(
            markers = queryScreenMarkers(usageStatsManager, day.startMs, queryEndMs),
            rangeStartMs = day.startMs,
            rangeEndMs = queryEndMs,
        )

        DailyUsage(
            apps = apps,
            screenOnTimeMs = ScreenSessionCalculator.totalDurationMs(sessions),
            hourlyScreenOn = ScreenSessionCalculator.hourlyFractions(sessions, day.startMs),
        )
    }

    private fun toAppUsageInfo(foregroundByPackage: Map<String, Long>): List<AppUsageInfo> {
        val packageManager = context.packageManager

        return AppUsageCalculator.rank(foregroundByPackage).mapNotNull { ranked ->
            runCatching {
                val applicationInfo = packageManager.getApplicationInfo(ranked.packageName, 0)
                AppUsageInfo(
                    packageName = ranked.packageName,
                    appName = applicationInfo.loadLabel(packageManager).toString(),
                    icon = applicationInfo.loadIcon(packageManager),
                    foregroundTimeMs = ranked.foregroundTimeMs,
                    usagePercent = ranked.usagePercent,
                )
            }.getOrNull()
        }
    }

    /**
     * Screen on/off events are only reported from API 28. Older devices fall back to
     * activity resume/pause events, which mark the same "something was on screen" spans.
     */
    @Suppress("DEPRECATION")
    private fun queryScreenMarkers(
        usageStatsManager: UsageStatsManager,
        startMs: Long,
        endMs: Long,
    ): List<ScreenMarker> = runCatching {
        val screenMarkers = mutableListOf<ScreenMarker>()
        val activityMarkers = mutableListOf<ScreenMarker>()

        val events = usageStatsManager.queryEvents(startMs, endMs)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                SCREEN_INTERACTIVE ->
                    screenMarkers += ScreenMarker(event.timeStamp, interactive = true)

                SCREEN_NON_INTERACTIVE ->
                    screenMarkers += ScreenMarker(event.timeStamp, interactive = false)

                UsageEvents.Event.MOVE_TO_FOREGROUND ->
                    activityMarkers += ScreenMarker(event.timeStamp, interactive = true)

                UsageEvents.Event.MOVE_TO_BACKGROUND ->
                    activityMarkers += ScreenMarker(event.timeStamp, interactive = false)
            }
        }

        screenMarkers.ifEmpty { activityMarkers }
    }.getOrDefault(emptyList())

    private companion object {
        /** `UsageEvents.Event.SCREEN_INTERACTIVE`, inlined to stay usable below API 28. */
        const val SCREEN_INTERACTIVE = 15

        /** `UsageEvents.Event.SCREEN_NON_INTERACTIVE`, inlined to stay usable below API 28. */
        const val SCREEN_NON_INTERACTIVE = 16
    }
}
