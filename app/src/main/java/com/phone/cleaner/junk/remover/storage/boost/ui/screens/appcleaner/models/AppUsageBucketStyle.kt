package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd

@Immutable
data class AppUsageBucketStyle(
    @param:StringRes @get:StringRes val labelRes: Int,
    val accent: Color,
)

val AppUsageBucket.style: AppUsageBucketStyle
    get() = when (this) {
        AppUsageBucket.ACTIVE -> AppUsageBucketStyle(R.string.am_bucket_active, Green)
        AppUsageBucket.RARE -> AppUsageBucketStyle(R.string.am_bucket_rare, Icon3DAmberEnd)
        AppUsageBucket.UNUSED -> AppUsageBucketStyle(R.string.am_bucket_unused, Icon3DRoseEnd)
    }
