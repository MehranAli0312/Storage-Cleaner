package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.phone.cleaner.junk.remover.storage.boost.ui.common.addScreenWithTransitions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.InScreenBottomBarHost
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.PhotoCompressPreviewScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.PhotoCompressScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.PhotoCompressSuccessScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.CompressDashboardScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.VideoCompressPreviewScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.VideoCompressSuccessScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.VideosCompressScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import org.koin.androidx.compose.koinViewModel

fun addPhotoCompressGraph(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.navigation(
        route = NavRoute.CompressGraphRoute.route,
        startDestination = NavRoute.CompressDashboardScreenRoute.route,
    ) {
        addScreenWithTransitions(
            route = NavRoute.CompressDashboardScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            val videoVm: VideoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            InScreenBottomBarHost(destination = entry.destination) {
                CompressDashboardScreen(
                    navController = navController,
                    photoVm = vm,
                    videoVm = videoVm,
                )
            }
        }
        addScreenWithTransitions(
            route = NavRoute.PhotoCompressScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            PhotoCompressScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.VideosCompressScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: VideoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            VideosCompressScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.PhotoCompressPreviewScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            PhotoCompressPreviewScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.PhotoCompressSuccessScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            PhotoCompressSuccessScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.VideoCompressPreviewScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: VideoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            VideoCompressPreviewScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.VideoCompressSuccessScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.CompressGraphRoute.route)
            }
            val vm: VideoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            VideoCompressSuccessScreen(navController = navController, vm = vm)
        }
    }
}