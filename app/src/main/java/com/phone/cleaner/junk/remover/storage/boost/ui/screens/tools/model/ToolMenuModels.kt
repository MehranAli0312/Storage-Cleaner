package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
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
                subtitleRes = R.string.app_cleaner_desc,
                route = NavRoute.AppCleanerScreenRoute.route,
                featureName = "app_cleaner",
                glyphRes = R.drawable.ic_tool_glyph_app_manager,
                palette = Icon3DPalette.Coral,
            ),
            ToolMenuItem(
                titleRes = R.string.tool_process_manager,
                subtitleRes = R.string.tool_process_manager_desc,
                route = NavRoute.ProcessManagerScreenRoute.createRoute(),
                featureName = "hibernate",
                glyphRes = R.drawable.ic_tool_glyph_hibernate_apps,
                palette = Icon3DPalette.Indigo,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_battery,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.tool_battery_manager,
                subtitleRes = R.string.tool_battery_manager_desc,
                route = NavRoute.BatteryManagerScreenRoute.route,
                featureName = "battery_manager",
                glyphRes = R.drawable.ic_tool_glyph_battery_manager,
                palette = Icon3DPalette.Teal,
            ),
            ToolMenuItem(
                titleRes = R.string.battery_usage,
                subtitleRes = R.string.tool_battery_usage_desc,
                route = NavRoute.BatteryUsageScreenRoute.route,
                featureName = "battery_usage",
                glyphRes = R.drawable.ic_tool_glyph_battery_drain,
                palette = Icon3DPalette.Rose,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_activity,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.screen_time,
                subtitleRes = R.string.tool_screen_time_desc,
                route = NavRoute.AppActivityDetailsScreenRoute.createRoute(
                    AppUsageMetric.SCREEN_TIME,
                ),
                featureName = "screen_time",
                glyphRes = R.drawable.ic_tool_glyph_screen_time,
                palette = Icon3DPalette.Ocean,
            ),
            ToolMenuItem(
                titleRes = R.string.tool_notification_stats,
                subtitleRes = R.string.tool_notification_stats_desc,
                route = NavRoute.AppActivityDetailsScreenRoute.createRoute(
                    AppUsageMetric.NOTIFICATIONS,
                ),
                featureName = "notification_stats",
                glyphRes = R.drawable.ic_tool_glyph_notification_stats,
                palette = Icon3DPalette.Amber,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_network,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.tool_data_usage,
                subtitleRes = R.string.tool_data_usage_desc,
                route = NavRoute.DataUsageScreenRoute.route,
                featureName = "data_usage",
                glyphRes = R.drawable.ic_tool_glyph_data_usage,
                palette = Icon3DPalette.Violet,
            ),
            ToolMenuItem(
                titleRes = R.string.tool_internet_speed,
                subtitleRes = R.string.tool_internet_speed_desc,
                route = NavRoute.InternetSpeedTestScreenRoute.route,
                featureName = "internet_speed",
                glyphRes = R.drawable.ic_tool_glyph_internet_speed,
                palette = Icon3DPalette.Sky,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_calendar,
        items = listOf(
            ToolMenuItem(
                titleRes = R.string.tool_calendar_cleaner,
                subtitleRes = R.string.tool_calendar_cleaner_desc,
                route = NavRoute.CalendarCleanerScreenRoute.route,
                featureName = "calendar_cleaner",
                glyphRes = R.drawable.ic_tool_glyph_calendar_cleaner,
                palette = Icon3DPalette.Coral,
            ),
        ),
    ),
)
