package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class AutomationCleanResult(
    val freedBytes: Long = 0L,
    val isStoppedByUser: Boolean = false,
)
