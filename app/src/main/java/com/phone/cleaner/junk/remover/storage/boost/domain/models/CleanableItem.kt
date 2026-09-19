package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

data class CleanableItem(
    val id: String,
    val title: String,
    val sizeBytes: Long,
    val icon: Drawable? = null,
    val isInstalledApk: Boolean? = null,
    val cleanEmptyDescendantsOnly: Boolean = false,
)
