package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class JunkCategoryType(
    @param:StringRes @get:StringRes val titleRes: Int,
    val isExpandable: Boolean = false,
) {
    JUNK(R.string.junk_files, isExpandable = true),
    TEMP(R.string.temporary_files, isExpandable = true),
    CACHE(R.string.cache_files, isExpandable = true),
    APK(R.string.apk_cache_files, isExpandable = true),
    RESIDUAL(R.string.residuals_files, isExpandable = true),
    EMPTY_FOLDERS(R.string.empty_folders, isExpandable = true);

    companion object {
        val displayOrder = listOf(JUNK, TEMP, CACHE, APK, RESIDUAL, EMPTY_FOLDERS)
    }
}
