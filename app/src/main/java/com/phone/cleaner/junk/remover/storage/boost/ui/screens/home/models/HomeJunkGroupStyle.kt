package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd

@Immutable
data class HomeJunkGroupStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
    val accent: Color,
)

val JunkCategoryGroup.homeStyle: HomeJunkGroupStyle
    get() = when (this) {
        JunkCategoryGroup.SAFE_TO_CLEAN -> HomeJunkGroupStyle(
            titleRes = R.string.junk_files,
            glyphRes = R.drawable.ic_hero_glyph_junk,
            palette = Icon3DPalette.Amber,
            accent = Icon3DAmberEnd,
        )

        JunkCategoryGroup.AUTO_CLEAN -> HomeJunkGroupStyle(
            titleRes = R.string.cache_files,
            glyphRes = R.drawable.ic_hero_glyph_cache,
            palette = Icon3DPalette.Sky,
            accent = Icon3DSkyStart,
        )

        JunkCategoryGroup.REVIEW_FIRST -> HomeJunkGroupStyle(
            titleRes = R.string.junk_group_review_first,
            glyphRes = R.drawable.ic_hero_glyph_apk,
            palette = Icon3DPalette.Violet,
            accent = Icon3DVioletEnd,
        )
    }
