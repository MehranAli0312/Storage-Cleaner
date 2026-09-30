package com.phone.cleaner.junk.remover.storage.boost.data.local

import java.io.File

internal object JunkFileScanSupport {

    fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (_: SecurityException) {
            null
        }
    }
}
