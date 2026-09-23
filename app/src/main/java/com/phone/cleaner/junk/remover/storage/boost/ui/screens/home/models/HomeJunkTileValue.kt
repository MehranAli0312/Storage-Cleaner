package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

sealed interface HomeJunkTileValue {
    data object PermissionRequired : HomeJunkTileValue
    data object Scanning : HomeJunkTileValue
    data object Empty : HomeJunkTileValue
    data class Size(val bytes: Long) : HomeJunkTileValue
}

fun homeJunkTileValue(
    hasAccess: Boolean,
    isScanning: Boolean,
    isGroupScanned: Boolean,
    sizeBytes: Long,
): HomeJunkTileValue = when {
    !hasAccess -> HomeJunkTileValue.PermissionRequired
    isScanning && !isGroupScanned -> HomeJunkTileValue.Scanning
    sizeBytes > 0L -> HomeJunkTileValue.Size(sizeBytes)
    else -> HomeJunkTileValue.Empty
}
