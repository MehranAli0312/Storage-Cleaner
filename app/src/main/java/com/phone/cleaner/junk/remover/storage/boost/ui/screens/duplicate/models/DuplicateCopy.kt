package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.runtime.Immutable

@Immutable
internal data class DuplicateCopy(
    val path: String,
    val name: String,
    val folderName: String?,
    val sizeInBytes: Long,
    val dateLabel: String,
)
