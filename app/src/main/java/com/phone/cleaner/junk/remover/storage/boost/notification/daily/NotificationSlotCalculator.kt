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

data class NotificationSlot(
    val triggerAtMs: Long,
    val hour: Int,
)

class NotificationSlotCalculator(private val context: Context) {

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

        val fallbackMinutes = normalizeMinuteOfDay(settings.defaultSlotHour * MINUTES_PER_HOUR + jitter)
        val fallback = nextOccurrence(candidate, fallbackMinutes)
        val fallbackHour = fallback.hourOfDay()
        if (!isQuiet(fallbackHour, settings)) {
            return NotificationSlot(fallback, fallbackHour)
        }

        val opening = nextOccurrence(candidate, settings.quietEndHour * MINUTES_PER_HOUR)
        return NotificationSlot(opening, settings.quietEndHour)
    }

    fun isQuietNow(atMs: Long, settings: NotificationSettings): Boolean =
        isQuiet(atMs.hourOfDay(), settings)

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

    private fun baseMinuteOfDay(settings: NotificationSettings, personalSlotHour: Int): Int =
        if (personalSlotHour in 0 until HOURS_PER_DAY) {
            personalSlotHour * MINUTES_PER_HOUR - settings.personalSlotLeadMinutes
        } else {
            settings.defaultSlotHour * MINUTES_PER_HOUR
        }

    private fun jitterMinutes(installationId: String, jitter: Int): Int {
        if (jitter <= 0) return 0
        val span = jitter * 2 + 1
        return abs(installationId.hashCode().toLong() % span).toInt() - jitter
    }

    private fun normalizeMinuteOfDay(minutes: Int): Int =
        ((minutes % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY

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

        const val MIN_OPENS_FOR_PERSONAL_SLOT = 5
    }
}
