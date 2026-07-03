package com.example.alldoccompose.domain.models

import android.graphics.drawable.Drawable

data class CleanableItem(
    val id: String,
    val title: String,
    val sizeBytes: Long,
    val icon: Drawable? = null,
    val isInstalledApk: Boolean? = null,
)
