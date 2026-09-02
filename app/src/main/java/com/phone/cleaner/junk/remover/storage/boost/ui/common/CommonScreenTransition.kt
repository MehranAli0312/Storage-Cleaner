package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.BottomNavItem

/**
 * A screen that slides in from the side, in the direction the move actually went.
 *
 * A push onto the stack always reads as forward — in from the right, out to the left — and
 * the back that undoes it reverses it. A bottom-bar tab switch is neither: it is sideways
 * movement along a row the user can see, so the slide has to follow the row. Tapping a tab
 * to the right of the current one moves the content left, and tapping one to the left has
 * to move it back the other way, or the bar and the animation are telling the user two
 * different things about where they just went.
 *
 * [tabIndexMap] carries that row. It defaults to the bar's own order rather than being
 * opt-in per destination, because the direction of a tab switch is decided by *both* ends
 * of it: the screen sliding out resolves it too, and a destination that had been left out
 * of the map would slide out one way while the arriving screen slid in the other.
 */
fun NavGraphBuilder.addScreenWithTransitions(
    enterDuration: Int = 700,
    exitDuration: Int = 700,
    popEnterDuration: Int = 700,
    popExitDuration: Int = 700,
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    tabIndexMap: Map<String, Int>? = BottomNavItem.tabIndices,
    contentBack: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(
        route = route,
        arguments = arguments,
        enterTransition = {
            val direction = resolveSlideDirection(
                from = initialState.destination,
                to = targetState.destination,
                tabIndexMap = tabIndexMap,
                defaultDirection = AnimatedContentTransitionScope.SlideDirection.Left
            )
            slideIntoContainer(direction, animationSpec = tween(enterDuration))
        },
        exitTransition = {
            val direction = resolveSlideDirection(
                from = initialState.destination,
                to = targetState.destination,
                tabIndexMap = tabIndexMap,
                defaultDirection = AnimatedContentTransitionScope.SlideDirection.Left
            )
            slideOutOfContainer(direction, animationSpec = tween(exitDuration))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(popEnterDuration)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(popExitDuration)
            )
        },
        content = contentBack
    )
}

private fun resolveSlideDirection(
    from: NavDestination?,
    to: NavDestination?,
    tabIndexMap: Map<String, Int>?,
    defaultDirection: AnimatedContentTransitionScope.SlideDirection
): AnimatedContentTransitionScope.SlideDirection {
    if (tabIndexMap == null) return defaultDirection
    val fromIndex = from.tabIndexIn(tabIndexMap) ?: return defaultDirection
    val toIndex = to.tabIndexIn(tabIndexMap) ?: return defaultDirection

    return when {
        toIndex > fromIndex -> AnimatedContentTransitionScope.SlideDirection.Left
        toIndex < fromIndex -> AnimatedContentTransitionScope.SlideDirection.Right
        // Both ends are the same tab, so this is a push within it rather than a move along
        // the bar. The tab order has nothing to say about that one, and answering anyway is
        // what would send a forward push sliding backwards.
        else -> defaultDirection
    }
}

/**
 * Which tab a destination sits under, resolved the way the bar resolves its own selection.
 *
 * A tab is not always a single screen — Compress is a nested graph — so a destination's own
 * route can be in no map while it is plainly inside a tab. Walking up the hierarchy finds
 * the graph above it, which is what makes leaving a tab from three screens deep slide the
 * same way as leaving it from the top.
 */
private fun NavDestination?.tabIndexIn(tabIndexMap: Map<String, Int>): Int? =
    this?.hierarchy?.firstNotNullOfOrNull { tabIndexMap[it.route] }
