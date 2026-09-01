package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.getSystemService
import com.phone.cleaner.junk.remover.storage.boost.R

/**
 * The three channels the app posts on.
 *
 * They are separate so that a user who is tired of one kind of message can silence that
 * kind instead of silencing the app — the difference between losing a channel and losing
 * the install. Importance is set per channel and never raised: only the storage alert is
 * allowed to make a sound, and even that one is DEFAULT rather than HIGH, because nothing
 * this app has to say is urgent enough to interrupt what the user is doing.
 *
 * Channels exist from API 26; on 24 and 25 the ids are still passed to the builder and the
 * platform ignores them.
 */
object CleanerNotificationChannels {

    const val STORAGE_ALERTS = "storage_alerts"
    const val WEEKLY_REPORT = "weekly_report"
    const val TIPS = "tips"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService<NotificationManager>() ?: return
        manager.createNotificationChannels(
            listOf(
                channel(
                    context = context,
                    id = STORAGE_ALERTS,
                    nameRes = R.string.notif_channel_storage,
                    descriptionRes = R.string.notif_channel_storage_desc,
                    importance = NotificationManager.IMPORTANCE_DEFAULT,
                ),
                channel(
                    context = context,
                    id = WEEKLY_REPORT,
                    nameRes = R.string.notif_channel_weekly,
                    descriptionRes = R.string.notif_channel_weekly_desc,
                    importance = NotificationManager.IMPORTANCE_LOW,
                ),
                channel(
                    context = context,
                    id = TIPS,
                    nameRes = R.string.notif_channel_tips,
                    descriptionRes = R.string.notif_channel_tips_desc,
                    importance = NotificationManager.IMPORTANCE_LOW,
                ),
            ),
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun channel(
        context: Context,
        id: String,
        nameRes: Int,
        descriptionRes: Int,
        importance: Int,
    ): NotificationChannel = NotificationChannel(id, context.getString(nameRes), importance).apply {
        description = context.getString(descriptionRes)
    }
}
