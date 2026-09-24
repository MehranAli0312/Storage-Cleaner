package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class AutomationCleanResult(
    val freedBytes: Long = 0L,
    val processedCount: Int = 0,
    val isStoppedByUser: Boolean = false,
)
