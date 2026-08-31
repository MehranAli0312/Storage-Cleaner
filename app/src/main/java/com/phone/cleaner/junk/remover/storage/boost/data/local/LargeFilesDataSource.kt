package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.ContentResolver
import android.os.Build
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableSize
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

private const val LARGE_FILE_MIN_BYTES = 20L * 1024L * 1024L // 20 MB

class LargeFilesDataSource {

    fun getLargeFiles(contentResolver: ContentResolver): Flow<LargeFileEntity> = flow {
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } catch (e: Exception) {
                MediaStore.Files.getContentUri("external")
            }
        } else {
            MediaStore.Files.getContentUri("external")
        }

        val projection = arrayOf(
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE,
        )

        val selection = "${MediaStore.Files.FileColumns.SIZE} >= ?"
        val selectionArgs = arrayOf(LARGE_FILE_MIN_BYTES.toString())
        val sortOrder = "${MediaStore.Files.FileColumns.SIZE} DESC"

        val cursor = try {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        } catch (e: Exception) {
            showLog("LargeFilesDataSource: query failed: ${e.message}")
            null
        }

        cursor?.use { cur ->
            val pathCol = cur.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
            val nameCol = cur.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val sizeCol = cur.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val dateCol = cur.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
            val mimeCol = cur.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)

            while (cur.moveToNext()) {
                currentCoroutineContext().ensureActive()

                val path = cur.getStringOrNull(pathCol) ?: continue
                val file = File(path)
                if (!file.exists() || file.length() == 0L) continue

                val size = cur.getLong(sizeCol)
                if (size < LARGE_FILE_MIN_BYTES) continue

                val name = cur.getString(nameCol) ?: file.name
                val dateModified = cur.getLong(dateCol)
                val mimeType = if (mimeCol >= 0) cur.getStringOrNull(mimeCol) else null
                val extension = file.extension.lowercase()

                emit(
                    LargeFileEntity(
                        path = path,
                        name = name,
                        extension = extension,
                        readableSize = size.toReadableSize(),
                        readableDate = dateModified.toReadableDate(),
                        sizeInBytes = size,
                        dateModified = dateModified,
                        mimeType = mimeType,
                    )
                )
            }
        }
    }.flowOn(Dispatchers.IO)
}
