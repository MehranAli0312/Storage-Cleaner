package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType

data class JunkCleanerUiState(
    val categories: List<JunkCategory> = JunkCategoryType.displayOrder.map { JunkCategory(type = it) },
    val isScanning: Boolean = false,
    val scanProgress: Int = 0,
    val hasAutomationAccess: Boolean = false,
    val isCleaning: Boolean = false,
    val lastFreedBytes: Long = 0L,
    val cleaningStage: JunkCleaningStage? = null,
) {
    val hasSelectedBrowserData: Boolean
        get() = categories.any { it.type == JunkCategoryType.BROWSER_DATA && it.selectedIds.isNotEmpty() }

    val totalSelectedSizeBytes: Long
        get() = categories.sumOf { it.selectedSizeBytes }

    val totalSelectedCount: Int
        get() = categories.sumOf { it.selectedIds.size }

    val hasSelectedItems: Boolean
        get() = categories.any { it.selectedIds.isNotEmpty() }

    fun category(type: JunkCategoryType): JunkCategory =
        categories.first { it.type == type }
}
