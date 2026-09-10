package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation

enum class PostOutcome { POSTED, CONSENT_OFF, PERMISSION_DENIED }

class CleanerNotificationPoster(
    private val context: Context,
    private val appDataStore: AppDataStore,
) {

    suspend fun canPost(): PostOutcome = when {
        !appDataStore.isNotificationsEnabled() -> PostOutcome.CONSENT_OFF
        !hasSystemPermission() -> PostOutcome.PERMISSION_DENIED
        else -> PostOutcome.POSTED
    }

    fun hasSystemPermission(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun post(plan: NotificationPlan): PostOutcome {
        val gate = canPost()
        if (gate != PostOutcome.POSTED) return gate

        CleanerNotificationChannels.ensureCreated(context)

        val notification = NotificationCompat.Builder(context, plan.channelId)
            .setSmallIcon(R.drawable.ic_notification_mark)
            .setColor(ContextCompat.getColor(context, R.color.app_main))
            .setContentTitle(plan.content.title)
            .setContentText(plan.content.body)
            .setCustomContentView(collapsedView(plan))
            .setCustomBigContentView(expandedView(plan))
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(contentIntent(plan))
            .setDeleteIntent(deleteIntent(plan))
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            PostOutcome.POSTED
        }.getOrDefault(PostOutcome.PERMISSION_DENIED)
    }

    private fun collapsedView(plan: NotificationPlan) =
        RemoteViews(context.packageName, R.layout.notification_cleaner).apply {
            setTextViewText(R.id.notif_title, plan.content.title)
            setTextViewText(R.id.notif_body, plan.content.body)
        }

    private fun expandedView(plan: NotificationPlan) =
        RemoteViews(context.packageName, R.layout.notification_cleaner_expanded).apply {
            setTextViewText(R.id.notif_title, plan.content.title)
            setTextViewText(R.id.notif_body, plan.content.body)
            setTextViewText(R.id.notif_cta, plan.content.actionLabel)

            val meter = plan.content.meterPercent
            if (meter == null) {
                setViewVisibility(R.id.notif_meter_row, View.GONE)
            } else {
                setViewVisibility(R.id.notif_meter_row, View.VISIBLE)
                setProgressBar(R.id.notif_meter, METER_MAX, meter, false)
                setTextViewText(R.id.notif_meter_label, plan.content.meterLabel.orEmpty())
            }

            setOnClickPendingIntent(R.id.notif_cta, contentIntent(plan))
        }

    private fun contentIntent(plan: NotificationPlan): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WidgetNavigation.EXTRA_WIDGET_TARGET, plan.route)
            putExtra(EXTRA_CANDIDATE, plan.candidateId)
            putExtra(EXTRA_VALUE, plan.reportedValue)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CONTENT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun deleteIntent(plan: NotificationPlan): PendingIntent {
        val intent = Intent(context, NotificationDismissReceiver::class.java)
            .putExtra(EXTRA_CANDIDATE, plan.candidateId)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_DELETE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {

        const val EXTRA_CANDIDATE = "notif_candidate"
        const val EXTRA_VALUE = "notif_value"

        private const val NOTIFICATION_ID = 4201

        private const val REQUEST_CONTENT = 4202
        private const val REQUEST_DELETE = 4203

        private const val METER_MAX = 100
    }
}
