package com.phone.cleaner.junk.remover.storage.boost.domain.models

import android.graphics.drawable.Drawable

/** One installed app's measured foreground usage for a single day. */
data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val foregroundTimeMs: Long,
    val usagePercent: Float,
)
