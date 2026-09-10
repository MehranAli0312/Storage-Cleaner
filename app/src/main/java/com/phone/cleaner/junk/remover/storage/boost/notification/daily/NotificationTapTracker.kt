package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object NotificationTapTracker : KoinComponent {

    private val stateStore: NotificationStateStore by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastTappedCandidateId: String? = null
    private var lastTappedAtMs: Long = 0L

    fun onActivityIntent(intent: Intent?): Boolean {
        val candidateId = intent?.getStringExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        if (candidateId.isNullOrEmpty()) return false

        val value = intent.getStringExtra(CleanerNotificationPoster.EXTRA_VALUE).orEmpty()
        lastTappedCandidateId = candidateId
        lastTappedAtMs = System.currentTimeMillis()

        NotificationAnalytics.tapped(candidateId, value)
        scope.launch { stateStore.recordTap() }

        intent.removeExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        intent.removeExtra(CleanerNotificationPoster.EXTRA_VALUE)
        return true
    }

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
