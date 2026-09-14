package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val DuplicateGroupSpacing = 16.dp
private val DuplicateRowSpacing = 8.dp

internal fun duplicateRowTopSpacing(
    groupIndex: Int,
    rowIndex: Int,
    hasLeadingItem: Boolean,
): Dp = when {
    rowIndex > 0 -> DuplicateRowSpacing
    groupIndex > 0 || hasLeadingItem -> DuplicateGroupSpacing
    else -> 0.dp
}
