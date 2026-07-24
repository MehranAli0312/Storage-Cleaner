package com.example.alldoccompose.util

enum class AppManagerSortOption {
    SIZE,
    USAGE,
}

fun <T> List<T>.sortedByAppManagerOption(
    option: AppManagerSortOption,
    sizeSelector: (T) -> Long,
    usageSelector: (T) -> Long,
): List<T> = when (option) {
    AppManagerSortOption.SIZE -> sortedByDescending(sizeSelector)
    AppManagerSortOption.USAGE -> sortedByDescending(usageSelector)
}
