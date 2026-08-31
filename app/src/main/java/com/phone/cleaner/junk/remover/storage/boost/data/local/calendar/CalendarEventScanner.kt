package com.phone.cleaner.junk.remover.storage.boost.data.local.calendar

import android.content.Context
import android.provider.CalendarContract
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalendarEventScanner(
    private val context: Context,
) {

    /**
     * Every event the user put on the device themselves, newest first.
     *
     * This reads the event table rather than the instance table on purpose: a repeating
     * event is one row the user can delete, not the hundreds of occurrences it expands to.
     *
     * Subscribed feeds — public holidays, "Birthdays", other special-day calendars — are
     * left out: those calendars are read-only, so their rows are not the user's to clean,
     * and a cleaner listing "Eid al-Fitr" next to the user's own reminders reads as noise.
     */
    suspend fun scanEvents(): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val events = mutableListOf<CalendarEvent>()

        runCatching {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                PROJECTION,
                // Rows the provider has already tombstoned are not the user's to delete
                // again, and a calendar the user cannot write to (holiday and birthday
                // feeds report CAL_ACCESS_READ) never holds a manually added event.
                "${CalendarContract.Events.DELETED} = 0 AND " +
                    "${CalendarContract.Events.CALENDAR_ACCESS_LEVEL} >= " +
                    "${CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR}",
                null,
                "${CalendarContract.Events.DTSTART} DESC",
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events._ID)
                val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events.TITLE)
                val startIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events.DTSTART)
                val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events.ALL_DAY)
                val ruleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events.RRULE)
                val accountIndex =
                    cursor.getColumnIndexOrThrow(CalendarContract.Events.ACCOUNT_NAME)
                val ownerIndex =
                    cursor.getColumnIndexOrThrow(CalendarContract.Events.OWNER_ACCOUNT)

                while (cursor.moveToNext()) {
                    // An event with no start cannot be placed in a month card, so it is
                    // dropped rather than parked under an arbitrary date.
                    if (cursor.isNull(startIndex)) continue

                    // Some sync layers mark Google's holiday and birthday feeds writable,
                    // so their generated owner address is checked as well as the access
                    // level before a row is treated as the user's own.
                    val owner = cursor.getString(ownerIndex).orEmpty()
                    if (owner.endsWith(FEED_OWNER_SUFFIX)) continue

                    events += CalendarEvent(
                        id = cursor.getLong(idIndex),
                        title = cursor.getString(titleIndex).orEmpty().trim(),
                        startMs = cursor.getLong(startIndex),
                        isAllDay = cursor.getInt(allDayIndex) == 1,
                        accountName = cursor.getString(accountIndex).orEmpty().trim(),
                        recurrence = RecurrenceRuleParser.parse(cursor.getString(ruleIndex)),
                    )
                }
            }
        }.onFailure { error ->
            showLog("CalendarEventScanner: scan failed -> ${error.message}")
        }

        showLog("CalendarEventScanner: scanned=${events.size}")
        events
    }

    private companion object {
        val PROJECTION = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.ALL_DAY,
            CalendarContract.Events.RRULE,
            CalendarContract.Events.ACCOUNT_NAME,
            CalendarContract.Events.OWNER_ACCOUNT,
        )

        /** Google's generated feed calendars — holidays, birthdays — all end with this. */
        const val FEED_OWNER_SUFFIX = "group.v.calendar.google.com"
    }
}
