package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.ContentResolver
import android.os.Build
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceFileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class DeviceFilesDataSource {

    suspend fun scan(contentResolver: ContentResolver): List<DeviceFileEntry> =
        withContext(Dispatchers.IO) {
            val cursor = runCatching {
                contentResolver.query(collectionUri(), PROJECTION, null, null, null)
            }.getOrNull() ?: return@withContext emptyList()

            cursor.use { rows ->
                val pathColumn = rows.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val nameColumn = rows.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeColumn = rows.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val dateColumn = rows.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mimeColumn = rows.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
                if (pathColumn < 0 || sizeColumn < 0) return@withContext emptyList()

                val entries = ArrayList<DeviceFileEntry>(rows.count.coerceAtMost(INITIAL_CAPACITY))
                val seenPaths = HashSet<String>()

                while (rows.moveToNext()) {
                    currentCoroutineContext().ensureActive()

                    val path = rows.getStringOrNull(pathColumn) ?: continue
                    val sizeInBytes = rows.getLong(sizeColumn)
                    if (sizeInBytes <= 0L) continue
                    if (!seenPaths.add(path)) continue

                    entries += DeviceFileEntry(
                        path = path,
                        name = rows.getStringOrNull(nameColumn)
                            ?: path.substringAfterLast('/'),
                        sizeInBytes = sizeInBytes,
                        dateModified = if (dateColumn >= 0) rows.getLong(dateColumn) else 0L,
                        mimeType = if (mimeColumn >= 0) rows.getStringOrNull(mimeColumn) else null,
                    )
                }

                entries
            }
        }

    private fun collectionUri() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
        MediaStore.Files.getContentUri(EXTERNAL_VOLUME)
    }

    private companion object {

        const val EXTERNAL_VOLUME = "external"

        const val INITIAL_CAPACITY = 4096

        val PROJECTION = arrayOf(
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE,
        )
    }
}
