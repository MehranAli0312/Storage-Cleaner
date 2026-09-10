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

class AppUsageNotificationListenerService : NotificationListenerService() {

    private val notificationCountStore: NotificationCountStore by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

    private fun isCandidate(notification: StatusBarNotification): Boolean {
        if (notification.packageName == packageName) return false
        if (!notification.isClearable) return false
        return true
    }

    private fun isCountable(notification: StatusBarNotification): Boolean {
        val flags = notification.notification.flags
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0) return false

        val lastPostTime = countedPostTimes[notification.key]
        if (lastPostTime == notification.postTime) return false

        countedPostTimes[notification.key] = notification.postTime
        return true
    }

    private companion object {

        const val COUNTED_KEY_MEMORY = 200
    }
}
