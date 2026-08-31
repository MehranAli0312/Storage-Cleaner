package com.phone.cleaner.junk.remover.storage.boost.data.local.calendar

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalendarEventDeleter(
    private val context: Context,
) {

    /**
     * Removes events from the device calendar by id. Deleting a repeating event removes the
     * whole series, which is what the list row stands for.
     *
     * @return number of events the provider actually removed
     */
    suspend fun deleteEvents(eventIds: List<Long>): Int = withContext(Dispatchers.IO) {
        if (eventIds.isEmpty()) return@withContext 0

        var deletedCount = 0
        eventIds.distinct().forEach { eventId ->
            runCatching {
                val uri = ContentUris.withAppendedId(
                    CalendarContract.Events.CONTENT_URI,
                    eventId,
                )
                val rows = context.contentResolver.delete(uri, null, null)
                if (rows > 0) deletedCount++
            }.onFailure { error ->
                showLog("CalendarEventDeleter: failed id=$eventId -> ${error.message}")
            }
        }
        showLog("CalendarEventDeleter: requested=${eventIds.size} deleted=$deletedCount")
        deletedCount
    }
}
