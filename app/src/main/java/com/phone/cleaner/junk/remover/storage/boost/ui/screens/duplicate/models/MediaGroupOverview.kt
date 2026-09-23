package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

private const val HERO_STACK_SIZE = 3

@Immutable
internal data class MediaGroupOverview(
    val groupCount: Int,
    val fileCount: Int,
    val totalBytes: Long,
    val reclaimableBytes: Long,
    val stackFiles: List<MediaFile>,
)

internal fun List<MediaGroupItem>.toOverview(): MediaGroupOverview = MediaGroupOverview(
    groupCount = size,
    fileCount = sumOf { it.others.size + 1 },
    totalBytes = sumOf { it.totalBytes },
    reclaimableBytes = sumOf { it.reclaimableBytes },
    stackFiles = take(HERO_STACK_SIZE).map { it.best },
)
