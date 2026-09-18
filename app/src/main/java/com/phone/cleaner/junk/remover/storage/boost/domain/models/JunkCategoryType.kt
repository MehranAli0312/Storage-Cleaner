package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class JunkCategoryType(
    @param:StringRes @get:StringRes val titleRes: Int,
    val isExpandable: Boolean = false,
    val requiresAutomationAccess: Boolean = false,
    val showsSize: Boolean = true,
    val isSelectedByDefault: Boolean = true,
    @param:StringRes @get:StringRes val subtitleRes: Int? = null,
) {
    JUNK(R.string.junk_files, isExpandable = true),
    TEMP(R.string.temporary_files, isExpandable = true),
    CACHE(R.string.cache_files, isExpandable = true),
    APP_CACHE(R.string.app_cache, isExpandable = true, requiresAutomationAccess = true),
    BROWSER_DATA(
        R.string.browser_data,
        isExpandable = true,
        requiresAutomationAccess = true,
        showsSize = false,
        isSelectedByDefault = false,
        subtitleRes = R.string.browser_data_subtitle,
    ),
    INSTALLED_APK(R.string.installed_apks, isExpandable = true),
    UNINSTALLED_APK(R.string.uninstalled_apks, isExpandable = true),
    RESIDUAL(R.string.residuals_files, isExpandable = true),
    EMPTY_FOLDERS(R.string.empty_folders, isExpandable = true);

    companion object {
        val displayOrder = listOf(
            JUNK,
            TEMP,
            CACHE,
            APP_CACHE,
            BROWSER_DATA,
            INSTALLED_APK,
            UNINSTALLED_APK,
            RESIDUAL,
            EMPTY_FOLDERS,
        )
    }
}
