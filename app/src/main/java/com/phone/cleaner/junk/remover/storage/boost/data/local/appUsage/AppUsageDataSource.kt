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

/**
 * Screen time, times opened and unlocks read from `UsageStatsManager`, joined with the
 * notification tally the app's own listener keeps.
 *
 * Two different platform calls answer two different questions, and the split is deliberate:
 *
 * - **How long** an app was on screen comes from [ForegroundTimeQuery], the same
 *   aggregation the system's own screen-time figures are built on. It is the number the
 *   totals and the app list report.
 * - **When** it was on screen comes from the raw event stream, the only source with
 *   timestamps fine enough to split a day into hours. Sessions rebuilt from events can
 *   fall a little short of the aggregate — an app already in front when the window opened
 *   has no resume event inside it — so they shape the hourly chart rather than supply the
 *   headline.
 *
 * Nothing here is estimated. A day the platform has no events for reports zero, and a day
 * before notification access was granted reports no notifications rather than none posted.
 */
class AppUsageDataSource(
    private val context: Context,
    private val notificationCountStore: NotificationCountStore,
    private val nowProvider: () -> Long = System::currentTimeMillis,
) {

    private val usageStatsManager: UsageStatsManager?
        get() = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    fun isUsageAccessGranted(): Boolean = UsageAccessHelper.isGranted(context)

    /** One day of measurements: the device totals, and the apps behind them. */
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
                    // Screen-on time belongs to the device rather than to the sum of its
                    // apps: the two differ whenever something was on screen that reports
                    // no foreground time of its own.
                    screenTimeMs = ScreenSessionCalculator.totalDurationMs(events.screenSessions),
                    // Counted from the listed apps so the headline and the list below it
                    // can never disagree about the same day.
                    notificationCount = apps.sumOf { it.measure.notificationCount },
                    timesOpened = apps.sumOf { it.measure.timesOpened },
                ),
                unlockCount = events.unlockTimestamps.size,
            ),
            apps = apps,
        )
    }

    /** Device totals for each of the seven days of [week], for the weekly charts. */
    suspend fun loadWeekTotals(week: UsageWeek): List<DayUsageTotals> =
        withContext(Dispatchers.IO) {
            val manager = requireManager()
            val endMs = week.queryEndMs(nowProvider())
            if (endMs <= week.startMs) {
                return@withContext week.days.map { DayUsageTotals(it.startMs) }
            }

            // One pass over the whole week rather than seven: screen sessions and unlocks
            // come from the same event stream, and splitting it by day afterwards is free.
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

    /**
     * One app across the seven days of the week [day] falls in, or the twenty-four hours
     * of [day] itself. [AppUsageSeries.app] always carries the totals for [day] itself,
     * which is what the headline above the chart reports.
     */
    suspend fun loadAppSeries(
        packageName: String,
        day: UsageDay,
        breakdown: AppUsageBreakdown,
    ): AppUsageSeries = withContext(Dispatchers.IO) {
        val manager = requireManager()
        val app = loadAppEntry(manager, packageName, day)
        currentCoroutineContext().ensureActive()

        val slots = when (breakdown) {
            AppUsageBreakdown.HOURLY -> hourlySlots(manager, packageName, day)
            AppUsageBreakdown.DAILY -> dailySlots(manager, packageName, day)
        }

        AppUsageSeries(app = app, slots = slots)
    }

    private suspend fun loadAppEntry(
        manager: UsageStatsManager,
        packageName: String,
        day: UsageDay,
    ): AppUsageEntry {
        val identity = resolve(packageName)
        val endMs = day.queryEndMs(nowProvider())

        val measure = if (endMs <= day.startMs) {
            UsageMeasure()
        } else {
            UsageMeasure(
                screenTimeMs = ForegroundTimeQuery
                    .totalsByPackage(manager, day.startMs, endMs)[packageName] ?: 0L,
                notificationCount = notificationCountStore.totals(day.startMs)[packageName] ?: 0,
                timesOpened = queryEvents(manager, day.startMs, endMs)
                    .opens.count { it.packageName == packageName },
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
        manager: UsageStatsManager,
        packageName: String,
        day: UsageDay,
    ): List<UsageMeasure> {
        val endMs = day.queryEndMs(nowProvider())
        if (endMs <= day.startMs) return List(HOURS_PER_DAY) { UsageMeasure() }

        val events = queryEvents(manager, day.startMs, endMs)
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

    /**
     * Everything one pass over the event stream yields.
     *
     * Screen on/off events are only reported from API 28. Older devices fall back to
     * activity resume/pause events, which mark the same "something was on screen" spans.
     */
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
            // Dismissing the keyguard is the event that actually means the user unlocked
            // this phone. Devices that never report it fall back to the screen coming on,
            // which is the closest thing they do report.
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

    /**
     * The label and icon to show for a package, or null for one the user cannot open.
     *
     * Usage stats are full of packages with no launcher entry — the system UI, the
     * launcher itself, background services — and a list of the user's own apps is no place
     * for things they have never seen or opened.
     */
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

        /** `UsageEvents.Event.SCREEN_INTERACTIVE`, inlined to stay usable below API 28. */
        const val SCREEN_INTERACTIVE = 15

        /** `UsageEvents.Event.SCREEN_NON_INTERACTIVE`, inlined to stay usable below API 28. */
        const val SCREEN_NON_INTERACTIVE = 16

        /** `UsageEvents.Event.KEYGUARD_HIDDEN`, inlined to stay usable below API 28. */
        const val KEYGUARD_HIDDEN = 18

        /** `UsageEvents.Event.ACTIVITY_STOPPED`, inlined to stay usable below API 29. */
        const val ACTIVITY_STOPPED = 23
    }
}
