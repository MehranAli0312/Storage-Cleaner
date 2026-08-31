package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class JunkCategory(
    val type: JunkCategoryType,
    val items: List<CleanableItem> = emptyList(),
    val isExpanded: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
) {
    val totalSizeBytes: Long
        get() = items.sumOf { it.sizeBytes }

    val selectedSizeBytes: Long
        get() = items.filter { it.id in selectedIds }.sumOf { it.sizeBytes }

    val isAllSelected: Boolean
        get() = items.isNotEmpty() && selectedIds.size == items.size
}
