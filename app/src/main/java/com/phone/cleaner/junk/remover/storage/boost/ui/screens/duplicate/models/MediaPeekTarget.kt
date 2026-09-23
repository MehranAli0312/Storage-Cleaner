package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

@Immutable
internal data class MediaPeekTarget(
    val file: MediaFile,
    val group: MediaGroupItem,
) {
    val isBest: Boolean get() = file.path == group.best.path
}
