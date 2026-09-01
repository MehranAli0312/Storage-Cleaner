package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/** When the next planner run should happen, and the hour it will report itself as. */
data class NotificationSlot(
    val triggerAtMs: Long,
    val hour: Int,
)

/**
 * Decides what time of day this device hears from the app.
 *
 * Three things shape it, in order. The base is the user's own busiest hour if usage access
 * makes that knowable, minus a lead so the message arrives before they pick the phone up
 * rather than during. A deterministic per-install offset spreads devices out so the whole
 * install base is not woken in the same minute — deterministic because a slot that moved
 * every day would read as an app that cannot make up its mind. And the quiet window
 * overrides both: nothing goes out between 22:00 and 08:00, whatever the other two say.
 */
class NotificationSlotCalculator(private val context: Context) {

    /**
     * The next moment a planner run should fire.
     *
     * Always strictly in the future: a slot computed as "now" would let a run that took a
     * few seconds enqueue itself for a time already past, and WorkManager would spin.
     */
    fun nextSlot(
        nowMs: Long,
        settings: NotificationSettings,
        personalSlotHour: Int,
        installationId: String,
    ): NotificationSlot {
        val jitter = jitterMinutes(installationId, settings.jitterMinutes)
        val baseMinutes = baseMinuteOfDay(settings, personalSlotHour)
        val slotMinutes = normalizeMinuteOfDay(baseMinutes + jitter)

        val candidate = nextOccurrence(nowMs, slotMinutes)
        val hour = candidate.hourOfDay()

        if (!isQuiet(hour, settings)) {
            return NotificationSlot(candidate, hour)
        }

        // Pushed out of the quiet window to the next day's default hour, keeping the same
        // per-install offset so the device does not suddenly share a minute with everyone
        // else whose slot was clamped.
        val fallbackMinutes = normalizeMinuteOfDay(settings.defaultSlotHour * MINUTES_PER_HOUR + jitter)
        val fallback = nextOccurrence(candidate, fallbackMinutes)
        val fallbackHour = fallback.hourOfDay()
        if (!isQuiet(fallbackHour, settings)) {
            return NotificationSlot(fallback, fallbackHour)
        }

        // Only reachable if the configured default hour is itself inside the quiet window,
        // which is a misconfiguration rather than a state to honour: land on the first
        // minute the window allows.
        val opening = nextOccurrence(candidate, settings.quietEndHour * MINUTES_PER_HOUR)
        return NotificationSlot(opening, settings.quietEndHour)
    }

    /**
     * Whether [atMs] falls inside the quiet window.
     *
     * Checked again at post time, not only when the slot is computed: a worker the system
     * deferred can run hours after its slot, and the window is a promise about when the
     * phone buzzes, not about when the work was scheduled.
     */
    fun isQuietNow(atMs: Long, settings: NotificationSettings): Boolean =
        isQuiet(atMs.hourOfDay(), settings)

    /**
     * The hour this device is most often on its phone, over the last seven days.
     *
     * Counted from app launches rather than screen time so a single long session does not
     * outweigh a habit; a device that never granted usage access has no answer here and
     * falls back to the configured default hour.
     */
    @Suppress("DEPRECATION")
    suspend fun computePersonalSlotHour(nowMs: Long): Int? = withContext(Dispatchers.IO) {
        if (!UsageAccessHelper.isGranted(context)) return@withContext null

        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE)
            as? UsageStatsManager ?: return@withContext null

        val since = nowMs - TimeUnit.DAYS.toMillis(USAGE_LOOKBACK_DAYS)
        val opensByHour = IntArray(HOURS_PER_DAY)

        runCatching {
            val events = manager.queryEvents(since, nowMs)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType != UsageEvents.Event.MOVE_TO_FOREGROUND) continue
                opensByHour[event.timeStamp.hourOfDay()]++
            }
        }.getOrElse { return@withContext null }

        val busiest = opensByHour.indices.maxByOrNull { opensByHour[it] } ?: return@withContext null
        if (opensByHour[busiest] < MIN_OPENS_FOR_PERSONAL_SLOT) return@withContext null
        busiest
    }

    /**
     * The busiest hour, minus the lead, or the configured default when there is no
     * usage-derived hour to work from.
     */
    private fun baseMinuteOfDay(settings: NotificationSettings, personalSlotHour: Int): Int =
        if (personalSlotHour in 0 until HOURS_PER_DAY) {
            personalSlotHour * MINUTES_PER_HOUR - settings.personalSlotLeadMinutes
        } else {
            settings.defaultSlotHour * MINUTES_PER_HOUR
        }

    /**
     * A stable offset in `-jitter..+jitter`, drawn from the install's own id.
     *
     * The hash is taken of a string that never changes, so the offset is the same every
     * day for this install and different from the next one's.
     */
    private fun jitterMinutes(installationId: String, jitter: Int): Int {
        if (jitter <= 0) return 0
        val span = jitter * 2 + 1
        return abs(installationId.hashCode().toLong() % span).toInt() - jitter
    }

    private fun normalizeMinuteOfDay(minutes: Int): Int =
        ((minutes % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY

    /** The first time after [afterMs] that the clock reads [minuteOfDay]. */
    private fun nextOccurrence(afterMs: Long, minuteOfDay: Int): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = afterMs
            set(Calendar.HOUR_OF_DAY, minuteOfDay / MINUTES_PER_HOUR)
            set(Calendar.MINUTE, minuteOfDay % MINUTES_PER_HOUR)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= afterMs) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    /** Handles the window wrapping past midnight, which the default 22:00–08:00 does. */
    private fun isQuiet(hour: Int, settings: NotificationSettings): Boolean {
        val start = settings.quietStartHour
        val end = settings.quietEndHour
        if (start == end) return false
        return if (start > end) hour >= start || hour < end else hour in start until end
    }

    private fun Long.hourOfDay(): Int = Calendar.getInstance()
        .apply { timeInMillis = this@hourOfDay }
        .get(Calendar.HOUR_OF_DAY)

    private companion object {

        const val HOURS_PER_DAY = 24
        const val MINUTES_PER_HOUR = 60
        const val MINUTES_PER_DAY = HOURS_PER_DAY * MINUTES_PER_HOUR
        const val USAGE_LOOKBACK_DAYS = 7L

        /** Below this the busiest hour is noise, not a habit worth scheduling around. */
        const val MIN_OPENS_FOR_PERSONAL_SLOT = 5
    }
}
