package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.models.FeatureCardModel

data class ToolMenuSection(
    @param:StringRes @get:StringRes val titleRes: Int,
    val items: List<FeatureCardModel>,
)

/**
 * AI Cleaner is built and routed but kept out of the menu for now, so it stays in the list
 * and is filtered rather than deleted — the day it ships, the filter is the only line to go.
 */
private val mediaToolItems = listOf(
    FeatureCardModel(
        icon = R.drawable.ai_cleaner_feature,
        title = R.string.ai_cleaner,
        subtitle = R.string.ai_cleaner_desc,
        route = NavRoute.AiCleanerScreenRoute.route,
    ),
    FeatureCardModel(
        icon = R.drawable.wa_cleaner_feature,
        title = R.string.wa_cleaner,
        subtitle = R.string.wa_cleaner_desc,
        route = NavRoute.WACleanerScreenRoute.route,
    ),
    FeatureCardModel(
        icon = R.drawable.file_cleaner_feature,
        title = R.string.file_cleaner,
        subtitle = R.string.file_cleaner_desc,
        route = NavRoute.FileCleanerScreenRoute.route,
    ),
    FeatureCardModel(
        icon = R.drawable.remove_duplicate,
        title = R.string.tool_remove_duplicate,
        subtitle = R.string.tool_remove_duplicate_desc,
        route = NavRoute.RemoveDuplicateScreenRoute.route,
    ),
).filter {
    it.route != NavRoute.AiCleanerScreenRoute.route
}

/**
 * The menu, grouped by what the user is trying to deal with rather than by how the tools are
 * built. Someone whose phone feels slow looks under Apps; someone watching their bill looks
 * under Network — neither has to know which of these happen to read the same usage stats.
 */
val toolMenuSections: List<ToolMenuSection> = listOf(
    ToolMenuSection(
        titleRes = R.string.tools_section_media_files,
        items = mediaToolItems,
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_apps,
        items = listOf(
            FeatureCardModel(
                icon = R.drawable.app_cleaner_feature,
                title = R.string.app_cleaner,
                subtitle = R.string.app_cleaner_desc,
                route = NavRoute.AppCleanerScreenRoute.route,
            ),
            FeatureCardModel(
                icon = R.drawable.process_manager_feature,
                title = R.string.tool_process_manager,
                subtitle = R.string.tool_process_manager_desc,
                route = NavRoute.ProcessManagerScreenRoute.createRoute(),
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_battery,
        items = listOf(
            FeatureCardModel(
                icon = R.drawable.battery_manager,
                title = R.string.tool_battery_manager,
                subtitle = R.string.tool_battery_manager_desc,
                route = NavRoute.BatteryManagerScreenRoute.route,
            ),
            FeatureCardModel(
                icon = R.drawable.battery_drain,
                title = R.string.battery_usage,
                subtitle = R.string.tool_battery_usage_desc,
                route = NavRoute.BatteryUsageScreenRoute.route,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_activity,
        items = listOf(
            // The same ranked list twice, locked to a different figure each time. Two cards
            // rather than one screen with a picker: the user already knows which of the two
            // questions they came to ask.
            FeatureCardModel(
                icon = R.drawable.screen_time,
                title = R.string.screen_time,
                subtitle = R.string.tool_screen_time_desc,
                route = NavRoute.AppActivityDetailsScreenRoute.createRoute(
                    AppUsageMetric.SCREEN_TIME,
                ),
            ),
            FeatureCardModel(
                icon = R.drawable.notification_stats,
                title = R.string.tool_notification_stats,
                subtitle = R.string.tool_notification_stats_desc,
                route = NavRoute.AppActivityDetailsScreenRoute.createRoute(
                    AppUsageMetric.NOTIFICATIONS,
                ),
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_network,
        items = listOf(
            FeatureCardModel(
                icon = R.drawable.data_usage,
                title = R.string.tool_data_usage,
                subtitle = R.string.tool_data_usage_desc,
                route = NavRoute.DataUsageScreenRoute.route,
            ),
            FeatureCardModel(
                icon = R.drawable.internet_speed_test_icon,
                title = R.string.tool_internet_speed,
                subtitle = R.string.tool_internet_speed_desc,
                route = NavRoute.InternetSpeedTestScreenRoute.route,
            ),
        ),
    ),
    ToolMenuSection(
        titleRes = R.string.tools_section_calendar,
        items = listOf(
            FeatureCardModel(
                icon = R.drawable.calendar_cleaner,
                title = R.string.tool_calendar_cleaner,
                subtitle = R.string.tool_calendar_cleaner_desc,
                route = NavRoute.CalendarCleanerScreenRoute.route,
            ),
        ),
    ),
)
