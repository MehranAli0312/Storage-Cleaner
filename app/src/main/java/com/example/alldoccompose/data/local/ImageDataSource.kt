package com.example.alldoccompose.data.local

import android.content.ContentResolver
import android.database.Cursor
import android.os.Build
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.example.alldoccompose.domain.models.MediaFilesEntity
import com.example.alldoccompose.util.toReadableDate
import com.example.alldoccompose.util.toReadableSize
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

class ImageDataSource {

    private fun performQueryWithFallbacks(contentResolver: ContentResolver): Cursor? {
        val candidateUris = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Priority 1: VOLUME_EXTERNAL (Internal + SD Cards)
                try {
                    add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
                } catch (e: Exception) {
                }
                // Priority 2: VOLUME_EXTERNAL_PRIMARY (Internal only)
                try {
                    add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
                } catch (e: Exception) {
                }
            } else {
                add(MediaStore.Images.Media.getContentUri("external"))
            }
        }

        val projection = arrayOf(
            MediaStore.Images.ImageColumns.DATA,
            MediaStore.Images.ImageColumns.DISPLAY_NAME,
            MediaStore.Images.ImageColumns.SIZE,
            MediaStore.Images.ImageColumns.DATE_MODIFIED
        )

        val sortOrder = "${MediaStore.Images.ImageColumns.SIZE} DESC"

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
            } catch (e: IllegalArgumentException) {
                showLog("ImageDataSource: URI $uri not available, trying next. Reason: ${e.message}")
            } catch (e: Exception) {
                showLog("ImageDataSource: Unexpected query error for $uri: ${e.message}")
            }
        }
        return null
    }

    fun getAllImages(contentResolver: ContentResolver): Flow<MediaFilesEntity> = flow {
        val cursor = performQueryWithFallbacks(contentResolver)

        cursor?.use { cur ->
            val pathColumn = cur.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DATA)
            val nameColumn = cur.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DISPLAY_NAME)
            val sizeColumn = cur.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.SIZE)
            val dateColumn = cur.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DATE_MODIFIED)

            while (cur.moveToNext()) {
                currentCoroutineContext().ensureActive()

                val path = cur.getStringOrNull(pathColumn) ?: continue

                val file = File(path)
                if (file.exists() && file.length() > 0L) {
                    val name = cur.getString(nameColumn) ?: file.name
                    val size = cur.getLong(sizeColumn)
                    val dateModified = cur.getLong(dateColumn)

                    val entity = MediaFilesEntity(
                        path,
                        name,
                        size.toReadableSize(),
                        dateModified.toReadableDate(),
                        size,
                        dateModified
                    )

                    emit(entity)
                }
            }
        }

    }.flowOn(Dispatchers.IO)
}