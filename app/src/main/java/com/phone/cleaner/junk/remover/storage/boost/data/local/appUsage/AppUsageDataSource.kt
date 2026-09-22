package com.phone.cleaner.junk.remover.storage.boost.data.local.appUsage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.drawable.Drawable
import com.phone.cleaner.junk.remover.storage.boost.data.local.ForegroundTimeQuery
import com.phone.cleaner.junk.remover.storage.boost.data.local.notification.NotificationCountStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageEntry
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsageMeasure
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.usage.AppMarker
import com.phone.cleaner.junk.remover.storage.boost.util.usage.AppSessionCalculator
import com.phone.cleaner.junk.remover.storage.boost.util.usage.DAYS_PER_WEEK
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOUR_MS
import com.phone.cleaner.junk.remover.storage.boost.util.usage.ScreenMarker
import com.phone.cleaner.junk.remover.storage.boost.util.usage.ScreenSessionCalculator
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageInterval
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeek
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class AppUsageDataSource(
    private val context: Context,
    private val notificationCountStore: NotificationCountStore,
    private val nowProvider: () -> Long = System::currentTimeMillis,
) {

    private val usageStatsManager: UsageStatsManager?
        get() = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    fun isUsageAccessGranted(): Boolean = UsageAccessHelper.isGranted(context)

    suspend fun loadDayReport(day: UsageDay): DayUsageReport = withContext(Dispatchers.IO) {
        val manager = requireManager()
        val endMs = day.queryEndMs(nowProvider())
        if (endMs <= day.startMs) return@withContext DayUsageReport(DayUsageTotals(day.startMs))

        val foregroundByPackage = ForegroundTimeQuery.totalsByPackage(manager, day.startMs, endMs)
        currentCoroutineContext().ensureActive()

        val events = queryEvents(manager, day.startMs, endMs)
        currentCoroutineContext().ensureActive()

        val opensByPackage = events.opens.groupingBy { it.packageName }.eachCount()
        val notificationsByPackage = notificationCountStore.totals(day.startMs)

        val apps = (foregroundByPackage.keys + opensByPackage.keys + notificationsByPackage.keys)
            .mapNotNull { packageName ->
                val identity = resolve(packageName) ?: return@mapNotNull null
                val measure = UsageMeasure(
                    screenTimeMs = foregroundByPackage[packageName] ?: 0L,
                    notificationCount = notificationsByPackage[packageName] ?: 0,
                    timesOpened = opensByPackage[packageName] ?: 0,
                )
                if (measure.isEmpty) {
                    null
                } else {
                    AppUsageEntry(
                        packageName = packageName,
                        appName = identity.label,
                        icon = identity.icon,
                        measure = measure,
                    )
                }
            }

        DayUsageReport(
            totals = DayUsageTotals(
                dayStartMs = day.startMs,
                measure = UsageMeasure(
                    screenTimeMs = ScreenSessionCalculator.totalDurationMs(events.screenSessions),
                    notificationCount = apps.sumOf { it.measure.notificationCount },
                    timesOpened = apps.sumOf { it.measure.timesOpened },
                ),
                unlockCount = events.unlockTimestamps.size,
            ),
            apps = apps,
        )
    }

    suspend fun loadWeekTotals(week: UsageWeek): List<DayUsageTotals> =
        withContext(Dispatchers.IO) {
            val manager = requireManager()
            val endMs = week.queryEndMs(nowProvider())
            if (endMs <= week.startMs) {
                return@withContext week.days.map { DayUsageTotals(it.startMs) }
            }

            val events = queryEvents(manager, week.startMs, endMs)

            week.days.map { day ->
                currentCoroutineContext().ensureActive()
                val dayEndMs = minOf(day.endMs, endMs)
                if (dayEndMs <= day.startMs) return@map DayUsageTotals(day.startMs)

                DayUsageTotals(
                    dayStartMs = day.startMs,
                    measure = UsageMeasure(
                        screenTimeMs = durationWithin(
                            sessions = events.screenSessions,
                            startMs = day.startMs,
                            endMs = dayEndMs,
                        ),
                        notificationCount = notificationCountStore
                            .totals(day.startMs).values.sum(),
                        timesOpened = events.opens.count {
                            it.timestampMs in day.startMs until dayEndMs
                        },
                    ),
                    unlockCount = events.unlockTimestamps.count {
                        it in day.startMs until dayEndMs
                    },
                )
            }
        }

    suspend fun loadAppSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries = withContext(Dispatchers.IO) {
        val manager = requireManager()
        val endMs = day.queryEndMs(nowProvider())
        val dayEvents = if (endMs > day.startMs) queryEvents(manager, day.startMs, endMs) else null

        val app = loadAppEntry(manager, packageName, day, dayEvents)
        currentCoroutineContext().ensureActive()

        val slots = when (breakdown) {
            AppUsageBreakdown.HOURLY -> hourlySlots(packageName, day, dayEvents)
            AppUsageBreakdown.DAILY -> dailySlots(manager, packageName, day)
        }

        AppUsageSeries(app = app, slots = slots)
    }

    private suspend fun loadAppEntry(
        manager: UsageStatsManager,
        packageName: String,
        day: UsageDay,
        dayEvents: RangeEvents?,
    ): AppUsageEntry {
        val identity = resolve(packageName)
        val endMs = day.queryEndMs(nowProvider())

        val measure = if (dayEvents == null || endMs <= day.startMs) {
            UsageMeasure()
        } else {
            UsageMeasure(
                screenTimeMs = ForegroundTimeQuery
                    .totalsByPackage(manager, day.startMs, endMs)[packageName] ?: 0L,
                notificationCount = notificationCountStore.totals(day.startMs)[packageName] ?: 0,
                timesOpened = dayEvents.opens.count { it.packageName == packageName },
            )
        }

        return AppUsageEntry(
            packageName = packageName,
            appName = identity?.label?.takeIf { it.isNotBlank() } ?: packageName,
            icon = identity?.icon,
            measure = measure,
        )
    }

    private suspend fun hourlySlots(
        packageName: String,
        day: UsageDay,
        events: RangeEvents?,
    ): List<UsageMeasure> {
        val endMs = day.queryEndMs(nowProvider())
        if (events == null || endMs <= day.startMs) return List(HOURS_PER_DAY) { UsageMeasure() }

        val hourlyScreenMs = ScreenSessionCalculator.hourlyDurationsMs(
            sessions = events.appSessions[packageName].orEmpty(),
            dayStartMs = day.startMs,
        )
        val hourlyNotifications = notificationCountStore
            .hourlyCounts(day.startMs)[packageName]
            .orEmpty()

        val hourlyOpens = IntArray(HOURS_PER_DAY)
        events.opens
            .filter { it.packageName == packageName }
            .forEach { open ->
                val hour = ((open.timestampMs - day.startMs) / HOUR_MS).toInt()
                if (hour in 0 until HOURS_PER_DAY) hourlyOpens[hour]++
            }

        return List(HOURS_PER_DAY) { hour ->
            UsageMeasure(
                screenTimeMs = hourlyScreenMs.getOrElse(hour) { 0L },
                notificationCount = hourlyNotifications.getOrElse(hour) { 0 },
                timesOpened = hourlyOpens[hour],
            )
        }
    }

    private suspend fun dailySlots(
        manager: UsageStatsManager,
        packageName: String,
        day: UsageDay,
    ): List<UsageMeasure> {
        val week = UsageWeekFactory.weekContaining(day)
        val weekEndMs = week.queryEndMs(nowProvider())
        if (weekEndMs <= week.startMs) return List(DAYS_PER_WEEK) { UsageMeasure() }

        val opens = queryEvents(manager, week.startMs, weekEndMs)
            .opens
            .filter { it.packageName == packageName }

        return week.days.map { weekDay ->
            currentCoroutineContext().ensureActive()
            val dayEndMs = minOf(weekDay.endMs, weekEndMs)
            if (dayEndMs <= weekDay.startMs) return@map UsageMeasure()

            UsageMeasure(
                screenTimeMs = ForegroundTimeQuery
                    .totalsByPackage(manager, weekDay.startMs, dayEndMs)[packageName] ?: 0L,
                notificationCount = notificationCountStore
                    .totals(weekDay.startMs)[packageName] ?: 0,
                timesOpened = opens.count { it.timestampMs in weekDay.startMs until dayEndMs },
            )
        }
    }

    private fun requireManager(): UsageStatsManager =
        usageStatsManager ?: error("UsageStatsManager is unavailable on this device")

    @Suppress("DEPRECATION")
    private fun queryEvents(
        manager: UsageStatsManager,
        startMs: Long,
        endMs: Long,
    ): RangeEvents = runCatching {
        val screenMarkers = mutableListOf<ScreenMarker>()
        val activityMarkers = mutableListOf<ScreenMarker>()
        val appMarkers = mutableListOf<AppMarker>()
        val opens = mutableListOf<AppOpen>()
        val keyguardHidden = mutableListOf<Long>()
        val screenOn = mutableListOf<Long>()

        val events = manager.queryEvents(startMs, endMs)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName.orEmpty()

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    activityMarkers += ScreenMarker(event.timeStamp, interactive = true)
                    if (packageName.isNotBlank()) {
                        appMarkers += AppMarker(packageName, event.timeStamp, foreground = true)
                        opens += AppOpen(packageName, event.timeStamp)
                    }
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND, ACTIVITY_STOPPED -> {
                    activityMarkers += ScreenMarker(event.timeStamp, interactive = false)
                    if (packageName.isNotBlank()) {
                        appMarkers += AppMarker(packageName, event.timeStamp, foreground = false)
                    }
                }

                SCREEN_INTERACTIVE -> {
                    screenMarkers += ScreenMarker(event.timeStamp, interactive = true)
                    screenOn += event.timeStamp
                }

                SCREEN_NON_INTERACTIVE ->
                    screenMarkers += ScreenMarker(event.timeStamp, interactive = false)

                KEYGUARD_HIDDEN -> keyguardHidden += event.timeStamp
            }
        }

        RangeEvents(
            screenSessions = ScreenSessionCalculator.toSessions(
                markers = screenMarkers.ifEmpty { activityMarkers },
                rangeStartMs = startMs,
                rangeEndMs = endMs,
            ),
            unlockTimestamps = keyguardHidden.ifEmpty { screenOn },
            opens = opens,
            appSessions = AppSessionCalculator.toSessions(appMarkers, startMs, endMs),
        )
    }.getOrDefault(RangeEvents())

    private fun durationWithin(
        sessions: List<UsageInterval>,
        startMs: Long,
        endMs: Long,
    ): Long = AppSessionCalculator.durationWithin(sessions, startMs, endMs)

    private fun resolve(packageName: String): AppIdentity? = runCatching {
        val packageManager = context.packageManager
        if (packageManager.getLaunchIntentForPackage(packageName) == null) {
            return@runCatching null
        }

        val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
        AppIdentity(
            label = applicationInfo.loadLabel(packageManager).toString(),
            icon = applicationInfo.loadIcon(packageManager),
        )
    }.getOrNull()

    private data class AppIdentity(
        val label: String,
        val icon: Drawable?,
    )

    private data class AppOpen(
        val packageName: String,
        val timestampMs: Long,
    )

    private data class RangeEvents(
        val screenSessions: List<UsageInterval> = emptyList(),
        val unlockTimestamps: List<Long> = emptyList(),
        val opens: List<AppOpen> = emptyList(),
        val appSessions: Map<String, List<UsageInterval>> = emptyMap(),
    )

    private companion object {

        const val SCREEN_INTERACTIVE = 15

        const val SCREEN_NON_INTERACTIVE = 16

        const val KEYGUARD_HIDDEN = 18

        const val ACTIVITY_STOPPED = 23
    }
}
