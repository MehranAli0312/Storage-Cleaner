package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class DeviceFileEntry(
    val path: String,
    val name: String,
    val sizeInBytes: Long,
    val dateModified: Long,
    val mimeType: String?,
)
