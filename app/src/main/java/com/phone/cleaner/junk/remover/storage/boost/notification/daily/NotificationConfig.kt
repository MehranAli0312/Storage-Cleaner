package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object NotificationConfig {

    const val MASTER_KILL = "notif_master_kill"
    const val SLOT_HOUR_DEFAULT = "notif_slot_hour_default"
    const val DAILY_CAP = "notif_daily_cap"
    const val QUIET_START = "notif_quiet_start"
    const val QUIET_END = "notif_quiet_end"
    const val JITTER_MINUTES = "notif_jitter_minutes"
    const val CANDIDATE_COOLDOWN_DAYS = "notif_candidate_cooldown_days"
    const val GRACE_HOURS = "notif_grace_hours"
    const val HEAVY_STALENESS_DAYS = "notif_heavy_staleness_days"
    const val HEAVY_SCAN_INTERVAL_DAYS = "notif_heavy_scan_interval_days"
    const val SCORE_CAP = "notif_score_cap"
    const val IGNORES_TO_SLOW = "notif_ignores_to_slow"
    const val IGNORES_TO_PAUSE = "notif_ignores_to_pause"
    const val SLOW_SENDS_PER_WEEK = "notif_slow_sends_per_week"
    const val PAUSE_DAYS = "notif_pause_days"
    const val REWARD_RATIO_TARGET = "notif_reward_ratio_target"
    const val WINBACK_DAYS_1 = "notif_winback_days_1"
    const val WINBACK_DAYS_2 = "notif_winback_days_2"
    const val WINBACK_DAYS_3 = "notif_winback_days_3"
    const val PERSONAL_SLOT_LEAD_MINUTES = "notif_personal_slot_lead_minutes"
    const val PERSONAL_SLOT_REFRESH_DAYS = "notif_personal_slot_refresh_days"
    const val CONTEXT_TRIGGER_FREE_PERCENT = "notif_context_trigger_free_percent"
    const val STORAGE_DROP_PERCENT = "notif_storage_drop_percent"
    const val STORAGE_DROP_BOOST = "notif_storage_drop_boost"

    fun thresholdKey(candidateId: String): String = "notif_threshold_$candidateId"

    fun weightKey(candidateId: String): String = "notif_weight_$candidateId"

    fun enabledKey(candidateId: String): String = "notif_enabled_$candidateId"

    val defaults: Map<String, Any> = buildMap {
        put(MASTER_KILL, false)
        put(SLOT_HOUR_DEFAULT, 20L)
        put(DAILY_CAP, 1L)
        put(QUIET_START, 22L)
        put(QUIET_END, 8L)
        put(JITTER_MINUTES, 30L)
        put(CANDIDATE_COOLDOWN_DAYS, 6L)
        put(GRACE_HOURS, 48L)
        put(HEAVY_STALENESS_DAYS, 7L)
        put(HEAVY_SCAN_INTERVAL_DAYS, 7L)
        put(SCORE_CAP, 3.0)
        put(IGNORES_TO_SLOW, 3L)
        put(IGNORES_TO_PAUSE, 5L)
        put(SLOW_SENDS_PER_WEEK, 2L)
        put(PAUSE_DAYS, 14L)
        put(REWARD_RATIO_TARGET, 0.3)
        put(WINBACK_DAYS_1, 7L)
        put(WINBACK_DAYS_2, 21L)
        put(WINBACK_DAYS_3, 60L)
        put(PERSONAL_SLOT_LEAD_MINUTES, 45L)
        put(PERSONAL_SLOT_REFRESH_DAYS, 7L)
        put(CONTEXT_TRIGGER_FREE_PERCENT, 15L)
        put(STORAGE_DROP_PERCENT, 20L)
        put(STORAGE_DROP_BOOST, 1.5)
        NotificationCandidate.entries.forEach { candidate ->
            put(thresholdKey(candidate.id), candidate.defaultThreshold)
            put(weightKey(candidate.id), candidate.defaultWeight)
            put(enabledKey(candidate.id), true)
        }
    }
}

