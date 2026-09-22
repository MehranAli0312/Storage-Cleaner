package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.ContentResolver
import android.database.Cursor
import android.os.Build
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

class VideoDataSource {

    private fun performQueryWithFallbacks(contentResolver: ContentResolver): Cursor? {
        val candidateUris = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    add(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
                } catch (e: Exception) {
                }
                try {
                    add(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
                } catch (e: Exception) {
                }
            } else {
                add(MediaStore.Video.Media.getContentUri("external"))
            }
        }

        val projection = arrayOf(
            MediaStore.Video.VideoColumns.DATA,
            MediaStore.Video.VideoColumns.DISPLAY_NAME,
            MediaStore.Video.VideoColumns.SIZE,
            MediaStore.Video.VideoColumns.DATE_MODIFIED,
            MediaStore.Video.VideoColumns.DURATION
        )

        val sortOrder = "${MediaStore.Video.VideoColumns.SIZE} DESC"

        for (uri in candidateUris) {
            try {
                val cursor = contentResolver.query(
                    uri,
                    projection,
                    null,
                    null,
                    sortOrder
                )
                if (cursor != null) return cursor
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun getAllVideos(contentResolver: ContentResolver): Flow<MediaFile> = flow {
        val cursor = performQueryWithFallbacks(contentResolver)

        cursor?.use { cur ->
            val pathColumn = cur.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.DATA)
            val nameColumn = cur.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.DISPLAY_NAME)
            val sizeColumn = cur.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.SIZE)
            val dateColumn = cur.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.DATE_MODIFIED)
            val durationColumn = cur.getColumnIndex(MediaStore.Video.VideoColumns.DURATION)

            while (cur.moveToNext()) {
                currentCoroutineContext().ensureActive()

                val path = cur.getStringOrNull(pathColumn) ?: continue

                val file = File(path)
                if (file.length() > 0L) {
                    val name = cur.getString(nameColumn) ?: file.name
                    val size = cur.getLong(sizeColumn)
                    val dateModified = cur.getLong(dateColumn)

                    val entity = MediaFile(
                        path = path,
                        name = name,
                        sizeInBytes = size,
                        dateModified = dateModified,
                        durationMs = cur.durationAt(durationColumn),
                    )

                    emit(entity)
                }
            }
        }

    }.flowOn(Dispatchers.IO)

    private fun Cursor.durationAt(column: Int): Long =
        if (column < 0 || isNull(column)) 0L else getLong(column)
}
