package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import java.util.concurrent.TimeUnit

/**
 * The seven events this system is measured on.
 *
 * The ones that matter are not the flattering ones. A notification that goes out is easy to
 * count; what has to be answerable in production is why the ones that did not go out did
 * not, and whether a tap led to anything. `days_since_install` rides along on every shown
 * event so a candidate's effect can be read against how long the user has had the app,
 * rather than as one undifferentiated rate.
 */
object NotificationAnalytics {

    private const val EVENT_SCHEDULED = "notif_scheduled"
    private const val EVENT_SHOWN = "notif_shown"
    private const val EVENT_TAPPED = "notif_tapped"
    private const val EVENT_DISMISSED = "notif_dismissed"
    private const val EVENT_SKIPPED = "notif_skipped"
    private const val EVENT_SUPPRESSED = "notif_suppressed"
    private const val EVENT_LED_TO_CLEAN = "notif_led_to_clean"

    private const val PARAM_CANDIDATE = "candidate"
    private const val PARAM_VALUE = "value"
    private const val PARAM_SLOT_HOUR = "slot_hour"
    private const val PARAM_DAYS_SINCE_INSTALL = "days_since_install"
    private const val PARAM_REASON = "reason"
    private const val PARAM_FREED_BYTES = "freed_bytes"

    fun scheduled(slotHour: Int) {
        log(EVENT_SCHEDULED) { putInt(PARAM_SLOT_HOUR, slotHour) }
    }

    fun shown(plan: NotificationPlan, slotHour: Int, daysSinceInstall: Int) {
        log(EVENT_SHOWN) {
            putString(PARAM_CANDIDATE, plan.candidateId)
            putString(PARAM_VALUE, plan.reportedValue)
            putInt(PARAM_SLOT_HOUR, slotHour)
            putInt(PARAM_DAYS_SINCE_INSTALL, daysSinceInstall)
        }
    }

    fun tapped(candidateId: String, value: String) {
        log(EVENT_TAPPED) {
            putString(PARAM_CANDIDATE, candidateId)
            putString(PARAM_VALUE, value)
        }
    }

    fun dismissed(candidateId: String) {
        log(EVENT_DISMISSED) { putString(PARAM_CANDIDATE, candidateId) }
    }

    /**
     * Nothing crossed a threshold — reported apart from the fatigue rules because it means
     * something different. Suppression is the system choosing to stay quiet about a real
     * problem; a skip means there was no problem to report.
     */
    fun skipped() {
        log(EVENT_SKIPPED) { putString(PARAM_REASON, SuppressionReason.NO_SIGNAL.value) }
    }

    fun suppressed(reason: SuppressionReason) {
        log(EVENT_SUPPRESSED) { putString(PARAM_REASON, reason.value) }
    }

    /**
     * A clean that finished within a day of a tap.
     *
     * This is the only event that says the notification was worth sending, which is why it
     * is attributed to the candidate rather than logged as a bare clean.
     */
    fun ledToClean(candidateId: String, freedBytes: Long) {
        log(EVENT_LED_TO_CLEAN) {
            putString(PARAM_CANDIDATE, candidateId)
            putLong(PARAM_FREED_BYTES, freedBytes)
        }
    }

    /** How long after a tap a clean still counts as having come from the notification. */
    val ATTRIBUTION_WINDOW_MS: Long = TimeUnit.DAYS.toMillis(1)

    /**
     * Analytics must never be the thing that fails a run. A device without Play Services,
     * or one where Firebase never initialised, logs nothing and continues.
     */
    private inline fun log(event: String, params: Bundle.() -> Unit) {
        runCatching { Firebase.analytics.logEvent(event, Bundle().apply(params)) }
    }
}