class NotificationSettings private constructor(
    private val remoteConfig: FirebaseRemoteConfig?,
) {

    val masterKill: Boolean get() = boolean(NotificationConfig.MASTER_KILL)
    val defaultSlotHour: Int get() = long(NotificationConfig.SLOT_HOUR_DEFAULT).toInt()
    val dailyCap: Int get() = long(NotificationConfig.DAILY_CAP).toInt()
    val quietStartHour: Int get() = long(NotificationConfig.QUIET_START).toInt()
    val quietEndHour: Int get() = long(NotificationConfig.QUIET_END).toInt()
    val jitterMinutes: Int get() = long(NotificationConfig.JITTER_MINUTES).toInt()
    val candidateCooldownDays: Int get() = long(NotificationConfig.CANDIDATE_COOLDOWN_DAYS).toInt()
    val graceHours: Int get() = long(NotificationConfig.GRACE_HOURS).toInt()
    val heavyStalenessDays: Int get() = long(NotificationConfig.HEAVY_STALENESS_DAYS).toInt()
    val heavyScanIntervalDays: Long get() = long(NotificationConfig.HEAVY_SCAN_INTERVAL_DAYS)
    val scoreCap: Double get() = double(NotificationConfig.SCORE_CAP)
    val ignoresToSlow: Int get() = long(NotificationConfig.IGNORES_TO_SLOW).toInt()
    val ignoresToPause: Int get() = long(NotificationConfig.IGNORES_TO_PAUSE).toInt()
    val slowSendsPerWeek: Int get() = long(NotificationConfig.SLOW_SENDS_PER_WEEK).toInt()
    val pauseDays: Int get() = long(NotificationConfig.PAUSE_DAYS).toInt()
    val rewardRatioTarget: Double get() = double(NotificationConfig.REWARD_RATIO_TARGET)
    val personalSlotLeadMinutes: Int
        get() = long(NotificationConfig.PERSONAL_SLOT_LEAD_MINUTES).toInt()
    val personalSlotRefreshDays: Int
        get() = long(NotificationConfig.PERSONAL_SLOT_REFRESH_DAYS).toInt()
    val contextTriggerFreePercent: Int
        get() = long(NotificationConfig.CONTEXT_TRIGGER_FREE_PERCENT).toInt()
    val storageDropPercent: Int get() = long(NotificationConfig.STORAGE_DROP_PERCENT).toInt()
    val storageDropBoost: Double get() = double(NotificationConfig.STORAGE_DROP_BOOST)

    val winbackDays: List<Int>
        get() = listOf(
            long(NotificationConfig.WINBACK_DAYS_1).toInt(),
            long(NotificationConfig.WINBACK_DAYS_2).toInt(),
            long(NotificationConfig.WINBACK_DAYS_3).toInt(),
        )

    fun threshold(candidate: NotificationCandidate): Double =
        double(NotificationConfig.thresholdKey(candidate.id))
            .takeIf { it > 0.0 }
            ?: candidate.defaultThreshold

    fun isEnabled(candidate: NotificationCandidate): Boolean =
        boolean(NotificationConfig.enabledKey(candidate.id))

    fun weight(candidate: NotificationCandidate): Double =
        double(NotificationConfig.weightKey(candidate.id))
            .takeIf { it > 0.0 }
            ?: candidate.defaultWeight

    private fun boolean(key: String): Boolean =
        remoteConfig?.getBoolean(key) ?: (NotificationConfig.defaults[key] as? Boolean ?: false)

    private fun long(key: String): Long {
        val fallback = when (val default = NotificationConfig.defaults[key]) {
            is Long -> default
            is Double -> default.toLong()
            else -> 0L
        }
        val remote = remoteConfig?.getLong(key) ?: return fallback
        return if (remote == 0L) fallback else remote
    }

    private fun double(key: String): Double {
        val fallback = when (val default = NotificationConfig.defaults[key]) {
            is Double -> default
            is Long -> default.toDouble()
            else -> 0.0
        }
        val remote = remoteConfig?.getDouble(key) ?: return fallback
        return if (remote == 0.0) fallback else remote
    }

    companion object {

        suspend fun resolve(): NotificationSettings {
            val remoteConfig = runCatching {
                Firebase.remoteConfig.also { it.setDefaultsAsync(NotificationConfig.defaults) }
            }.getOrNull() ?: return NotificationSettings(null)

            withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                suspendCancellableCoroutine { continuation ->
                    remoteConfig.fetchAndActivate()
                        .addOnCompleteListener { continuation.resume(Unit) }
                }
            }
            return NotificationSettings(remoteConfig)
        }

        private const val FETCH_TIMEOUT_MS = 8_000L
    }
}
