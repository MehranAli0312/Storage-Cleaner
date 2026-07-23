package com.example.alldoccompose.domain.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.alldoccompose.R

enum class JunkCategoryType(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val isExpandable: Boolean = false,
) {
    JUNK(R.string.junk_files, R.drawable.ic_delete, isExpandable = true),
    TEMP(R.string.temporary_files, R.drawable.ic_files, isExpandable = true),
    CACHE(R.string.cache_files, R.drawable.ic_cache_files, isExpandable = true),
    APK(R.string.apk_cache_files, R.drawable.ic_apk_cache, isExpandable = true),
    RESIDUAL(R.string.residuals_files, R.drawable.ic_files, isExpandable = true),
    EMPTY_FOLDERS(R.string.empty_folders, R.drawable.ic_files, isExpandable = true);

    companion object {
        val displayOrder = listOf(JUNK, TEMP, CACHE, APK, RESIDUAL, EMPTY_FOLDERS)
    }
}
