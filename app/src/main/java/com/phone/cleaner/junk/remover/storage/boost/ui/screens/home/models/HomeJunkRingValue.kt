package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

sealed interface HomeJunkRingValue {
    data object PermissionRequired : HomeJunkRingValue
    data class Scanning(val progress: Int) : HomeJunkRingValue
    data class Result(val segments: List<HomeJunkRingSegment>) : HomeJunkRingValue {
        val totalBytes: Long
            get() = segments.sumOf { it.bytes }

        val isClean: Boolean
            get() = totalBytes <= 0L
    }
}

fun homeJunkRingValue(
    hasStorageAccess: Boolean,
    isScanning: Boolean,
    scanProgress: Int,
    segments: List<HomeJunkRingSegment>,
): HomeJunkRingValue = when {
    !hasStorageAccess -> HomeJunkRingValue.PermissionRequired
    isScanning -> HomeJunkRingValue.Scanning(scanProgress)
    else -> HomeJunkRingValue.Result(segments.filter { it.bytes > 0L })
}
