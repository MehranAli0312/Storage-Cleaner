package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class KeyValueTextStore(
    private val context: Context,
    private val fileName: String,
) {

    private val file: File by lazy { File(context.filesDir, fileName) }

    suspend fun load(): Map<String, String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.isFile) return@runCatching emptyMap()

            buildMap {
                file.forEachLine { line ->
                    val separator = line.indexOf(SEPARATOR)
                    if (separator < 0) return@forEachLine
                    put(line.substring(separator + 1), line.substring(0, separator))
                }
            }
        }.getOrDefault(emptyMap())
    }

    suspend fun save(entries: Map<String, String>) {
        withContext(Dispatchers.IO) {
            runCatching {
                val temporary = File(file.parentFile, "$fileName$TEMP_SUFFIX")
                temporary.bufferedWriter().use { writer ->
                    entries.forEach { (key, value) ->
                        writer.append(value)
                        writer.append(SEPARATOR)
                        writer.append(key)
                        writer.newLine()
                    }
                }
                if (!temporary.renameTo(file)) {
                    temporary.copyTo(file, overwrite = true)
                    temporary.delete()
                }
            }
        }
    }

    companion object {

        const val PERCEPTUAL_HASHES_FILE = "perceptual_hashes.txt"

        const val IMAGE_LABELS_FILE = "image_labels.txt"

        const val SHARPNESS_SCORES_FILE = "sharpness_scores.txt"

        const val VIDEO_FINGERPRINTS_FILE = "video_fingerprints.txt"

        private const val TEMP_SUFFIX = ".tmp"

        private const val SEPARATOR = '\t'
    }
}
