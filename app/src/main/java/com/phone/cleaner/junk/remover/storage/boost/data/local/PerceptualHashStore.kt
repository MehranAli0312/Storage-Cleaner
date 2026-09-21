package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PerceptualHashStore(
    private val context: Context,
) {

    private val file: File by lazy { File(context.filesDir, FILE_NAME) }

    suspend fun load(): Map<String, Long> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.isFile) return@runCatching emptyMap()

            buildMap {
                file.forEachLine { line ->
                    val separator = line.indexOf(SEPARATOR)
                    if (separator <= 0) return@forEachLine
                    val hash = line.substring(0, separator).toLongOrNull()
                        ?: return@forEachLine
                    put(line.substring(separator + 1), hash)
                }
            }
        }.getOrDefault(emptyMap())
    }

    suspend fun save(entries: Map<String, Long>) {
        withContext(Dispatchers.IO) {
            runCatching {
                val temporary = File(file.parentFile, TEMP_FILE_NAME)
                temporary.bufferedWriter().use { writer ->
                    entries.forEach { (key, hash) ->
                        writer.append(hash.toString())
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

        const val FILE_NAME = "perceptual_hashes.txt"

        const val TEMP_FILE_NAME = "perceptual_hashes.tmp"

        const val SEPARATOR = '\t'
    }
}
