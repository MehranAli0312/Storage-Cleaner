package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.annotation.PluralsRes
import com.phone.cleaner.junk.remover.storage.boost.R

internal enum class MediaGroupKind(@PluralsRes val itemCountRes: Int) {
    PHOTO(R.plurals.wa_image_count),
    VIDEO(R.plurals.wa_video_count),
}
