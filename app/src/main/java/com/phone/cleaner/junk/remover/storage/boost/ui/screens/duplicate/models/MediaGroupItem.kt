package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

@Immutable
internal data class MediaGroupItem(
    val best: MediaFile,
    val others: List<MediaFile>,
    val totalBytes: Long,
    val reclaimableBytes: Long,
) {
    val key: String get() = best.path
    val files: List<MediaFile> get() = listOf(best) + others
    val otherPaths: List<String> get() = others.map { it.path }
}

internal fun List<DuplicateGroup>.toMediaGroupItems(): List<MediaGroupItem> =
    mapNotNull { group ->
        val best = group.files.maxByOrNull { it.sizeInBytes } ?: return@mapNotNull null
        val others = group.files.filter { it.path != best.path }
        MediaGroupItem(
            best = best,
            others = others,
            totalBytes = group.totalSizeInBytes,
            reclaimableBytes = others.sumOf { it.sizeInBytes },
        )
    }.sortedByDescending { it.reclaimableBytes }
