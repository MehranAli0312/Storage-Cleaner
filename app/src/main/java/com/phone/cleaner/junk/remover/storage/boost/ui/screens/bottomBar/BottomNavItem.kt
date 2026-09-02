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
        icon = R.drawable.bottom_ai,
        iconFilled = R.drawable.bottom_ai_filled,
        route = NavRoute.AiSmartScreenRoute.route
    )

    data object CompressItem : BottomNavItem(
        title = R.string.compress,
        icon = R.drawable.bottom_compress,
        iconFilled = R.drawable.bottom_compress_filled,
        route = NavRoute.CompressGraphRoute.route
    )

    data object ContactItem : BottomNavItem(
        title = R.string.contacts,
        icon = R.drawable.bottom_contact,
        iconFilled = R.drawable.bottom_contact_filled,
        route = NavRoute.ContactsScreenRoute.route
    )

    data object ToolItem : BottomNavItem(
        title = R.string.item_tool,
        icon = R.drawable.bottom_tool,
        iconFilled = R.drawable.bottom_tool_fill,
        route = NavRoute.ToolsScreenRoute.route
    )

    companion object {

        /**
         * The bar, left to right.
         *
         * The tab switch animation reads its direction off this order, so the bar and the
         * slide cannot disagree about which tab sits to the left of which — they are the
         * same list rather than two lists that have to be kept in step.
         */
        val ordered: List<BottomNavItem> = listOf(
            HomeItem,
            AiSmartItem,
            CompressItem,
            ContactItem,
            ToolItem,
        )

        /**
         * Route to the tab it belongs to.
         *
         * Compress is a nested graph rather than a single screen, so what is listed here is
         * the graph route; the screens inside it are matched through their parent hierarchy
         * rather than by being enumerated one by one.
         */
        val tabIndices: Map<String, Int> =
            ordered.withIndex().associate { (index, item) -> item.route to index }
    }
}
