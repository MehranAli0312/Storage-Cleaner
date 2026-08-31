package com.phone.cleaner.junk.remover.storage.boost.data.local.notification

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOUR_MS
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * How many notifications each app has posted, by day and hour.
 *
 * The platform will not tell an ordinary app how many notifications another app posted —
 * `UsageStatsManager` withholds notification events from anything that is not the system —
 * so the only honest source is the listener this app already runs. The tally therefore
 * starts on the day notification access is granted and grows from there; nothing before
 * that is back-filled or estimated, and a day with no record reads as no record rather
 * than as zero notifications.
 *
 * Only counts are kept, never any notification content.
 */
class NotificationCountStore(
    private val context: Context,
) {

    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val file: File by lazy { File(context.filesDir, FILE_NAME) }

    /** dayStartMs -> packageName -> one count per hour of that day. */
    private val counts = mutableMapOf<Long, MutableMap<String, MutableList<Int>>>()

    private var isLoaded = false

    /** Coalesces the bursts of writes a busy notification shade would otherwise cause. */
    private var writeJob: Job? = null

    /**
     * Reads the file into memory once. Callers may invoke this freely: after the first
     * read the in-memory tally is the source of truth, and re-reading would risk dropping
     * a count that has not been flushed yet.
     */
    suspend fun load() {
        mutex.withLock { ensureLoaded() }
    }

    /** Records one notification posted by [packageName] at [atMs]. */
    suspend fun record(packageName: String, atMs: Long) {
        if (packageName.isBlank() || atMs <= 0L) return

        val dayStartMs = UsageDayFactory.dayContaining(atMs).startMs
        val hour = ((atMs - dayStartMs) / HOUR_MS).toInt()
        if (hour !in 0 until HOURS_PER_DAY) return

        mutex.withLock {
            ensureLoaded()

            val day = counts.getOrPut(dayStartMs) { mutableMapOf() }
            val hourly = day.getOrPut(packageName) { MutableList(HOURS_PER_DAY) { 0 } }
            hourly[hour] = hourly[hour] + 1

            pruneOldDays()
            scheduleWrite()
        }
    }

    /**
     * One count per hour for every app that posted on [dayStartMs].
     *
     * An app that posted nothing is absent rather than present with zeros, so callers can
     * tell "posted nothing" apart from "was never seen".
     */
    suspend fun hourlyCounts(dayStartMs: Long): Map<String, List<Int>> = mutex.withLock {
        ensureLoaded()
        counts[dayStartMs].orEmpty().mapValues { (_, hourly) -> hourly.toList() }
    }

    /** Total posted by each app on [dayStartMs]. */
    suspend fun totals(dayStartMs: Long): Map<String, Int> =
        hourlyCounts(dayStartMs).mapValues { (_, hourly) -> hourly.sum() }

    private suspend fun ensureLoaded() {
        if (isLoaded) return
        readFile().forEach { day ->
            counts[day.dayStartMs] = day.packages
                .mapValues { (_, hourly) -> hourly.padToDay() }
                .toMutableMap()
        }
        isLoaded = true
    }

    /**
     * Drops days the screens can no longer reach.
     *
     * The whole tally is rewritten on every flush, so its size is what makes the writes
     * cheap or expensive; [RETENTION_DAYS] is the window the day picker realistically
     * walks back through.
     */
    private fun pruneOldDays() {
        if (counts.size <= RETENTION_DAYS) return
        counts.keys
            .sortedDescending()
            .drop(RETENTION_DAYS)
            .forEach { dayStartMs -> counts.remove(dayStartMs) }
    }

    /**
     * A burst of notifications costs one write rather than one per notification.
     *
     * The tally is read again after the delay, so the file is written from what has
     * accumulated by then instead of from what was there when the write was scheduled.
     */
    private fun scheduleWrite() {
        if (writeJob?.isActive == true) return

        writeJob = scope.launch {
            delay(WRITE_DELAY_MS)
            writeFile(mutex.withLock { counts.toStoredDays() })
        }
    }

    private suspend fun readFile(): List<StoredDay> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists()) return@runCatching emptyList()
            val array = JSONArray(file.readText())
            (0 until array.length()).map { index ->
                val day = array.getJSONObject(index)
                val packagesJson = day.optJSONObject("packages") ?: JSONObject()
                val packages = packagesJson.keys().asSequence().associate { packageName ->
                    val hours = packagesJson.getJSONArray(packageName)
                    packageName to List(hours.length()) { hour -> hours.optInt(hour, 0) }
                }
                StoredDay(dayStartMs = day.optLong("dayStartMs"), packages = packages)
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Writes through a temporary file. The listener service can be killed at any moment,
     * and replacing the file only once it is fully written means an interrupted write
     * loses the newest counts rather than every count.
     */
    private suspend fun writeFile(days: List<StoredDay>) {
        withContext(Dispatchers.IO) {
            runCatching {
                val array = JSONArray()
                days.forEach { day ->
                    val packagesJson = JSONObject()
                    day.packages.forEach { (packageName, hourly) ->
                        packagesJson.put(packageName, JSONArray(hourly))
                    }
                    array.put(
                        JSONObject()
                            .put("dayStartMs", day.dayStartMs)
                            .put("packages", packagesJson),
                    )
                }
                val temporary = File(file.parentFile, "$FILE_NAME.tmp")
                temporary.writeText(array.toString())
                if (!temporary.renameTo(file)) {
                    file.writeText(temporary.readText())
                    temporary.delete()
                }
            }
        }
    }

    private fun Map<Long, Map<String, List<Int>>>.toStoredDays(): List<StoredDay> =
        map { (dayStartMs, packages) ->
            StoredDay(dayStartMs = dayStartMs, packages = packages.mapValues { it.value.toList() })
        }

    /** Guards against a hand-edited or truncated file producing a short-hour day. */
    private fun List<Int>.padToDay(): MutableList<Int> =
        MutableList(HOURS_PER_DAY) { hour -> getOrElse(hour) { 0 } }

    private data class StoredDay(
        val dayStartMs: Long,
        val packages: Map<String, List<Int>>,
    )

    private companion object {

        const val FILE_NAME = "notification_counts.json"

        /** How far back the day picker can still show a measured figure. */
        const val RETENTION_DAYS = 30

        const val WRITE_DELAY_MS = 3_000L
    }
}
