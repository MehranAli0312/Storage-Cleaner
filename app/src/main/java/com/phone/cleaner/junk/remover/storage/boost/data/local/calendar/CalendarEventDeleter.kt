package com.phone.cleaner.junk.remover.storage.boost.data.local.calendar

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalendarEventDeleter(
    private val context: Context,
) {

    suspend fun deleteEvents(
        eventIds: List<Long>,
        onProgress: (processed: Int) -> Unit,
    ): Int = withContext(Dispatchers.IO) {
        if (eventIds.isEmpty()) return@withContext 0

        var deletedCount = 0
        eventIds.distinct().forEachIndexed { index, eventId ->
            runCatching {
                val uri = ContentUris.withAppendedId(
                    CalendarContract.Events.CONTENT_URI,
                    eventId,
                )
                val rows = context.contentResolver.delete(uri, null, null)
                if (rows > 0) deletedCount++
            }
            onProgress(index + 1)
        }
        deletedCount
    }
}
