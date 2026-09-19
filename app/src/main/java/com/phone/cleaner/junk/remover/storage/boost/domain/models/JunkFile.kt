package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class JunkFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val cleanEmptyDescendantsOnly: Boolean = false,
)
