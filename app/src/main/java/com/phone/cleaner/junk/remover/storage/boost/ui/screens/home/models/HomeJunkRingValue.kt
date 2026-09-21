package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

sealed interface HomeJunkRingValue {
    data object PermissionRequired : HomeJunkRingValue
    data class Scanning(val progress: Int) : HomeJunkRingValue
    data class Result(val sizeLabel: String) : HomeJunkRingValue
}

fun homeJunkRingValue(
    hasStorageAccess: Boolean,
    isScanning: Boolean,
    scanProgress: Int,
    sizeLabel: String,
): HomeJunkRingValue = when {
    !hasStorageAccess -> HomeJunkRingValue.PermissionRequired
    isScanning -> HomeJunkRingValue.Scanning(scanProgress)
    else -> HomeJunkRingValue.Result(sizeLabel)
}
