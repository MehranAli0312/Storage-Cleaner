package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ContentResolver
import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DeleteResult(
    val deletedPaths: List<String>,
    val failedPaths: List<String>,
    val freedBytes: Long = 0L,
) {
    val deletedCount: Int get() = deletedPaths.size
    val failedCount: Int get() = failedPaths.size

    fun toCleanResult(): CleanResult = CleanResult(
        deletedCount = deletedCount,
        failedCount = failedCount,
        freedBytes = freedBytes,
    )
}

object FileDeleter {

    private const val CONTENT_SCHEME_PREFIX = "content://"
    private const val EXTERNAL_VOLUME = "external"
    private const val QUERY_CHUNK_SIZE = 900

    suspend fun deleteFiles(
        paths: List<String>,
        contentResolver: ContentResolver? = null,
        onProgress: ((processed: Int) -> Unit)? = null,
    ): DeleteResult = withContext(Dispatchers.IO) {
        val deleted = LinkedHashSet<String>()
        val needsConsent = mutableListOf<String>()
        val sizes = HashMap<String, Long>(paths.size)
        var processed = 0

        paths.forEach { path ->
            val wasDeleted: Boolean
            val canRequestConsent: Boolean

            if (path.isContentUri()) {
                val uri = path.toUri()
                sizes[path] = contentResolver?.sizeOf(uri) ?: 0L
                wasDeleted = contentResolver?.deleteContent(uri) == true
                canRequestConsent = !wasDeleted
            } else {
                val file = File(path)
                sizes[path] = if (file.exists() && file.isFile) file.length() else 0L
                wasDeleted = runCatching { file.exists() && file.delete() }.getOrDefault(false)
                if (wasDeleted) contentResolver?.removeStaleMediaRow(path)
                canRequestConsent = !wasDeleted && file.exists()
            }

            if (wasDeleted) deleted.add(path)
            if (canRequestConsent && contentResolver != null && supportsDeleteRequest()) {
                needsConsent.add(path)
            } else {
                processed++
                onProgress?.invoke(processed)
            }
        }

        if (needsConsent.isNotEmpty() && contentResolver != null && supportsDeleteRequest()) {
            deleted.addAll(contentResolver.deleteWithConsent(needsConsent))
            processed += needsConsent.size
            onProgress?.invoke(processed)
        }

        DeleteResult(
            deletedPaths = paths.filter { it in deleted },
            failedPaths = paths.filterNot { it in deleted },
            freedBytes = deleted.sumOf { sizes[it] ?: 0L },
        )
    }

    private fun supportsDeleteRequest(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    private fun String.isContentUri(): Boolean = startsWith(CONTENT_SCHEME_PREFIX)

    @RequiresApi(Build.VERSION_CODES.R)
    private suspend fun ContentResolver.deleteWithConsent(paths: List<String>): Set<String> {
        val contentPaths = paths.filter { it.isContentUri() }
        val filePaths = paths.filterNot { it.isContentUri() }
        val uriByPath = LinkedHashMap<String, Uri>()
        contentPaths.forEach { path -> uriByPath[path] = path.toUri() }
        uriByPath.putAll(resolveMediaUris(filePaths))
        if (uriByPath.isEmpty()) return emptySet()

        val intentSender = runCatching {
            MediaStore.createDeleteRequest(this, uriByPath.values.toList()).intentSender
        }.getOrNull() ?: return emptySet()

        if (!MediaDeleteConsent.request(intentSender)) return emptySet()

        return uriByPath.entries
            .filter { (path, uri) ->
                if (path.isContentUri()) !exists(uri) else !File(path).exists()
            }
            .map { it.key }
            .toSet()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun ContentResolver.resolveMediaUris(paths: List<String>): Map<String, Uri> {
        if (paths.isEmpty()) return emptyMap()
        val resolved = HashMap<String, Uri>(paths.size)
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.MEDIA_TYPE,
            MediaStore.Files.FileColumns.DATA,
        )
        paths.chunked(QUERY_CHUNK_SIZE).forEach { chunk ->
            val selection = "${MediaStore.Files.FileColumns.DATA} IN (${chunk.joinToString(",") { "?" }})"
            runCatching {
                query(
                    MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL),
                    projection,
                    selection,
                    chunk.toTypedArray(),
                    null,
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                    val typeIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
                    val dataIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                    while (cursor.moveToNext()) {
                        val path = cursor.getString(dataIndex) ?: continue
                        val collection = mediaCollection(cursor.getInt(typeIndex)) ?: continue
                        resolved[path] = ContentUris.withAppendedId(collection, cursor.getLong(idIndex))
                    }
                }
            }
        }
        return resolved
    }

    private fun mediaCollection(mediaType: Int): Uri? = when (mediaType) {
        MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE ->
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

        MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ->
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

        MediaStore.Files.FileColumns.MEDIA_TYPE_AUDIO ->
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)

        else -> null
    }

    private fun ContentResolver.exists(uri: Uri): Boolean = try {
        query(uri, arrayOf(MediaStore.MediaColumns._ID), null, null, null)?.use { cursor ->
            cursor.moveToFirst()
        } ?: false
    } catch (_: Exception) {
        false
    }

    private fun ContentResolver.deleteContent(uri: Uri): Boolean = try {
        delete(uri, null, null) > 0
    } catch (_: Exception) {
        false
    }

    private fun ContentResolver.removeStaleMediaRow(path: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return
        runCatching {
            delete(
                MediaStore.Files.getContentUri(EXTERNAL_VOLUME),
                "${MediaStore.MediaColumns.DATA}=?",
                arrayOf(path),
            )
        }
    }

    private fun ContentResolver.sizeOf(uri: Uri): Long = try {
        query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L
    } catch (_: Exception) {
        0L
    }
}
