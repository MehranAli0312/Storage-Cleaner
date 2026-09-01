package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * What happens after a tap, and whether it led anywhere.
 *
 * Two things are being answered here and they are not the same question. A tap resets the
 * ignore ladder — the user is still listening. A clean that follows within a day is the
 * only evidence the message was worth sending, and it is what `notif_led_to_clean` reports.
 * Click-through on its own flatters a candidate that opens a screen and disappoints; this
 * is the measure that does not.
 *
 * The attribution is deliberately narrow: one candidate, the most recent tap, inside a
 * single day. Anything wider starts crediting the notification for cleans the user was
 * going to do anyway.
 */
object NotificationTapTracker : KoinComponent {

    private val stateStore: NotificationStateStore by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastTappedCandidateId: String? = null
    private var lastTappedAtMs: Long = 0L

    /**
     * Reads the extras a notification tap carries into the activity.
     *
     * Returns whether this intent was one; the caller still routes it through the ordinary
     * deep-link path, so nothing here decides where the user lands.
     */
    fun onActivityIntent(intent: Intent?): Boolean {
        val candidateId = intent?.getStringExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        if (candidateId.isNullOrEmpty()) return false

        val value = intent.getStringExtra(CleanerNotificationPoster.EXTRA_VALUE).orEmpty()
        lastTappedCandidateId = candidateId
        lastTappedAtMs = System.currentTimeMillis()

        NotificationAnalytics.tapped(candidateId, value)
        scope.launch { stateStore.recordTap() }

        // The extras are cleared so a configuration change or a return to the activity does
        // not report the same tap twice.
        intent.removeExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        intent.removeExtra(CleanerNotificationPoster.EXTRA_VALUE)
        return true
    }

    /**
     * A finished clean, wherever in the app it happened.
     *
     * The freed total is added to the lifetime figure unconditionally — the weekly report
     * is about what the user freed, not about what a notification talked them into — and
     * attributed to a candidate only when a tap is recent enough to have caused it.
     */
    fun onCleanCompleted(freedBytes: Long) {
        if (freedBytes <= 0L) return

        scope.launch { stateStore.addFreedBytes(freedBytes) }

        val candidateId = lastTappedCandidateId ?: return
        val sinceTap = System.currentTimeMillis() - lastTappedAtMs
        if (sinceTap > NotificationAnalytics.ATTRIBUTION_WINDOW_MS) return

        NotificationAnalytics.ledToClean(candidateId, freedBytes)
        lastTappedCandidateId = null
    }
}
