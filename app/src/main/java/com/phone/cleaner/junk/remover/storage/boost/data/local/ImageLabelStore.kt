package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ImageLabelStore(
    private val context: Context,
) {

    private val file: File by lazy { File(context.filesDir, FILE_NAME) }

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
                val temporary = File(file.parentFile, TEMP_FILE_NAME)
                temporary.bufferedWriter().use { writer ->
                    entries.forEach { (key, label) ->
                        writer.append(label)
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

    private companion object {

        const val FILE_NAME = "image_labels.txt"

        const val TEMP_FILE_NAME = "image_labels.tmp"

        const val SEPARATOR = '\t'
    }
}
