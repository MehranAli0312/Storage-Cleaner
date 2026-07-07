package com.example.alldoccompose.domain.models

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
