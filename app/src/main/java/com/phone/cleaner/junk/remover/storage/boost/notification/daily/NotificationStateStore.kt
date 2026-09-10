package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class NotificationStateStore(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
        name = "notification_state",
    )

    private object Keys {
        val LAST_SENT_AT = longPreferencesKey("notif_last_sent_at")
        val LAST_CANDIDATE = stringPreferencesKey("notif_last_candidate")
        val SIGNAL_SNAPSHOT = stringPreferencesKey("signal_snapshot")
        val LAST_HEAVY_SCAN_AT = longPreferencesKey("last_heavy_scan_at")
        val CANDIDATE_LAST_SENT = stringPreferencesKey("candidate_last_sent")
        val CONSECUTIVE_IGNORES = intPreferencesKey("consecutive_ignores")
        val AWAITING_TAP = booleanPreferencesKey("notif_awaiting_tap")
        val BACKOFF_UNTIL = longPreferencesKey("notif_backoff_until")
        val RECENT_SENDS = stringPreferencesKey("notif_recent_sends")
        val LAST_APP_OPEN_AT = longPreferencesKey("last_app_open_at")
        val INSTALLED_AT = longPreferencesKey("installed_at")
        val FIRST_WEEK_STEP = intPreferencesKey("first_week_step")
        val LAST_WEEKLY_REPORT_AT = longPreferencesKey("last_weekly_report_at")
        val LIFETIME_FREED_BYTES = longPreferencesKey("lifetime_freed_bytes")
        val WEEK_START_FREED_BYTES = longPreferencesKey("week_start_freed_bytes")
        val WINBACK_STAGE = intPreferencesKey("winback_stage")
        val WINBACK_EXHAUSTED = booleanPreferencesKey("winback_exhausted")
        val PERSONAL_SLOT_HOUR = intPreferencesKey("personal_slot_hour")
        val PERSONAL_SLOT_COMPUTED_AT = longPreferencesKey("personal_slot_computed_at")
        val FREE_BYTES_EARLIER = longPreferencesKey("notif_free_bytes_earlier")
        val FREE_BYTES_SAMPLED_AT = longPreferencesKey("notif_free_bytes_sampled_at")
        val INSTALLATION_ID = stringPreferencesKey("notif_installation_id")
        val SEEN_ROUTES = stringSetPreferencesKey("notif_seen_routes")
    }

    suspend fun read(): NotificationState {
        val preferences = context.applicationContext.dataStore.data.first()
        return NotificationState(
            lastSentAt = preferences[Keys.LAST_SENT_AT] ?: 0L,
            lastCandidate = preferences[Keys.LAST_CANDIDATE].orEmpty(),
            snapshotJson = preferences[Keys.SIGNAL_SNAPSHOT].orEmpty(),
            lastHeavyScanAt = preferences[Keys.LAST_HEAVY_SCAN_AT] ?: 0L,
            candidateLastSent = preferences[Keys.CANDIDATE_LAST_SENT].orEmpty().toLongMap(),
            consecutiveIgnores = preferences[Keys.CONSECUTIVE_IGNORES] ?: 0,
            awaitingTap = preferences[Keys.AWAITING_TAP] ?: false,
            backoffUntil = preferences[Keys.BACKOFF_UNTIL] ?: 0L,
            recentSends = preferences[Keys.RECENT_SENDS].orEmpty().toRecentSends(),
            lastAppOpenAt = preferences[Keys.LAST_APP_OPEN_AT] ?: 0L,
            installedAt = preferences[Keys.INSTALLED_AT] ?: 0L,
            firstWeekStep = preferences[Keys.FIRST_WEEK_STEP] ?: 0,
            lastWeeklyReportAt = preferences[Keys.LAST_WEEKLY_REPORT_AT] ?: 0L,
            lifetimeFreedBytes = preferences[Keys.LIFETIME_FREED_BYTES] ?: 0L,
            weekStartFreedBytes = preferences[Keys.WEEK_START_FREED_BYTES] ?: 0L,
            winbackStage = preferences[Keys.WINBACK_STAGE] ?: 0,
            winbackExhausted = preferences[Keys.WINBACK_EXHAUSTED] ?: false,
            personalSlotHour = preferences[Keys.PERSONAL_SLOT_HOUR] ?: NO_PERSONAL_SLOT,
            personalSlotComputedAt = preferences[Keys.PERSONAL_SLOT_COMPUTED_AT] ?: 0L,
            freeBytesEarlier = preferences[Keys.FREE_BYTES_EARLIER] ?: 0L,
            freeBytesSampledAt = preferences[Keys.FREE_BYTES_SAMPLED_AT] ?: 0L,
            seenRoutes = preferences[Keys.SEEN_ROUTES].orEmpty(),
        )
    }

    suspend fun recordRouteVisited(route: String) {
        if (route.isEmpty()) return
        context.applicationContext.dataStore.edit { preferences ->
            val seen = preferences[Keys.SEEN_ROUTES].orEmpty()
            if (route !in seen) preferences[Keys.SEEN_ROUTES] = seen + route
        }
    }

    suspend fun installationId(): String {
        val existing = context.applicationContext.dataStore.data.first()[Keys.INSTALLATION_ID]
        if (!existing.isNullOrEmpty()) return existing

        val generated = UUID.randomUUID().toString()
        context.applicationContext.dataStore.edit { it[Keys.INSTALLATION_ID] = generated }
        return generated
    }

    suspend fun ensureInstalledAt(nowMs: Long): Long {
        val existing = context.applicationContext.dataStore.data.first()[Keys.INSTALLED_AT] ?: 0L
        if (existing > 0L) return existing

        context.applicationContext.dataStore.edit { it[Keys.INSTALLED_AT] = nowMs }
        return nowMs
    }

    suspend fun recordAppOpen(nowMs: Long) {
        context.applicationContext.dataStore.edit { it[Keys.LAST_APP_OPEN_AT] = nowMs }
    }

    suspend fun recordSnapshot(json: String, heavyScanAt: Long?) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.SIGNAL_SNAPSHOT] = json
            if (heavyScanAt != null) preferences[Keys.LAST_HEAVY_SCAN_AT] = heavyScanAt
        }
    }

    suspend fun recordSent(
        candidateId: String,
        nowMs: Long,
        isReward: Boolean,
        recentSends: List<RecentSend>,
        candidateLastSent: Map<String, Long>,
    ) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.LAST_SENT_AT] = nowMs
            preferences[Keys.LAST_CANDIDATE] = candidateId
            preferences[Keys.AWAITING_TAP] = true
            preferences[Keys.CANDIDATE_LAST_SENT] = candidateLastSent.toJson()
            preferences[Keys.RECENT_SENDS] =
                (recentSends + RecentSend(candidateId, nowMs, isReward))
                    .takeLast(RECENT_SEND_HISTORY)
                    .toJson()
        }
    }

    suspend fun recordTap() {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.CONSECUTIVE_IGNORES] = 0
            preferences[Keys.AWAITING_TAP] = false
            preferences[Keys.BACKOFF_UNTIL] = 0L
        }
    }

    suspend fun recordIgnore(ignores: Int, backoffUntil: Long) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.CONSECUTIVE_IGNORES] = ignores
            preferences[Keys.AWAITING_TAP] = false
            preferences[Keys.BACKOFF_UNTIL] = backoffUntil
        }
    }

    suspend fun recordFirstWeekStep(step: Int) {
        context.applicationContext.dataStore.edit { it[Keys.FIRST_WEEK_STEP] = step }
    }

    suspend fun recordWeeklyReport(nowMs: Long, lifetimeFreedBytes: Long) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.LAST_WEEKLY_REPORT_AT] = nowMs
            preferences[Keys.WEEK_START_FREED_BYTES] = lifetimeFreedBytes
        }
    }

    suspend fun recordWinbackStage(stage: Int, exhausted: Boolean) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.WINBACK_STAGE] = stage
            preferences[Keys.WINBACK_EXHAUSTED] = exhausted
        }
    }

    suspend fun recordPersonalSlot(hour: Int, computedAt: Long) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.PERSONAL_SLOT_HOUR] = hour
            preferences[Keys.PERSONAL_SLOT_COMPUTED_AT] = computedAt
        }
    }

    suspend fun recordFreeBytesSample(freeBytes: Long, atMs: Long) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.FREE_BYTES_EARLIER] = freeBytes
            preferences[Keys.FREE_BYTES_SAMPLED_AT] = atMs
        }
    }

    @VisibleForTesting
    suspend fun prepareForTesting(installedAtMs: Long, firstWeekStep: Int) {
        context.applicationContext.dataStore.edit { preferences ->
            preferences[Keys.INSTALLED_AT] = installedAtMs
            preferences[Keys.FIRST_WEEK_STEP] = firstWeekStep
            preferences[Keys.LAST_SENT_AT] = 0L
            preferences[Keys.RECENT_SENDS] = ""
            preferences[Keys.CANDIDATE_LAST_SENT] = ""
            preferences[Keys.LAST_APP_OPEN_AT] = 0L
            preferences[Keys.CONSECUTIVE_IGNORES] = 0
            preferences[Keys.AWAITING_TAP] = false
            preferences[Keys.BACKOFF_UNTIL] = 0L
            preferences[Keys.WINBACK_STAGE] = 0
            preferences[Keys.WINBACK_EXHAUSTED] = false
        }
    }

    suspend fun addFreedBytes(bytes: Long) {
        if (bytes <= 0L) return
        context.applicationContext.dataStore.edit { preferences ->
            val current = preferences[Keys.LIFETIME_FREED_BYTES] ?: 0L
            preferences[Keys.LIFETIME_FREED_BYTES] = current + bytes
        }
    }

    private fun Map<String, Long>.toJson(): String {
        val json = JSONObject()
        forEach { (candidateId, atMs) -> json.put(candidateId, atMs) }
        return json.toString()
    }

    private fun String.toLongMap(): Map<String, Long> = runCatching {
        if (isEmpty()) return emptyMap()
        val json = JSONObject(this)
        json.keys().asSequence().associateWith { key -> json.optLong(key) }
    }.getOrDefault(emptyMap())

    private fun List<RecentSend>.toJson(): String {
        val array = JSONArray()
        forEach { send ->
            array.put(
                JSONObject()
                    .put("candidate", send.candidateId)
                    .put("atMs", send.atMs)
                    .put("reward", send.isReward),
            )
        }
        return array.toString()
    }

    private fun String.toRecentSends(): List<RecentSend> = runCatching {
        if (isEmpty()) return emptyList()
        val array = JSONArray(this)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            RecentSend(
                candidateId = item.optString("candidate"),
                atMs = item.optLong("atMs"),
                isReward = item.optBoolean("reward"),
            )
        }
    }.getOrDefault(emptyList())

    companion object {

        const val NO_PERSONAL_SLOT = -1

        private const val RECENT_SEND_HISTORY = 10
    }
}

data class RecentSend(
    val candidateId: String,
    val atMs: Long,
    val isReward: Boolean,
)

data class NotificationState(
    val lastSentAt: Long,
    val lastCandidate: String,
    val snapshotJson: String,
    val lastHeavyScanAt: Long,
    val candidateLastSent: Map<String, Long>,
    val consecutiveIgnores: Int,
    val awaitingTap: Boolean,
    val backoffUntil: Long,
    val recentSends: List<RecentSend>,
    val lastAppOpenAt: Long,
    val installedAt: Long,
    val firstWeekStep: Int,
    val lastWeeklyReportAt: Long,
    val lifetimeFreedBytes: Long,
    val weekStartFreedBytes: Long,
    val winbackStage: Int,
    val winbackExhausted: Boolean,
    val personalSlotHour: Int,
    val personalSlotComputedAt: Long,
    val freeBytesEarlier: Long,
    val freeBytesSampledAt: Long,
    val seenRoutes: Set<String>,
)
