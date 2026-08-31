package com.phone.cleaner.junk.remover.storage.boost.util

enum class CleanerSortOption {
    SIZE,
    DATE,
}

fun <T> List<T>.sortedByCleanerOption(
    option: CleanerSortOption,
    sizeSelector: (T) -> Long,
    dateSelector: (T) -> Long,
): List<T> = when (option) {
    CleanerSortOption.SIZE -> sortedByDescending(sizeSelector)
    CleanerSortOption.DATE -> sortedByDescending(dateSelector)
}
