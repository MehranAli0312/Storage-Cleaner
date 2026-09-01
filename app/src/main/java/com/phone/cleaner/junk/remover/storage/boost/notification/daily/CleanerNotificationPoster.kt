package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation

/** What a post attempt was allowed to do, so the caller can log the reason it did not. */
enum class PostOutcome { POSTED, CONSENT_OFF, PERMISSION_DENIED }

/**
 * The one place a notification leaves this app.
 *
 * Both gates are checked here rather than at each call site: the user's own switch and the
 * system permission. Checking them anywhere else means a future caller that forgets one,
 * and the whole premise of a cleaner app is that it does not become the noise.
 *
 * A tap always lands on the feature screen the message is about — never the dashboard —
 * by handing the route to the same [WidgetNavigation] the home-screen widget uses.
 */
class CleanerNotificationPoster(
    private val context: Context,
    private val appDataStore: AppDataStore,
) {

    /**
     * True only when both the switch in Settings and the system permission allow it.
     *
     * The scheduler reads this before enqueueing anything, so a device that has revoked
     * notifications stops doing background work as well as stops posting.
     */
    suspend fun canPost(): PostOutcome = when {
        !appDataStore.isNotificationsEnabled() -> PostOutcome.CONSENT_OFF
        !hasSystemPermission() -> PostOutcome.PERMISSION_DENIED
        else -> PostOutcome.POSTED
    }

    /**
     * Whether the platform would let a notification through, ignoring the user's own switch.
     *
     * Two separate facts, and both have to hold. `areNotificationsEnabled` reports the
     * toggle in the system's app-info screen, which the user can turn off at any time and
     * which exists on every version. The runtime grant is the Android 13 dialog, and it is
     * *denied on a fresh install* — so a device can have consent recorded as on and still
     * be unable to post a thing.
     *
     * Kept non-suspending so the Settings switch can be built from it during composition
     * rather than flickering into the right position a frame later.
     */
    fun hasSystemPermission(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Both gates are checked in `canPost` immediately above, and the notify call is wrapped
    // for the window between the two; lint cannot follow either, so it is told here.
    @SuppressLint("MissingPermission")
    suspend fun post(plan: NotificationPlan): PostOutcome {
        val gate = canPost()
        if (gate != PostOutcome.POSTED) return gate

        CleanerNotificationChannels.ensureCreated(context)

        val notification = NotificationCompat.Builder(context, plan.channelId)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(plan.content.title)
            .setContentText(plan.content.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(plan.content.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(contentIntent(plan))
            .setDeleteIntent(deleteIntent(plan))
            .build()

        // Between `canPost` and here the user can revoke the permission; the platform then
        // throws rather than returning, and a thrown post must not fail the whole run.
        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            PostOutcome.POSTED
        }.getOrDefault(PostOutcome.PERMISSION_DENIED)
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

        /**
         * One id for the whole system: at most one of these is on screen at a time, so a
         * new one replaces yesterday's rather than stacking beside it.
         */
        private const val NOTIFICATION_ID = 4201

        private const val REQUEST_CONTENT = 4202
        private const val REQUEST_DELETE = 4203
    }
}
