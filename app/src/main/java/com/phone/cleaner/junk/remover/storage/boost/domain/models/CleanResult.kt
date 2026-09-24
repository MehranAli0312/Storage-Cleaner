package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class CleanResult(
    val deletedCount: Int = 0,
    val failedCount: Int = 0,
    val freedBytes: Long = 0L,
)
