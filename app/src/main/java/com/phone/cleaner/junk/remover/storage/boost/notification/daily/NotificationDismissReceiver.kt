package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * A swipe-away.
 *
 * Worth its own receiver because a dismissal is not the same as an ignore: the user saw it
 * and decided against it, which is a stronger signal than a notification that sat unread
 * until it aged out. Both feed the same ladder, but only one of them is measurable, and the
 * per-candidate dismissal rate is what tells a retire decision from a rewrite.
 */
class NotificationDismissReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val candidateId = intent.getStringExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        if (candidateId.isNullOrEmpty()) return
        NotificationAnalytics.dismissed(candidateId)
    }
}
