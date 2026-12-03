package com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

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

    data object AiSmartItem : BottomNavItem(
        title = R.string.item_ai_smart,
        icon = R.drawable.ai_sort,
        iconFilled = R.drawable.ai_sort_filled,
        route = NavRoute.AiSmartScreenRoute.route
    )

    data object SwipeItem : BottomNavItem(
        title = R.string.item_swipe,
        icon = R.drawable.ic_swipe,
        iconFilled = R.drawable.ic_swipe_filled,
        route = NavRoute.SwipeGalleryScreenRoute.route
    )

    data object CompressItem : BottomNavItem(
        title = R.string.compress,
        icon = R.drawable.bottom_compress,
        iconFilled = R.drawable.bottom_compress_filled,
        route = NavRoute.CompressGraphRoute.route
    )

    data object ToolItem : BottomNavItem(
        title = R.string.item_tool,
        icon = R.drawable.bottom_tool,
        iconFilled = R.drawable.bottom_tool_fill,
        route = NavRoute.ToolsScreenRoute.route
    )

    companion object {

        val ordered: List<BottomNavItem> = listOf(
            HomeItem,
            AiSmartItem,
            SwipeItem,
            CompressItem,
            ToolItem,
        )

        val tabIndices: Map<String, Int> =
            ordered.withIndex().associate { (index, item) -> item.route to index }
    }
}
