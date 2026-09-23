package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable

@Immutable
internal data class DuplicateCategoryItem(
    val category: DuplicateCategory,
    val status: DuplicateCategoryStatus,
) {
    val reclaimableBytes: Long
        get() = (status as? DuplicateCategoryStatus.Found)?.reclaimableBytes ?: 0L
    val extraCopies: Int
        get() = (status as? DuplicateCategoryStatus.Found)?.extraCopies ?: 0
    val isScanning: Boolean get() = status == DuplicateCategoryStatus.Scanning
}
