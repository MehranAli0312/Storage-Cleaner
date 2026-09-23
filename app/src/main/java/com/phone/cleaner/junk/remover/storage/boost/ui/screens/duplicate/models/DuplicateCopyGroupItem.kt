package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileTypeStyle

@Immutable
internal data class DuplicateCopyGroupItem(
    val best: DuplicateCopy,
    val others: List<DuplicateCopy>,
    val style: FileTypeStyle,
    val totalBytes: Long,
    val reclaimableBytes: Long,
) {
    val key: String get() = best.path
    val copies: List<DuplicateCopy> get() = listOf(best) + others
    val otherPaths: List<String> get() = others.map { it.path }
}
