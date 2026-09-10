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

    suspend fun scanEvents(): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val events = mutableListOf<CalendarEvent>()

        runCatching {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                PROJECTION,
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
                    if (cursor.isNull(startIndex)) continue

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

        const val FEED_OWNER_SUFFIX = "group.v.calendar.google.com"
    }
}
