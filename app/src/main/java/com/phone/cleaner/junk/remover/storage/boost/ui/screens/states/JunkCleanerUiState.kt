package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType

data class JunkCleanerUiState(
    val categories: List<JunkCategory> = JunkCategoryType.displayOrder.map { JunkCategory(type = it) },
    val isScanning: Boolean = false,
    val isCleaning: Boolean = false,
    val lastFreedBytes: Long = 0L,
) {
    val totalSelectedSizeBytes: Long
        get() = categories.sumOf { it.selectedSizeBytes }

    val hasSelectedItems: Boolean
        get() = categories.any { it.selectedIds.isNotEmpty() }

    val isActionInProgress: Boolean
        get() = isScanning || isCleaning

    fun category(type: JunkCategoryType): JunkCategory =
        categories.first { it.type == type }
}
