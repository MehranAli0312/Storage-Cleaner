package com.example.alldoccompose.util

data class StorageSizeDisplay(
    val value: String,
    val unit: String,
)

fun Long.formatStorageSize(): String {
    if (this <= 0L) return "0 B"

    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$this B"
    }
}

fun Long.toStorageSizeDisplay(): StorageSizeDisplay {
    if (this <= 0L) return StorageSizeDisplay("0", "B")

    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> StorageSizeDisplay(String.format("%.2f", gb), "GB")
        mb >= 1.0 -> StorageSizeDisplay(String.format("%.1f", mb), "MB")
        kb >= 1.0 -> StorageSizeDisplay(String.format("%.0f", kb), "KB")
        else -> StorageSizeDisplay("$this", "B")
    }
}
