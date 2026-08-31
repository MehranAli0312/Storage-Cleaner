package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ContentResolver
import android.net.Uri
import android.provider.MediaStore
import androidx.core.net.toUri
import com.example.common.showLog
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
    val hasFailures: Boolean get() = failedPaths.isNotEmpty()
}

object FileDeleter {

    private const val CONTENT_SCHEME_PREFIX = "content://"

    /**
     * Deletes one or more files by path. Accepts any list size — single item or bulk.
     *
     * Scans that read MediaStore rather than the filesystem hand back a `content://` URI in place
     * of a path — items already in the system recycle bin have no readable file to point at. Those
     * can only be removed through the resolver, so pass [contentResolver] wherever such a path can
     * turn up; without it they are reported as failures rather than silently counted as deleted.
     *
     * @param paths List of absolute file paths (or MediaStore content URIs) to delete.
     * @param contentResolver Resolver used for `content://` entries. Optional: a caller that only
     *                        ever deals in real file paths can leave it out.
     * @param onEachDeleted Optional per-file callback invoked on the IO thread immediately
     *                      after each successful deletion (useful for progress updates).
     * @return [DeleteResult] with separated lists of what was deleted vs. what failed.
     */
    suspend fun deleteFiles(
        paths: List<String>,
        contentResolver: ContentResolver? = null,
        onEachDeleted: ((path: String) -> Unit)? = null,
    ): DeleteResult = withContext(Dispatchers.IO) {
        val deleted = mutableListOf<String>()
        val failed = mutableListOf<String>()
        var freedBytes = 0L

        for (path in paths) {
            val sizeBytes: Long
            val wasDeleted: Boolean

            if (path.startsWith(CONTENT_SCHEME_PREFIX)) {
                val uri = path.toUri()
                sizeBytes = contentResolver?.sizeOf(uri) ?: 0L
                wasDeleted = contentResolver?.deleteContent(uri) == true
            } else {
                val file = File(path)
                sizeBytes = if (file.exists() && file.isFile) file.length() else 0L
                wasDeleted = file.exists() && file.delete()
            }

            if (wasDeleted) {
                deleted.add(path)
                freedBytes += sizeBytes
                onEachDeleted?.invoke(path)
            } else {
                failed.add(path)
            }
        }

        DeleteResult(deletedPaths = deleted, failedPaths = failed, freedBytes = freedBytes)
    }

    private fun ContentResolver.deleteContent(uri: Uri): Boolean = try {
        delete(uri, null, null) > 0
    } catch (exception: Exception) {
        showLog("FileDeleter: content delete failed for $uri -> ${exception.message}")
        false
    }

    /** Read before the delete, so the freed total still counts rows that no longer exist after. */
    private fun ContentResolver.sizeOf(uri: Uri): Long = try {
        query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L
    } catch (exception: Exception) {
        showLog("FileDeleter: size lookup failed for $uri -> ${exception.message}")
        0L
    }
}
