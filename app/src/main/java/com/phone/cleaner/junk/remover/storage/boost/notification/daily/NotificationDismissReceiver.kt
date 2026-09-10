package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationDismissReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val candidateId = intent.getStringExtra(CleanerNotificationPoster.EXTRA_CANDIDATE)
        if (candidateId.isNullOrEmpty()) return
        NotificationAnalytics.dismissed(candidateId)
    }
}
