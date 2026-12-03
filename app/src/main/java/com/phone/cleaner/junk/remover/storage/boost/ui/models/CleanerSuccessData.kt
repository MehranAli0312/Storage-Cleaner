package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

data class CleanerSuccessItem(
    val titleRes: Int,
    val descriptionRes: Int,
    val route: String,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
)

val successItems = listOf(
    CleanerSuccessItem(
        titleRes = R.string.wa_cleaner,
        descriptionRes = R.string.wa_cleaner_desc,
        route = NavRoute.WACleanerScreenRoute.route,
        glyphRes = R.drawable.ic_tool_glyph_wa_cleaner,
        palette = Icon3DPalette.Mint,
    ),
    CleanerSuccessItem(
        titleRes = R.string.dup_audios,
        descriptionRes = R.string.tool_remove_duplicate_desc,
        route = NavRoute.DuplicateAudioScreenRoute.route,
        glyphRes = R.drawable.ic_tool_glyph_remove_duplicate,
        palette = Icon3DPalette.Rose,
    ),
)
