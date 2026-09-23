package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

data class CleanerSuccessItem(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int,
    val route: String = "",
    @param:DrawableRes @get:DrawableRes val glyphRes: Int = iconRes,
    val palette: Icon3DPalette = Icon3DPalette.Sky,
)

val successItems = listOf(
    CleanerSuccessItem(
        iconRes = R.drawable.wa_cleaner_feature,
        titleRes = R.string.wa_cleaner,
        descriptionRes = R.string.wa_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.WACleanerScreenRoute.route,
        glyphRes = R.drawable.ic_tool_glyph_wa_cleaner,
        palette = Icon3DPalette.Mint,
    ),
    CleanerSuccessItem(
        iconRes = R.drawable.file_cleaner_feature,
        titleRes = R.string.file_cleaner,
        descriptionRes = R.string.file_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.FileCleanerScreenRoute.route,
        glyphRes = R.drawable.ic_tool_glyph_file_cleaner,
        palette = Icon3DPalette.Sky,
    ),
    CleanerSuccessItem(
        iconRes = R.drawable.app_cleaner_feature,
        titleRes = R.string.app_cleaner,
        descriptionRes = R.string.app_cleaner_desc,
        actionRes = R.string.go,
        route = NavRoute.AppCleanerScreenRoute.route,
        glyphRes = R.drawable.ic_tool_glyph_app_manager,
        palette = Icon3DPalette.Coral,
    ),
)
