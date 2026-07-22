package com.example.alldoccompose.ui.graph

import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.example.alldoccompose.ui.common.addScreenWithTransitions
import com.example.alldoccompose.ui.screens.compress.PhotoCompressPreviewScreen
import com.example.alldoccompose.ui.screens.compress.PhotoCompressScreen
import com.example.alldoccompose.ui.screens.compress.PhotoCompressSuccessScreen
import com.example.alldoccompose.ui.screens.compress.CompressDashboardScreen
import com.example.alldoccompose.ui.screens.compress.VideoCompressPreviewScreen
import com.example.alldoccompose.ui.screens.compress.VideoCompressSuccessScreen
import com.example.alldoccompose.ui.screens.compress.VideosCompressScreen
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.ui.vm.VideoCompressViewModel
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
            CompressDashboardScreen(
                navController = navController,
                photoVm = vm,
                videoVm = videoVm,
            )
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