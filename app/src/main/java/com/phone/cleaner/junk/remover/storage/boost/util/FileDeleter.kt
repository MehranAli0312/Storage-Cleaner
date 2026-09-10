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

    private fun ContentResolver.sizeOf(uri: Uri): Long = try {
        query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L
    } catch (exception: Exception) {
        showLog("FileDeleter: size lookup failed for $uri -> ${exception.message}")
        0L
    }
}
