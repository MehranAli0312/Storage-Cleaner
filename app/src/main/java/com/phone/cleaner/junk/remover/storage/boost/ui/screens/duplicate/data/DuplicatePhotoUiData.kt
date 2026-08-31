package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

internal fun buildPhotoMediaMeta(file: MediaFile): String {
    val date = file.readableDate.substringBefore(' ').ifBlank { file.readableDate }
    return "${file.sizeInBytes.formatStorageSize()} • $date"
}
