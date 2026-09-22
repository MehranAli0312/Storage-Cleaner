package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.database.getStringOrNull
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaType
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters.isVideoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

class TrashMediaScanner(
    private val context: Context,
) {

    suspend fun scan(contentResolver: ContentResolver): List<MediaFile> =
        withContext(Dispatchers.IO) {
            val seen = mutableSetOf<String>()
            val result = mutableListOf<MediaFile>()

            val trashedByPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                queryTrashedFromMediaStore(contentResolver)
            } else {
                emptyMap()
            }

            scanTrashFolders(seen, result)

            trashedByPath.forEach { (path, mediaFile) ->
                if (path.isNotEmpty() && path in seen) return@forEach
                if (!seen.add(mediaFile.path)) return@forEach
                result += mediaFile
            }

            result.sortedByDescending { it.dateModified }
        }

    @RequiresApi(Build.VERSION_CODES.R)
    private suspend fun queryTrashedFromMediaStore(
        contentResolver: ContentResolver,
    ): Map<String, MediaFile> {
        val trashed = LinkedHashMap<String, MediaFile>()

        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.DATA,
        )

        val queryArgs = Bundle().apply {
            putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, MediaStore.MATCH_ONLY)
            putString(
                ContentResolver.QUERY_ARG_SQL_SORT_ORDER,
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC",
            )
        }

        for (uri in trashedMediaContentUris) {
            currentCoroutineContext().ensureActive()

            runCatching {
                contentResolver.query(uri, projection, queryArgs, null)?.use { cursor ->
                    appendFromCursor(cursor = cursor, collectionUri = uri, trashed = trashed)
                }
            }
        }

        return trashed
    }

    private suspend fun scanTrashFolders(
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val roots = listOfNotNull(
            Environment.getExternalStorageDirectory(),
            context.getExternalFilesDirs(null).firstOrNull()?.parentFile?.parentFile?.parentFile
        ).distinctBy { it.absolutePath }

        roots.forEach { root ->
            collectTrashedFiles(root, seen, result)
        }
    }

    private suspend fun collectTrashedFiles(
        root: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val trashRoots = mutableListOf<String>()

        root.walkTopDown()
            .maxDepth(MAX_DEPTH)
            .onEnter { directory -> !isSkippedDirectory(directory) }
            .forEach { file ->
                currentCoroutineContext().ensureActive()

                if (file.isDirectory) {
                    if (isTrashDirectory(file.name)) {
                        trashRoots += file.absolutePath + File.separator
                    }
                    return@forEach
                }

                val path = file.absolutePath
                if (trashRoots.none { trashRoot -> path.startsWith(trashRoot) }) return@forEach
                if (!SpecialMediaFilters.isMediaFile(file)) return@forEach

                addMediaFile(file, seen, result)
            }
    }

    private fun isTrashDirectory(name: String): Boolean {
        val lowercaseName = name.lowercase()
        return TRASH_DIRECTORY_MARKERS.any { marker -> marker in lowercaseName }
    }

    private fun isSkippedDirectory(directory: File): Boolean {
        val path = directory.absolutePath
        return SKIPPED_PATH_MARKERS.any { marker -> marker in path }
    }

    private fun appendFromCursor(
        cursor: Cursor,
        collectionUri: Uri,
        trashed: MutableMap<String, MediaFile>,
    ) {
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
        val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
        val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
        val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
        val pathColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)

        val mediaType = if (VIDEO_URI_MARKER in collectionUri.toString()) {
            MediaType.VIDEO
        } else {
            MediaType.IMAGE
        }

        while (cursor.moveToNext()) {
            val contentUri = ContentUris.withAppendedId(collectionUri, cursor.getLong(idColumn))
            val filePath = if (pathColumn >= 0) cursor.getStringOrNull(pathColumn).orEmpty() else ""
            val key = filePath.ifEmpty { contentUri.toString() }
            if (trashed.containsKey(key)) continue

            trashed[key] = MediaFile(
                path = contentUri.toString(),
                name = cursor.getString(nameColumn) ?: "",
                sizeInBytes = cursor.getLong(sizeColumn),
                dateModified = cursor.getLong(dateColumn),
                mediaType = mediaType,
            )
        }
    }

    private fun addMediaFile(
        file: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val path = file.absolutePath
        if (!seen.add(path)) return

        result += MediaFile(
            path = path,
            name = file.name,
            sizeInBytes = file.length(),
            dateModified = file.lastModified() / MILLIS_PER_SECOND,
            mediaType = if (isVideoFile(file)) MediaType.VIDEO else MediaType.IMAGE,
        )
    }

    private val trashedMediaContentUris: List<Uri> by lazy {
        buildList {
            runCatching {
                add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
            }
            runCatching {
                add(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
            }
        }
    }

    private companion object {

        const val MAX_DEPTH = 18

        const val MILLIS_PER_SECOND = 1000L

        const val VIDEO_URI_MARKER = "/video"

        val TRASH_DIRECTORY_MARKERS = listOf("trash", "recycle", "deleted")

        val SKIPPED_PATH_MARKERS = listOf("/Android/data", "/Android/obb")
    }
}
