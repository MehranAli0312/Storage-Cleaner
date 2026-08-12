package com.example.alldoccompose.ui.screens.duplicate.data

import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.util.formatStorageSize

internal fun buildVideoMeta(file: MediaFile): String {
    val date = file.readableDate.substringBefore(' ').ifBlank { file.readableDate }
    return "${file.sizeInBytes.formatStorageSize()} • $date"
}
