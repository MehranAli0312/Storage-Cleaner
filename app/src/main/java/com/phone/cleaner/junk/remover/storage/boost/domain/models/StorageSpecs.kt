package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class StorageSpecs(
    val totalBytes: Long,
    val availableBytes: Long,
) {

    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)

    val freePercent: Int?
        get() = if (totalBytes > 0L) ((availableBytes * 100.0) / totalBytes).toInt() else null
}
