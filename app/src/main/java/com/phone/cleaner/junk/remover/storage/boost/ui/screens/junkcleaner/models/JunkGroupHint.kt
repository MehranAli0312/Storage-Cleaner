package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup

@get:StringRes
val JunkCategoryGroup.hintRes: Int
    get() = when (this) {
        JunkCategoryGroup.SAFE_TO_CLEAN -> R.string.junk_group_safe_hint
        JunkCategoryGroup.AUTO_CLEAN -> R.string.junk_group_auto_hint
        JunkCategoryGroup.REVIEW_FIRST -> R.string.junk_group_review_hint
    }

@get:StringRes
val JunkCategoryGroup.legendRes: Int
    get() = when (this) {
        JunkCategoryGroup.SAFE_TO_CLEAN -> R.string.junk_legend_safe
        JunkCategoryGroup.AUTO_CLEAN -> R.string.junk_legend_auto
        JunkCategoryGroup.REVIEW_FIRST -> R.string.junk_legend_review
    }
