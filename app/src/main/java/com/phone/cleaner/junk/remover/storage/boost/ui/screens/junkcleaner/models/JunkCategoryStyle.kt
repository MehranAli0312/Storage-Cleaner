package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Immutable
data class JunkCategoryStyle(
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
)

val JunkCategoryType.style: JunkCategoryStyle
    get() = when (this) {
        JunkCategoryType.JUNK -> JunkCategoryStyle(R.drawable.ic_hero_glyph_junk, Icon3DPalette.Amber)
        JunkCategoryType.TEMP -> JunkCategoryStyle(R.drawable.ic_file_old_clock, Icon3DPalette.Coral)
        JunkCategoryType.THUMBNAIL -> JunkCategoryStyle(R.drawable.ic_wa_glyph_image, Icon3DPalette.Rose)
        JunkCategoryType.CACHE -> JunkCategoryStyle(R.drawable.ic_hero_glyph_cache, Icon3DPalette.Sky)
        JunkCategoryType.RESIDUAL -> JunkCategoryStyle(R.drawable.ic_hero_glyph_storage, Icon3DPalette.Teal)
        JunkCategoryType.EMPTY_FOLDERS -> JunkCategoryStyle(R.drawable.ic_junk_glyph_folder, Icon3DPalette.Indigo)
        JunkCategoryType.APP_CACHE -> JunkCategoryStyle(R.drawable.ic_hero_glyph_cache, Icon3DPalette.Ocean)
        JunkCategoryType.BROWSER_DATA -> JunkCategoryStyle(R.drawable.ic_hero_glyph_browser, Icon3DPalette.Teal)
        JunkCategoryType.INSTALLED_APK -> JunkCategoryStyle(R.drawable.ic_hero_glyph_apk, Icon3DPalette.Violet)
        JunkCategoryType.UNINSTALLED_APK -> JunkCategoryStyle(R.drawable.ic_hero_glyph_apk, Icon3DPalette.Rose)
    }
