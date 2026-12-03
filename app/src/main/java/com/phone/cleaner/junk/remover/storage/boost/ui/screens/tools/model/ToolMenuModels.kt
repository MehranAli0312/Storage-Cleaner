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

val toolMenuItems: List<ToolMenuItem> = listOf(
    ToolMenuItem(
        titleRes = R.string.wa_cleaner,
        subtitleRes = R.string.wa_cleaner_desc,
        route = NavRoute.WACleanerScreenRoute.route,
        featureName = "wa_cleaner",
        glyphRes = R.drawable.ic_tool_glyph_wa_cleaner,
        palette = Icon3DPalette.Mint,
    ),
    ToolMenuItem(
        titleRes = R.string.dup_audios,
        subtitleRes = R.string.tool_remove_duplicate_desc,
        route = NavRoute.DuplicateAudioScreenRoute.route,
        featureName = "duplicate_audios",
        glyphRes = R.drawable.ic_tool_glyph_remove_duplicate,
        palette = Icon3DPalette.Rose,
    ),
    ToolMenuItem(
        titleRes = R.string.contact_duplicate_emails,
        subtitleRes = R.string.tool_duplicate_emails_desc,
        route = NavRoute.ContactDuplicateEmailsScreenRoute.route,
        featureName = "duplicate_emails",
        glyphRes = R.drawable.ic_tool_glyph_duplicate_emails,
        palette = Icon3DPalette.Violet,
    ),
    ToolMenuItem(
        titleRes = R.string.tool_app_cleaning,
        subtitleRes = R.string.app_uninstaller_desc,
        route = NavRoute.AppCleanerScreenRoute.route,
        featureName = "app_cleaner",
        glyphRes = R.drawable.ic_tool_glyph_app_manager,
        palette = Icon3DPalette.Coral,
    ),
    ToolMenuItem(
        titleRes = R.string.contacts,
        subtitleRes = R.string.contacts_subtitle,
        route = NavRoute.ContactsScreenRoute.route,
        featureName = "contacts",
        glyphRes = R.drawable.ic_tool_glyph_contacts,
        palette = Icon3DPalette.Teal,
    ),
    ToolMenuItem(
        titleRes = R.string.tool_internet_speed,
        subtitleRes = R.string.tool_internet_speed_desc,
        route = NavRoute.InternetSpeedTestScreenRoute.route,
        featureName = "internet_speed",
        glyphRes = R.drawable.ic_tool_glyph_internet_speed,
        palette = Icon3DPalette.Sky,
    ),
)
