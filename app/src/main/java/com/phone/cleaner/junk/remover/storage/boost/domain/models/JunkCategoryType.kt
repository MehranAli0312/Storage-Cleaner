package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class JunkCategoryType(
    @param:StringRes @get:StringRes val titleRes: Int,
    val group: JunkCategoryGroup,
    val isExpandable: Boolean = false,
    val requiresAutomationAccess: Boolean = false,
    val showsSize: Boolean = true,
    @param:StringRes @get:StringRes val subtitleRes: Int? = null,
    val requiresPro: Boolean = false,
) {
    JUNK(R.string.junk_files, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    TEMP(R.string.temporary_files, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    THUMBNAIL(R.string.thumbnails, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    CACHE(R.string.cache_files, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    RESIDUAL(R.string.residuals_files, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    EMPTY_FOLDERS(R.string.empty_folders, JunkCategoryGroup.SAFE_TO_CLEAN, isExpandable = true),
    APP_CACHE(
        R.string.app_cache,
        JunkCategoryGroup.AUTO_CLEAN,
        isExpandable = true,
        requiresAutomationAccess = true,
    ),
    BROWSER_DATA(
        R.string.browser_data,
        JunkCategoryGroup.AUTO_CLEAN,
        isExpandable = true,
        requiresAutomationAccess = true,
        showsSize = false,
        subtitleRes = R.string.browser_data_subtitle,
        requiresPro = true,
    ),
    INSTALLED_APK(R.string.installed_apks, JunkCategoryGroup.REVIEW_FIRST, isExpandable = true),
    UNINSTALLED_APK(R.string.uninstalled_apks, JunkCategoryGroup.REVIEW_FIRST, isExpandable = true);

    val isSelectedByDefault: Boolean
        get() = group.isSelectedByDefault

    val scanStage: JunkScanStage
        get() = when (this) {
            APP_CACHE -> JunkScanStage.APP_CACHE
            BROWSER_DATA -> JunkScanStage.BROWSER_DATA
            else -> JunkScanStage.STORAGE_FILES
        }

    companion object {
        val displayOrder = listOf(
            JUNK,
            TEMP,
            THUMBNAIL,
            CACHE,
            RESIDUAL,
            EMPTY_FOLDERS,
            APP_CACHE,
            BROWSER_DATA,
            INSTALLED_APK,
            UNINSTALLED_APK,
        )
    }
}
