package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

@Immutable
data class AppManagerSummary(
    val appCount: Int,
    val totalBytes: Long,
    val bytesByBucket: Map<AppUsageBucket, Long>,
    val unusedCount: Int,
) {
    val unusedBytes: Long
        get() = bytesOf(AppUsageBucket.UNUSED)

    fun bytesOf(bucket: AppUsageBucket): Long = bytesByBucket[bucket] ?: 0L
}

fun List<AppInfo>.toSummary(nowMs: Long): AppManagerSummary {
    val buckets = groupBy { it.usageBucket(nowMs) }
    return AppManagerSummary(
        appCount = size,
        totalBytes = sumOf { it.sizeBytes },
        bytesByBucket = buckets.mapValues { (_, apps) -> apps.sumOf { it.sizeBytes } },
        unusedCount = buckets[AppUsageBucket.UNUSED].orEmpty().size,
    )
}
