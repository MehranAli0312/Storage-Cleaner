package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

data class AppCache(
    val packageName: String,
    val appName: String,
    val cacheBytes: Long,
    val icon: Drawable? = null,
)
