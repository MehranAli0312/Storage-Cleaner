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

    data object CompressItem : BottomNavItem(
        title = R.string.compress,
        icon = R.drawable.media_compressor,
        iconFilled = R.drawable.media_compressor,
        route = NavRoute.CompressGraphRoute.route
    )

    data object ContactItem : BottomNavItem(
        title = R.string.contacts,
        icon = R.drawable.ic_contact,
        iconFilled = R.drawable.ic_contact,
        route = NavRoute.ContactsScreenRoute.route
    )

    data object ToolItem : BottomNavItem(
        title = R.string.item_tool,
        icon = R.drawable.bottom_tool,
        iconFilled = R.drawable.bottom_tool_fill,
        route = NavRoute.ToolsScreenRoute.route
    )
}
