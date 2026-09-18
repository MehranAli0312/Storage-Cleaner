package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

data class BrowserApp(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
)
