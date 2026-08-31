package com.phone.cleaner.junk.remover.storage.boost.util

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
