package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

data class ToolMenuItem(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val subtitleRes: Int,
    val route: String,
    val featureName: String,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
)

data class ToolMenuSection(
    @param:StringRes @get:StringRes val titleRes: Int,
    val items: List<ToolMenuItem>,
)

val toolMenuSections: List<ToolMenuSection> = listOf(
    ToolMenuSection(
        titleRes = R.string.tools_section_media_files,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.wa_cleaner,
                subtitleRes = R.string.wa_cleaner_desc,
                route = NavRoute.WACleanerScreenRoute.route,
                featureName = "wa_cleaner",
                glyphRes = R.drawable.ic_tool_glyph_wa_cleaner,
                palette = Icon3DPalette.Mint,
            ),
            ToolMenuItem(
                titleRes = R.string.file_cleaner,
                subtitleRes = R.string.file_cleaner_desc,
                route = NavRoute.FileCleanerScreenRoute.route,
                featureName = "file_cleaner",
                glyphRes = R.drawable.ic_tool_glyph_file_cleaner,
                palette = Icon3DPalette.Sky,
            ),
            ToolMenuItem(
                titleRes = R.string.tool_remove_duplicate,
                subtitleRes = R.string.tool_remove_duplicate_desc,
                route = NavRoute.RemoveDuplicateScreenRoute.route,
                featureName = "remove_duplicate",
                glyphRes = R.drawable.ic_tool_glyph_remove_duplicate,
                palette = Icon3DPalette.Rose,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_apps,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.app_cleaner,
                subtitleRes = R.string.app_uninstaller_desc,
                route = NavRoute.AppCleanerScreenRoute.route,
                featureName = "app_cleaner",
                glyphRes = R.drawable.ic_tool_glyph_app_manager,
                palette = Icon3DPalette.Coral,
            ),
        ),
    ),
)
