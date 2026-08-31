package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * How much room the device's internal volume has, as the filesystem reports it.
 *
 * Both figures come from one read of the same volume, so [availableBytes] can always be read
 * as a share of [totalBytes]. A volume the platform declines to describe reports zero total,
 * and [freePercent] is null there rather than a plausible-looking guess.
 */
data class StorageSpecs(
    val totalBytes: Long,
    val availableBytes: Long,
) {

    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)

    /** Null when the volume size is unknown; 0% is a real answer and not the same thing. */
    val freePercent: Int?
        get() = if (totalBytes > 0L) ((availableBytes * 100.0) / totalBytes).toInt() else null
}
