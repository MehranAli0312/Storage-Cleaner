package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

/** What a single notification actually says, once a candidate and a reading are chosen. */
data class NotificationContent(
    val title: String,
    val body: String,
)

/**
 * Turns a scored candidate into the two lines the user reads.
 *
 * Everything here is a resource lookup with the measured number substituted in — there is
 * no copy path that does not take a number, because a message without one is the kind the
 * user ignores, then mutes, then uninstalls over. Counts go through plurals so a device
 * with exactly one duplicate does not read as broken English.
 */
object NotificationCopy {

    fun forCandidate(context: Context, scored: ScoredCandidate): NotificationContent {
        val reading = scored.reading
        return when (scored.candidate) {
            NotificationCandidate.STORAGE -> NotificationContent(
                title = context.getString(R.string.notif_storage_title, reading.count),
                body = context.getString(R.string.notif_storage_body),
            )

            NotificationCandidate.JUNK -> NotificationContent(
                title = context.getString(
                    R.string.notif_junk_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_junk_body),
            )

            NotificationCandidate.DUPLICATE -> NotificationContent(
                title = context.resources.getQuantityString(
                    R.plurals.notif_duplicate_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_duplicate_body),
            )

            NotificationCandidate.WHATSAPP -> NotificationContent(
                title = context.getString(
                    R.string.notif_whatsapp_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_whatsapp_body),
            )

            NotificationCandidate.UNUSED_APPS -> NotificationContent(
                title = context.resources.getQuantityString(
                    R.plurals.notif_unused_apps_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_unused_apps_body),
            )

            NotificationCandidate.BLOCKED -> NotificationContent(
                title = context.resources.getQuantityString(
                    R.plurals.notif_blocked_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_blocked_body),
            )

            NotificationCandidate.SCREENSHOTS -> NotificationContent(
                title = context.resources.getQuantityString(
                    R.plurals.notif_screenshots_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_screenshots_body),
            )

            NotificationCandidate.COMPRESS -> NotificationContent(
                title = context.getString(
                    R.string.notif_compress_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_compress_body),
            )

            NotificationCandidate.RAM -> NotificationContent(
                title = context.getString(R.string.notif_ram_title, reading.count),
                body = context.getString(R.string.notif_ram_body),
            )

            NotificationCandidate.DATA -> NotificationContent(
                title = context.getString(R.string.notif_data_title, reading.count),
                body = context.getString(R.string.notif_data_body),
            )
        }
    }

    /** Closes the first week on what the user actually got out of it. */
    fun firstWeekSummary(context: Context, freedBytes: Long): NotificationContent =
        NotificationContent(
            title = context.getString(
                R.string.notif_first_week_day7_title,
                freedBytes.formatStorageSize(),
            ),
            body = context.getString(R.string.notif_first_week_day7_body),
        )

    /**
     * The Sunday report. The notification tally is added only when the listener has one to
     * give; on a device without notification access the line is left off rather than shown
     * as zero.
     */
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
    )
}
