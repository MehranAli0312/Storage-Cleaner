package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

/** What a single notification actually says, once a candidate and a reading are chosen. */
data class NotificationContent(
    val title: String,
    val body: String,
    /** The verb on the button, matched to what the screen it opens actually does. */
    val actionLabel: String,
    /**
     * The meter's fill and its label, or null for a reading a bar cannot express.
     *
     * A percentage has a full to be a fraction of; a gigabyte count and a photo tally do
     * not, and a bar drawn for those would be a shape the user reads a meaning into that
     * is not there. Those candidates get no meter rather than an invented one.
     */
    val meterPercent: Int? = null,
    val meterLabel: String? = null,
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

        // Every branch below differs only in its two lines; the button and the meter are
        // the same derivation from the candidate each time, so they are filled in here
        // rather than repeated ten times and eventually diverging in one of them.
        fun text(title: String, body: String) = NotificationContent(
            title = title,
            body = body,
            actionLabel = context.getString(scored.candidate.actionLabel()),
            meterPercent = scored.candidate.meterPercent(reading),
            meterLabel = scored.candidate.meterLabel(context, reading),
        )
        return when (scored.candidate) {
            NotificationCandidate.STORAGE -> text(
                title = context.getString(R.string.notif_storage_title, reading.count),
                body = context.getString(R.string.notif_storage_body),
            )

            NotificationCandidate.JUNK -> text(
                title = context.getString(
                    R.string.notif_junk_title,
                    reading.bytes.formatStorageSize(),
                ),
                body = context.getString(R.string.notif_junk_body),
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

            NotificationCandidate.UNUSED_APPS -> text(
                title = context.resources.getQuantityString(
                    R.plurals.notif_unused_apps_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_unused_apps_body),
            )

            NotificationCandidate.BLOCKED -> text(
                title = context.resources.getQuantityString(
                    R.plurals.notif_blocked_title,
                    reading.count,
                    reading.count,
                ),
                body = context.getString(R.string.notif_blocked_body),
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

            NotificationCandidate.RAM -> text(
                title = context.getString(R.string.notif_ram_title, reading.count),
                body = context.getString(R.string.notif_ram_body),
            )

            NotificationCandidate.DATA -> text(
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
            actionLabel = context.getString(R.string.notif_action_view),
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
        actionLabel = context.getString(R.string.notif_action_view),
    )
}

/**
 * The verb on the button, per candidate.
 *
 * Three labels rather than ten. "Clean now" over a data-usage screen would promise
 * something that screen cannot do, and a button that lies about where it goes is worse
 * than a generic one — but past that distinction, finer wording buys nothing a user
 * notices and costs a translation in every locale.
 */
private fun NotificationCandidate.actionLabel(): Int = when (this) {
    NotificationCandidate.RAM -> R.string.notif_action_boost
    NotificationCandidate.DATA, NotificationCandidate.BLOCKED -> R.string.notif_action_view
    else -> R.string.notif_action_clean
}

/**
 * How full the meter sits, or null for a candidate that should not have one.
 *
 * Storage is the one that inverts: the reading is what is *free* and the bar shows what is
 * *used*, because a bar that empties as the problem grows reads backwards.
 */
private fun NotificationCandidate.meterPercent(reading: SignalReading): Int? = when (this) {
    NotificationCandidate.STORAGE -> (100 - reading.count).coerceIn(0, 100)
    NotificationCandidate.RAM, NotificationCandidate.DATA -> reading.count.coerceIn(0, 100)
    else -> null
}

/** The figure printed beside the meter, in the sense the user thinks in. */
private fun NotificationCandidate.meterLabel(context: Context, reading: SignalReading): String? =
    when (this) {
        NotificationCandidate.STORAGE ->
            context.getString(R.string.notif_meter_free, reading.count.coerceIn(0, 100))

        NotificationCandidate.RAM, NotificationCandidate.DATA ->
            context.getString(R.string.notif_meter_used, reading.count.coerceIn(0, 100))

        else -> null
    }
