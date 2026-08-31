package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class LargeFileEntity(
    val path: String,
    val name: String,
    val extension: String,
    val readableSize: String,
    val readableDate: String,
    val sizeInBytes: Long,
    val dateModified: Long,
    val mimeType: String? = null,
)
