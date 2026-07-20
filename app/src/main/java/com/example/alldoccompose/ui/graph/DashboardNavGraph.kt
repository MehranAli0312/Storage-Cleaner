package com.example.alldoccompose.ui.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.alldoccompose.ui.common.addScreenWithTransitions
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import org.koin.androidx.compose.koinViewModel
import com.example.alldoccompose.ui.screens.AiApkSeeAllScreen
import com.example.alldoccompose.ui.screens.AiCleanerScreen
import com.example.alldoccompose.ui.screens.AiLargeFilesSeeAllScreen
import com.example.alldoccompose.ui.screens.AiMediaSeeAllScreen
import com.example.alldoccompose.ui.screens.AppCleanerScreen
import com.example.alldoccompose.ui.screens.BatteryInfoScreen
import com.example.alldoccompose.ui.screens.BatteryManagerScreen
import com.example.alldoccompose.ui.screens.CleanerProcessingScreen
import com.example.alldoccompose.ui.screens.CleanerSuccessScreen
import com.example.alldoccompose.ui.screens.FileCleanerScreen
import com.example.alldoccompose.ui.screens.HomeScreen
import com.example.alldoccompose.ui.screens.InternetSpeedGoScreen
import com.example.alldoccompose.ui.screens.InternetSpeedTestScreen
import com.example.alldoccompose.ui.screens.JunkCleanerScreen
import com.example.alldoccompose.ui.screens.LocalizeScreen
import com.example.alldoccompose.ui.screens.MoreFeatureSuccessScreen
import com.example.alldoccompose.ui.screens.PhotoCompressPreviewScreen
import com.example.alldoccompose.ui.screens.PhotoCompressScreen
import com.example.alldoccompose.ui.screens.ProScreen
import com.example.alldoccompose.ui.screens.SettingScreen
import com.example.alldoccompose.ui.screens.WAAudioSeeAllScreen
import com.example.alldoccompose.ui.screens.WACleanerScreen
import com.example.alldoccompose.ui.screens.WADocSeeAllScreen
import com.example.alldoccompose.ui.screens.WASeeAllScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateAudioScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateFileScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicatePhotoScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateVideoScreen
import com.example.alldoccompose.ui.screens.duplicate.RemoveDuplicateScreen
import com.example.alldoccompose.ui.screens.video.VideoPlayerScreen
import com.example.alldoccompose.util.WhatsAppMediaType

@Composable
fun DashboardNavGraph(
    navController: NavHostController,
) {
    NavHost(
        modifier = Modifier,
        navController = navController,
        startDestination = NavRoute.HomeScreenRoute.route
    ) {
        addHomeScreen(navController, this)
        addSettingScreen(navController, this)

        addJunkCleanerScreen(navController, this)
        addWACleanerScreen(navController, this)
        addWASeeAllScreen(navController, this)
        addWAAudioSeeAllScreen(navController, this)
        addWADocSeeAllScreen(navController, this)

        addAiCleanerScreen(navController, this)
        addCleanerProcessingScreen(navController, this)
        addCleanerSuccessScreen(navController, this)
        addAiMediaSeeAllScreen(navController, this)
        addAiApkSeeAllScreen(navController, this)
        addAiLargeFilesSeeAllScreen(navController, this)
        addAppCleanerScreen(navController, this)

        addFileCleanerScreen(navController, this)

        addBatteryInfoScreen(navController, this)

        addRemoveDuplicateScreen(navController, this)
        addDuplicatePhotoScreen(navController, this)
        addDuplicateVideoScreen(navController, this)
        addDuplicateAudioScreen(navController, this)
        addDuplicateFileScreen(navController, this)

        addBatteryManagerScreen(navController, this)
        addInternetSpeedGoScreen(navController, this)
        addInternetSpeedTestScreen(navController, this)
        addLanguageScreen(navController, this)

        addProScreen(navController, this)

        addPhotoCompressGraph(navController, this)
        addMoreFeatureSuccessScreen(navController, this)
        addVideoPlayerScreen(navController, this)

    }
}

private fun addHomeScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.HomeScreenRoute.route,
    ) {
        HomeScreen(navController = navController)
    }
}

private fun addSettingScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SettingScreenRoute.route,
    ) {
        SettingScreen(navController)
    }
}


private fun addBatteryInfoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BatteryInfoScreenRoute.route
    ) {
        BatteryInfoScreen(navController)
    }
}

private fun addJunkCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.JunkCleanerScreenRoute.route
    ) {
        JunkCleanerScreen(navController)
    }
}

private fun addWACleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.WACleanerScreenRoute.route
    ) {
        WACleanerScreen(navController)
    }
}

private fun addWASeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.WASeeAllScreenRoute.route,
        arguments = listOf(navArgument("mediaType") { type = NavType.StringType }),
    ) { backStackEntry ->
        val mediaType = backStackEntry.arguments?.getString("mediaType")
            ?: WhatsAppMediaType.IMAGE.name
        WASeeAllScreen(navController = navController, mediaTypeArg = mediaType)
    }
}

