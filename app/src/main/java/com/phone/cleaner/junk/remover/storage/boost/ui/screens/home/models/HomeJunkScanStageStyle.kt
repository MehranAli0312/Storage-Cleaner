package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkScanStage
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Immutable
data class HomeJunkScanStageStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val descriptionRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
)

val JunkScanStage.homeStyle: HomeJunkScanStageStyle
    get() = when (this) {
        JunkScanStage.STORAGE_FILES -> HomeJunkScanStageStyle(
            titleRes = R.string.home_hero_stage_storage_title,
            descriptionRes = R.string.home_hero_stage_storage_desc,
            glyphRes = R.drawable.ic_hero_glyph_storage,
            palette = Icon3DPalette.Teal,
        )

        JunkScanStage.APP_CACHE -> HomeJunkScanStageStyle(
            titleRes = R.string.app_cache,
            descriptionRes = R.string.home_hero_stage_app_cache_desc,
            glyphRes = R.drawable.ic_hero_glyph_cache,
            palette = Icon3DPalette.Sky,
        )

        JunkScanStage.BROWSER_DATA -> HomeJunkScanStageStyle(
            titleRes = R.string.browser_data,
            descriptionRes = R.string.home_hero_stage_browser_desc,
            glyphRes = R.drawable.ic_hero_glyph_browser,
            palette = Icon3DPalette.Indigo,
        )
    }
