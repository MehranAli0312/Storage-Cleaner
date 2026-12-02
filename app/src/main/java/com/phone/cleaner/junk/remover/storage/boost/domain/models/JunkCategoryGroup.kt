package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class JunkCategoryGroup(
    @param:StringRes @get:StringRes val titleRes: Int,
    val isSelectedByDefault: Boolean,
) {
    SAFE_TO_CLEAN(R.string.junk_group_safe_to_clean, isSelectedByDefault = false),
    AUTO_CLEAN(R.string.junk_group_auto_clean, isSelectedByDefault = false),
    REVIEW_FIRST(R.string.junk_group_review_first, isSelectedByDefault = false),
}