private fun addWAAudioSeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.WAAudioSeeAllScreenRoute.route,
    ) {
        WAAudioSeeAllScreen(navController = navController)
    }
}

private fun addWADocSeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.WADocSeeAllScreenRoute.route,
    ) {
        WADocSeeAllScreen(navController = navController)
    }
}

private fun addAiCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AiCleanerScreenRoute.route
    ) {
        AiCleanerScreen(navController = navController)
    }
}

private fun addCleanerProcessingScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.CleanerProcessingScreenRoute.route
    ) {
        CleanerProcessingScreen(navController = navController)
    }
}

private fun addCleanerSuccessScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.CleanerSuccessScreenRoute.route
    ) {
        CleanerSuccessScreen(navController = navController)
    }
}

private fun addAiMediaSeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AiMediaSeeAllScreenRoute.route,
        arguments = listOf(navArgument("mediaType") { type = NavType.StringType }),
    ) { backStackEntry ->
        val mediaType = backStackEntry.arguments?.getString("mediaType") ?: "IMAGE"
        AiMediaSeeAllScreen(navController = navController, mediaTypeArg = mediaType)
    }
}

private fun addAiApkSeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AiApkSeeAllScreenRoute.route,
    ) {
        AiApkSeeAllScreen(navController = navController)
    }
}

private fun addAiLargeFilesSeeAllScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AiLargeFilesSeeAllScreenRoute.route,
    ) {
        AiLargeFilesSeeAllScreen(navController = navController)
    }
}


private fun addFileCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.FileCleanerScreenRoute.route,
    ) {
        FileCleanerScreen(navController = navController)
    }
}

private fun addAppCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AppCleanerScreenRoute.route
    ) {
        AppCleanerScreen(navController = navController)
    }
}

private fun addRemoveDuplicateScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.RemoveDuplicateScreenRoute.route
    ) {
        RemoveDuplicateScreen(navController = navController)
    }
}

private fun addDuplicatePhotoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DuplicatePhotoScreenRoute.route
    ) {
        DuplicatePhotoScreen(navController = navController)
    }
}

private fun addDuplicateVideoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DuplicateVideoScreenRoute.route
    ) {
        DuplicateVideoScreen(navController = navController)
    }
}

private fun addDuplicateAudioScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DuplicateAudioScreenRoute.route
    ) {
        DuplicateAudioScreen(navController = navController)
    }
}

private fun addDuplicateFileScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DuplicateFileScreenRoute.route
    ) {
        DuplicateFileScreen(navController = navController)
    }
}

private fun addBatteryManagerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BatteryManagerScreenRoute.route
    ) {
        BatteryManagerScreen(navController = navController)
    }
}

private fun addInternetSpeedGoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.InternetSpeedGoScreenRoute.route
    ) {
        InternetSpeedGoScreen(navController = navController)
    }
}

private fun addInternetSpeedTestScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.InternetSpeedTestScreenRoute.route
    ) {
        InternetSpeedTestScreen(navController = navController)
    }
}

private fun addLanguageScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.LanguageScreenRoute.route
    ) {
        LocalizeScreen(
            navController = navController,
            isFirstSession = false,
        )
    }
}

private fun addProScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ProScreenRoute.route
    ) {
        ProScreen(navController = navController)
    }
}

private fun addPhotoCompressGraph(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.navigation(
        route = NavRoute.PhotoCompressGraphRoute.route,
        startDestination = NavRoute.PhotoCompressScreenRoute.route,
    ) {
        addScreenWithTransitions(
            route = NavRoute.PhotoCompressScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.PhotoCompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            PhotoCompressScreen(navController = navController, vm = vm)
        }

        addScreenWithTransitions(
            route = NavRoute.PhotoCompressPreviewScreenRoute.route,
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(NavRoute.PhotoCompressGraphRoute.route)
            }
            val vm: PhotoCompressViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
            PhotoCompressPreviewScreen(navController = navController, vm = vm)
        }
    }
}

private fun addMoreFeatureSuccessScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.MoreFeatureSuccessScreenRoute.route,
        arguments = listOf(navArgument("callerRoute") { type = NavType.StringType }),
    ) { backStackEntry ->
        val callerRoute = backStackEntry.arguments?.getString("callerRoute") ?: ""
        MoreFeatureSuccessScreen(navController = navController, callerRoute = callerRoute)
    }
}

private fun addVideoPlayerScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.VideoPlayerScreenRoute.route,
        arguments = listOf(navArgument("videoPath") { type = NavType.StringType }),
    ) { backStackEntry ->
        val videoPath = backStackEntry.arguments?.getString("videoPath") ?: ""
        VideoPlayerScreen(
            videoPath = java.net.URLDecoder.decode(videoPath, "UTF-8"),
            onBack = { navController.popBackStack() }
        )
    }
}