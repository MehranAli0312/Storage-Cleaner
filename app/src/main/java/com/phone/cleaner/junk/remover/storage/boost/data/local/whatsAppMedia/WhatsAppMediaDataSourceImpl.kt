package com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia

import android.content.ContentResolver
import android.content.ContentUris
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaFolder
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.getWhatsAppMediaFolders
import com.phone.cleaner.junk.remover.storage.boost.util.isEligibleWhatsAppFile
import com.phone.cleaner.junk.remover.storage.boost.util.isIgnoredWhatsAppFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

class WhatsAppMediaDataSourceImpl(
    private val contentResolver: ContentResolver
) : WhatsAppMediaDataSource {

    override suspend fun scanAll(): List<WhatsAppMediaEntity> = withContext(Dispatchers.IO) {
        val foldersByType = getWhatsAppMediaFolders()
        val collectedPaths = mutableSetOf<String>()
        val media = mutableListOf<WhatsAppMediaEntity>()

        WhatsAppMediaType.entries.forEach { mediaType ->
            foldersByType[mediaType]?.forEach { folder ->
                currentCoroutineContext().ensureActive()

                val cursor = performQueryWithFallbacks(mediaType, folder.path)
                if (cursor != null) {
                    cursor.use { cur ->
                        collectMediaFromCursor(
                            cur,
                            mediaType,
                            folder.isSent,
                            collectedPaths,
                            media,
                        )
                    }
                } else {
                    collectMediaFromFileSystem(folder, mediaType, collectedPaths, media)
                }
            }
        }

        media
    }

    private suspend fun collectMediaFromCursor(
        cur: Cursor,
        mediaType: WhatsAppMediaType,
        isSent: Boolean,
        collectedPaths: MutableSet<String>,
        media: MutableList<WhatsAppMediaEntity>,
    ) {
        val idColumn = cur.getColumnIndex(MediaStore.MediaColumns._ID).takeIf { it >= 0 }
        val pathColumn =
            cur.getColumnIndex(MediaStore.MediaColumns.DATA).takeIf { it >= 0 } ?: -1
        val nameColumn =
            cur.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME).takeIf { it >= 0 } ?: -1
        val sizeColumn =
            cur.getColumnIndex(MediaStore.MediaColumns.SIZE).takeIf { it >= 0 } ?: -1
        val dateModifiedColumn =
            cur.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED).takeIf { it >= 0 } ?: -1
        val durationColumn = when (mediaType) {
            WhatsAppMediaType.AUDIO -> {
                cur.getColumnIndex(MediaStore.Audio.Media.DURATION).takeIf { it >= 0 }
            }

            WhatsAppMediaType.VIDEO -> {
                cur.getColumnIndex(MediaStore.Video.Media.DURATION).takeIf { it >= 0 }
            }

            else -> null
        }

        while (cur.moveToNext()) {
            currentCoroutineContext().ensureActive()

            val path = if (pathColumn >= 0) cur.getString(pathColumn) else continue
            if (!collectedPaths.add(path)) continue

            val file = File(path)
            if (file.length() > 0L &&
                !isIgnoredWhatsAppFile(file.name) &&
                isEligibleWhatsAppFile(file, mediaType, trustMediaStoreType = true)
            ) {
                val name =
                    if (nameColumn >= 0) cur.getString(nameColumn) ?: File(path).name
                    else File(path).name

                val size = if (sizeColumn >= 0) cur.getLong(sizeColumn) else 0L
                val dateModified =
                    if (dateModifiedColumn >= 0) cur.getLong(dateModifiedColumn) else 0L
                val duration = durationColumn?.takeIf { it >= 0 }?.let { cur.getLong(it) }

                val thumbnailPath = when (mediaType) {
                    WhatsAppMediaType.IMAGE ->
                        idColumn?.takeIf { it >= 0 }
                            ?.let { getImageThumbnailPath(cur.getLong(it)) }

                    WhatsAppMediaType.VIDEO ->
                        idColumn?.takeIf { it >= 0 }
                            ?.let { getVideoThumbnailPath(cur.getLong(it)) }

                    else -> null
                }

                media += WhatsAppMediaEntity(
                    path = path,
                    name = name,
                    sizeInBytes = size,
                    dateModified = dateModified,
                    mediaType = mediaType,
                    isSent = isSent,
                    thumbnailPath = thumbnailPath,
                    duration = duration
                )
            }
        }
    }

    private fun performQueryWithFallbacks(
        mediaType: WhatsAppMediaType,
        folderPath: String
    ): Cursor? {
        val candidateUris = getCandidateUris(mediaType)
        val projection = getProjection(mediaType)

        val selectionColumn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.MediaColumns.RELATIVE_PATH
        } else {
            MediaStore.MediaColumns.DATA
        }
        val selection = "$selectionColumn LIKE ?"
        val selectionArgs = arrayOf("%$folderPath%")
        val sortOrder = "${MediaStore.MediaColumns.SIZE} DESC"

        for (candidateUri in candidateUris) {
            try {
                val cursor = contentResolver.query(
                    candidateUri,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )
                if (cursor != null && cursor.count > 0) {
                    return cursor
                }
                cursor?.close()
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun getCandidateUris(mediaType: WhatsAppMediaType): List<Uri> {
        return buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    when (mediaType) {
                        WhatsAppMediaType.IMAGE -> add(
                            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                        )

                        WhatsAppMediaType.AUDIO -> add(
                            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                        )

                        WhatsAppMediaType.VIDEO -> add(
                            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                        )

                        WhatsAppMediaType.DOCUMENT -> add(MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL))
                    }
                } catch (_: Exception) {
                }

                try {
                    when (mediaType) {
                        WhatsAppMediaType.IMAGE -> add(
                            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        )

                        WhatsAppMediaType.AUDIO -> add(
                            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        )

                        WhatsAppMediaType.VIDEO -> add(
                            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        )

                        WhatsAppMediaType.DOCUMENT -> add(MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
                    }
                } catch (_: Exception) {
                }
            } else {
                when (mediaType) {
                    WhatsAppMediaType.IMAGE -> add(
                        MediaStore.Images.Media.getContentUri("external")
                    )

                    WhatsAppMediaType.AUDIO -> add(
                        MediaStore.Audio.Media.getContentUri("external")
                    )

                    WhatsAppMediaType.VIDEO -> add(
                        MediaStore.Video.Media.getContentUri("external")
                    )

                    WhatsAppMediaType.DOCUMENT -> add(MediaStore.Files.getContentUri("external"))
                }
            }
        }
    }

    private fun getProjection(mediaType: WhatsAppMediaType): Array<String> {
        return when (mediaType) {
            WhatsAppMediaType.IMAGE -> arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_MODIFIED
            )

            WhatsAppMediaType.AUDIO -> arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DATE_MODIFIED,
                MediaStore.Audio.Media.DURATION
            )

            WhatsAppMediaType.VIDEO -> arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.DURATION
            )

            WhatsAppMediaType.DOCUMENT -> arrayOf(
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_MODIFIED,
            )
        }
    }

    private fun getImageThumbnailPath(imageId: Long): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContentUris.withAppendedId(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                imageId
            ).toString()
        }
        return try {
            val thumbnailUri = ContentUris.withAppendedId(
                MediaStore.Images.Thumbnails.EXTERNAL_CONTENT_URI,
                imageId
            )
            val cursor = contentResolver.query(
                thumbnailUri,
                arrayOf(MediaStore.Images.Thumbnails.DATA),
                null,
                null,
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    it.getString(it.getColumnIndexOrThrow(MediaStore.Images.Thumbnails.DATA))
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun getVideoThumbnailPath(videoId: Long): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContentUris.withAppendedId(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                videoId
            ).toString()
        }
        return try {
            val thumbnailUri = ContentUris.withAppendedId(
                MediaStore.Video.Thumbnails.EXTERNAL_CONTENT_URI,
                videoId
            )
            val cursor = contentResolver.query(
                thumbnailUri,
                arrayOf(MediaStore.Video.Thumbnails.DATA),
                null,
                null,
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Thumbnails.DATA))
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun collectMediaFromFileSystem(
        folder: WhatsAppMediaFolder,
        mediaType: WhatsAppMediaType,
        collectedPaths: MutableSet<String>,
        media: MutableList<WhatsAppMediaEntity>,
    ) {
        val baseDir = File(Environment.getExternalStorageDirectory(), folder.path)
        if (!baseDir.isDirectory) return

        baseDir.listFiles()?.forEach { file ->
            currentCoroutineContext().ensureActive()

            if (file.isFile &&
                file.canRead() &&
                !isIgnoredWhatsAppFile(file.name) &&
                isEligibleWhatsAppFile(file, mediaType, trustMediaStoreType = false) &&
                collectedPaths.add(file.absolutePath)
            ) {
                media += WhatsAppMediaEntity(
                    path = file.absolutePath,
                    name = file.name,
                    sizeInBytes = file.length(),
                    dateModified = file.lastModified() / MILLIS_PER_SECOND,
                    mediaType = mediaType,
                    isSent = folder.isSent,
                    thumbnailPath = null,
                    duration = null
                )
            }
        }
    }

    private companion object {

        const val MILLIS_PER_SECOND = 1000L
    }
}
