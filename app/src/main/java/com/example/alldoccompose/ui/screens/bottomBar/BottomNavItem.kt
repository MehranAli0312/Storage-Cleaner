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
        icon = R.drawable.ic_files_inactive,
        iconFilled = R.drawable.ic_files_active,
        route = NavRoute.HomeScreenRoute.route
    )

    data object RecentItem : BottomNavItem(
        title = R.string.item_recent,
        icon = R.drawable.ic_recent_inactive,
        iconFilled = R.drawable.ic_recent_active,
        route = NavRoute.RecentScreenRoute.route
    )

    data object BookmarkItem : BottomNavItem(
        title = R.string.item_bookmark,
        icon = R.drawable.ic_bookmark_inactive,
        iconFilled = R.drawable.ic_bookmark_active,
        route = NavRoute.BookmarkScreenRoute.route
    )
}
