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
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableSize
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

class WhatsAppMediaDataSourceImpl(
    private val contentResolver: ContentResolver
) : WhatsAppMediaDataSource {

    override fun getImages(): Flow<WhatsAppMediaEntity> = getMediaByType(WhatsAppMediaType.IMAGE)

    override fun getAudios(): Flow<WhatsAppMediaEntity> = getMediaByType(WhatsAppMediaType.AUDIO)

    override fun getVideos(): Flow<WhatsAppMediaEntity> = getMediaByType(WhatsAppMediaType.VIDEO)

    override fun getDocuments(): Flow<WhatsAppMediaEntity> =
        getMediaByType(WhatsAppMediaType.DOCUMENT)

    private fun getMediaByType(mediaType: WhatsAppMediaType): Flow<WhatsAppMediaEntity> = flow {
        val mediaFolders = getWhatsAppMediaFolders()[mediaType] ?: return@flow
        val emittedPaths = mutableSetOf<String>()

        mediaFolders.forEach { folder ->
            val cursor = performQueryWithFallbacks(mediaType, folder.path)
            if (cursor != null) {
                cursor.use { cur ->
                    emitMediaFromCursor(
                        cur,
                        mediaType,
                        folder.isSent,
                        emittedPaths
                    )
                }
            } else {
                scanFileSystem(folder, mediaType, emittedPaths)
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun FlowCollector<WhatsAppMediaEntity>.emitMediaFromCursor(
        cur: Cursor,
        mediaType: WhatsAppMediaType,
        isSent: Boolean,
        emittedPaths: MutableSet<String>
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
            if (!emittedPaths.add(path)) continue

            val file = File(path)
            if (file.exists() &&
                file.length() > 0L &&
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

                val entity = WhatsAppMediaEntity(
                    path = path,
                    name = name,
                    readableSize = size.toReadableSize(),
                    readableDate = dateModified.toReadableDate(),
                    sizeInBytes = size,
                    dateModified = dateModified,
                    mediaType = mediaType,
                    isSent = isSent,
                    thumbnailPath = thumbnailPath,
                    duration = duration
                )

                emit(entity)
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
            } catch (e: IllegalArgumentException) {
                // URI not available, try next
                showLog("WhatsAppMediaDataSourceImpl: performQueryWithFallbacks: URI $candidateUri not available, trying next. Reason: ${e.message}")
            } catch (e: Exception) {
                showLog("WhatsAppMediaDataSourceImpl: performQueryWithFallbacks: Unexpected query error for $candidateUri: ${e.message}")
            }
        }
        return null
    }

    private fun getCandidateUris(mediaType: WhatsAppMediaType): List<Uri> {
        return buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Priority 1: VOLUME_EXTERNAL (Internal + SD Cards)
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
                } catch (e: Exception) {
                    showLog("WhatsAppMediaDataSourceImpl: getCandidateUris: Priority 1: URI not available, trying next. Reason: ${e.message}")
                }

                // Priority 2: VOLUME_EXTERNAL_PRIMARY (Internal only)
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
                } catch (e: Exception) {
                    showLog("WhatsAppMediaDataSourceImpl: getCandidateUris: Priority 2: URI not available, trying next. Reason: ${e.message}")
                }
            } else {
                // Fallback for older Android versions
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
        } catch (e: Exception) {
            showLog("WhatsAppMediaDataSourceImpl: getImageThumbnailPath: Exception: ${e.message}")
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
        } catch (e: Exception) {
            showLog("WhatsAppMediaDataSourceImpl: getVideoThumbnailPath: Exception: ${e.message}")
            null
        }
    }

    private suspend fun FlowCollector<WhatsAppMediaEntity>.scanFileSystem(
        folder: WhatsAppMediaFolder,
        mediaType: WhatsAppMediaType,
        emittedPaths: MutableSet<String>
    ) {
        val baseDir = File(Environment.getExternalStorageDirectory(), folder.path)

        if (baseDir.exists() && baseDir.isDirectory) {
            baseDir.listFiles()?.forEach { file ->
                currentCoroutineContext().ensureActive()

                if (file.isFile &&
                    file.canRead() &&
                    !isIgnoredWhatsAppFile(file.name) &&
                    isEligibleWhatsAppFile(file, mediaType, trustMediaStoreType = false) &&
                    emittedPaths.add(file.absolutePath)
                ) {
                    val entity = WhatsAppMediaEntity(
                        path = file.absolutePath,
                        name = file.name,
                        readableSize = file.length().toReadableSize(),
                        readableDate = file.lastModified().toReadableDate(),
                        sizeInBytes = file.length(),
                        dateModified = file.lastModified(),
                        mediaType = mediaType,
                        isSent = folder.isSent,
                        thumbnailPath = null,
                        duration = null
                    )
                    emit(entity)
                }
            }
        }
    }
}