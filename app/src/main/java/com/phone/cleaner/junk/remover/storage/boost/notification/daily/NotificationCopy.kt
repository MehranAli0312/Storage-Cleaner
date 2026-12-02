package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

data class NotificationContent(
    val title: String,
    val body: String,
    val actionLabel: String,
    val meterPercent: Int? = null,
    val meterLabel: String? = null,
)

object NotificationCopy {

    fun forCandidate(context: Context, scored: ScoredCandidate): NotificationContent {
        val reading = scored.reading

        fun text(title: String, body: String) = NotificationContent(
            title = title,
            body = body,
            actionLabel = context.getString(R.string.notif_action_clean),
            meterPercent = scored.candidate.meterPercent(reading),
            meterLabel = scored.candidate.meterLabel(context, reading),
        )
        return when (scored.candidate) {
            NotificationCandidate.STORAGE -> text(
                title = context.getString(R.string.notif_storage_title, reading.count),
                body = context.getString(R.string.notif_storage_body),
            )

            NotificationCandidate.DUPLICATE -> text(
                title = context.resources.getQuantityString(
                    R.plurals.notif_duplicate_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_duplicate_body),
            )

            NotificationCandidate.WHATSAPP -> text(
                title = context.getString(
                    R.string.notif_whatsapp_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_whatsapp_body),
            )

            NotificationCandidate.SCREENSHOTS -> text(
                title = context.resources.getQuantityString(
                    R.plurals.notif_screenshots_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_screenshots_body),
            )

            NotificationCandidate.COMPRESS -> text(
                title = context.getString(
                    R.string.notif_compress_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_compress_body),
            )

        }
    }

    fun firstWeekSummary(context: Context, freedBytes: Long): NotificationContent =
        NotificationContent(
            title = context.getString(
                R.string.notif_first_week_day7_title,
                freedBytes.formatStorageSize(),
            ),
            body = context.getString(R.string.notif_first_week_day7_body),
            actionLabel = context.getString(R.string.notif_action_view),
        )

    fun weeklyReport(
        context: Context,
        freedBytes: Long,
        notificationsThisWeek: Int?,
    ): NotificationContent = NotificationContent(
        title = context.getString(
            R.string.notif_weekly_report_title,
            freedBytes.formatStorageSize(),
        ),
        body = if (notificationsThisWeek != null && notificationsThisWeek > 0) {
            context.resources.getQuantityString(
                R.plurals.notif_weekly_report_body_with_notifications,
                notificationsThisWeek,
                notificationsThisWeek,
            )
        } else {
            context.getString(R.string.notif_weekly_report_body)
        },
        actionLabel = context.getString(R.string.notif_action_view),
    )
}

private fun NotificationCandidate.meterPercent(reading: SignalReading): Int? = when (this) {
    NotificationCandidate.STORAGE -> (100 - reading.count).coerceIn(0, 100)
    else -> null
}

private fun NotificationCandidate.meterLabel(context: Context, reading: SignalReading): String? =
    when (this) {
        NotificationCandidate.STORAGE ->
            context.getString(R.string.notif_meter_free, reading.count.coerceIn(0, 100))

        else -> null
    }
