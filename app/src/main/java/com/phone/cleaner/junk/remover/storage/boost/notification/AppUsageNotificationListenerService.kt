package com.phone.cleaner.junk.remover.storage.boost.notification

import android.app.Notification
import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.phone.cleaner.junk.remover.storage.boost.data.local.notification.NotificationCountStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Tallies every notification that arrives so App Usage can report how many each app posted.
 *
 * A notification is left completely alone — not stored, not touched, and never read for
 * its content. The count in [NotificationCountStore] is a number and nothing else.
 */
class AppUsageNotificationListenerService : NotificationListenerService() {

    private val notificationCountStore: NotificationCountStore by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * The last posting time seen for each notification key, so an app updating one in
     * place is not counted again. Only ever touched from [onNotificationPosted], which the
     * platform always calls on the main thread, so it needs no synchronisation.
     */
    private val countedPostTimes = object : LinkedHashMap<String, Long>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>): Boolean =
            size > COUNTED_KEY_MEMORY
    }

    override fun onCreate() {
        super.onCreate()
        scope.launch { notificationCountStore.load() }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /**
     * Asks the platform to bind the listener again after it has been dropped.
     *
     * Aggressive battery management on several OEM builds unbinds notification listeners,
     * and nothing rebinds them on its own. The user's grant survives, so asking to rebind
     * is enough.
     */
    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationListenerService.requestRebind(
            ComponentName(this, AppUsageNotificationListenerService::class.java),
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (!isCandidate(notification)) return
        if (!isCountable(notification)) return

        scope.launch {
            notificationCountStore.record(notification.packageName, notification.postTime)
        }
    }

    /**
     * Whether this posting is worth looking at.
     *
     * Ongoing notifications are skipped because a media player re-posting its controls
     * every few seconds is one notification, not hundreds.
     */
    private fun isCandidate(notification: StatusBarNotification): Boolean {
        if (notification.packageName == packageName) return false
        if (!notification.isClearable) return false
        return true
    }

    /**
     * Whether this posting is a new notification rather than a repeat.
     *
     * The platform delivers the same notification to a listener more than once, and apps
     * update one in place while keeping its key. A group summary is skipped as well: it
     * stands for the notifications underneath it, which are counted on their own.
     */
    private fun isCountable(notification: StatusBarNotification): Boolean {
        val flags = notification.notification.flags
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0) return false

        val lastPostTime = countedPostTimes[notification.key]
        if (lastPostTime == notification.postTime) return false

        countedPostTimes[notification.key] = notification.postTime
        return true
    }

    private companion object {

        /** Enough keys to cover a shade's worth of live notifications several times over. */
        const val COUNTED_KEY_MEMORY = 200
    }
}
