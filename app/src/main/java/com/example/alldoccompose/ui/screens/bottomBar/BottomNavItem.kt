package com.example.alldoccompose.ui.screens.bottomBar

import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute


sealed class BottomNavItem(
    val title: Int,
    val icon: Int,
    val iconFilled: Int,
    val route: String
) {
    data object HomeItem : BottomNavItem(
        title = R.string.item_home,
        icon = R.drawable.bottom_home,
        iconFilled = R.drawable.bottom_home_filled,
        route = NavRoute.HomeScreenRoute.route
    )

    data object RecentItem : BottomNavItem(
        title = R.string.item_tool,
        icon = R.drawable.bottom_tool,
        iconFilled = R.drawable.bottom_tool_fill,
        route = NavRoute.ToolsScreenRoute.route
    )

    data object BookmarkItem : BottomNavItem(
        title = R.string.item_settings,
        icon = R.drawable.bottom_setting,
        iconFilled = R.drawable.bottom_setting_fill,
        route = NavRoute.SettingScreenRoute.route
    )
}
