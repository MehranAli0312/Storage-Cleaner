package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/**
 * [tabIndexMap] — optional map of route → tab index for bottom nav tabs.
 * When both source and target routes exist in this map, slide direction is
 * determined by comparing indices (higher index = slide Left, lower = slide Right).
 */
fun NavGraphBuilder.addScreenWithTransitions(
    enterDuration: Int = 700,
    exitDuration: Int = 700,
    popEnterDuration: Int = 700,
    popExitDuration: Int = 700,
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    tabIndexMap: Map<String, Int>? = null,
    contentBack: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(
        route = route,
        arguments = arguments,
        enterTransition = {
            val direction = resolveSlideDirection(
                from = initialState.destination.route,
                to = targetState.destination.route,
                tabIndexMap = tabIndexMap,
                defaultDirection = AnimatedContentTransitionScope.SlideDirection.Left
            )
            slideIntoContainer(direction, animationSpec = tween(enterDuration))
        },
        exitTransition = {
            val direction = resolveSlideDirection(
                from = initialState.destination.route,
                to = targetState.destination.route,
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
    from: String?,
    to: String?,
    tabIndexMap: Map<String, Int>?,
    defaultDirection: AnimatedContentTransitionScope.SlideDirection
): AnimatedContentTransitionScope.SlideDirection {
    if (tabIndexMap != null && from != null && to != null) {
        val fromIndex = tabIndexMap[from]
        val toIndex = tabIndexMap[to]
        if (fromIndex != null && toIndex != null) {
            return if (toIndex > fromIndex)
                AnimatedContentTransitionScope.SlideDirection.Left
            else
                AnimatedContentTransitionScope.SlideDirection.Right
        }
    }
    return defaultDirection
}