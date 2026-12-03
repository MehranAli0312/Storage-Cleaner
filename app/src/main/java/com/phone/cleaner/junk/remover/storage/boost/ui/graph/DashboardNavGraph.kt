package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.phone.cleaner.junk.remover.storage.boost.ui.common.addScreenWithTransitions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.AiSmartScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.AppCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.InScreenBottomBarHost
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.CleanerProcessingScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.ContactsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.ContactBackupDetailScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.ContactBackupsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate.DuplicateContactEmailsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate.DuplicateContactNamesScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate.DuplicateContactNumbersScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list.AllContactsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list.ContactsWithoutNameScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list.IncompleteContactNamesScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list.IncompleteContactNumbersScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.HomeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.InternetSpeedTestScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.language.LocalizeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.ProScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.SettingScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.SuccessScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WAAudioSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WACleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WASeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.category.ImageCategoryListScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.BlurPhotosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicateAudioScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicatePhotoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicateVideoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.ScreenshotPhotosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.SimilarPhotoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.TrashPhotosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.image.ImageViewerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.swipe.SwipeGalleryScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.swipe.SwipeTrashScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.ToolsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.AllVideosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.ScreenRecordingsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.SimilarVideoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.VideoPlayerScreen
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SwipeGalleryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardNavGraph(
    navController: NavHostController,
) {
    val swipeGalleryViewModel: SwipeGalleryViewModel = koinViewModel()
    NavHost(
        modifier = Modifier,
        navController = navController,
        startDestination = NavRoute.HomeScreenRoute.route
    ) {
        addHomeScreen(navController, this)
        addToolsScreen(navController, this)
        addAiSmartScreen(navController, this)
        addSwipeScreens(navController, this, swipeGalleryViewModel)
        addSettingScreen(navController, this)

        addWACleanerScreen(navController, this)
        addWASeeAllScreen(navController, this)
        addWAAudioSeeAllScreen(navController, this)

        addCleanerProcessingScreen(navController, this)
        addAppCleanerScreen(navController, this)
        addContactsScreen(navController, this)
        addContactDetailScreens(navController, this)
        addInternetSpeedTestScreen(navController, this)

        addImageCategoryListScreen(navController, this)
        addSimilarPhotoScreen(navController, this)
        addBlurPhotosScreen(navController, this)
        addDuplicatePhotoScreen(navController, this)
        addScreenshotPhotosScreen(navController, this)
        addTrashPhotosScreen(navController, this)
        addAllVideosScreen(navController, this)
        addScreenRecordingsScreen(navController, this)
        addDuplicateVideoScreen(navController, this)
        addSimilarVideoScreen(navController, this)
        addDuplicateAudioScreen(navController, this)

        addLanguageScreen(navController, this)

        addProScreen(navController, this)

        addPhotoCompressGraph(navController, this)

        addDeletionSuccessScreen(navController, this)
        addVideoPlayerScreen(navController, this)
        addImageViewerScreen(navController, this)
    }
}

private fun addSwipeScreens(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
    viewModel: SwipeGalleryViewModel,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SwipeGalleryScreenRoute.route,
    ) { backStackEntry ->
        InScreenBottomBarHost(destination = backStackEntry.destination) {
            SwipeGalleryScreen(navController = navController, viewModel = viewModel)
        }
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SwipeTrashScreenRoute.route,
    ) {
        SwipeTrashScreen(navController = navController, viewModel = viewModel)
    }
}

private fun addHomeScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.HomeScreenRoute.route,
    ) { backStackEntry ->
        InScreenBottomBarHost(destination = backStackEntry.destination) {
            HomeScreen(navController = navController)
        }
    }
}

private fun addToolsScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ToolsScreenRoute.route,
    ) { backStackEntry ->
        InScreenBottomBarHost(destination = backStackEntry.destination) {
            ToolsScreen(navController = navController)
        }
    }
}

private fun addAiSmartScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AiSmartScreenRoute.route,
    ) { backStackEntry ->
        InScreenBottomBarHost(destination = backStackEntry.destination) {
            AiSmartScreen(navController = navController)
        }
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

private fun addCleanerProcessingScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.CleanerProcessingScreenRoute.route,
        arguments = listOf(navArgument("callerRoute") { type = NavType.StringType }),
    ) { backStackEntry ->
        val callerRoute = java.net.URLDecoder.decode(
            backStackEntry.arguments?.getString("callerRoute").orEmpty(),
            "UTF-8",
        )
        CleanerProcessingScreen(navController = navController, callerRoute = callerRoute)
    }
}

private fun addContactsScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactsScreenRoute.route,
    ) {
        ContactsScreen(navController = navController)
    }
}

private fun addContactDetailScreens(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactDuplicateNamesScreenRoute.route,
    ) {
        DuplicateContactNamesScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactDuplicateNumbersScreenRoute.route,
    ) {
        DuplicateContactNumbersScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactDuplicateEmailsScreenRoute.route,
    ) {
        DuplicateContactEmailsScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactIncompleteNamesScreenRoute.route,
    ) {
        IncompleteContactNamesScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactIncompleteNumbersScreenRoute.route,
    ) {
        IncompleteContactNumbersScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactWithoutNameScreenRoute.route,
    ) {
        ContactsWithoutNameScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactAllContactsScreenRoute.route,
    ) {
        AllContactsScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactBackupContactsScreenRoute.route,
    ) {
        ContactBackupsScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactBackupDetailScreenRoute.route,
        arguments = listOf(navArgument("backupId") { type = NavType.StringType }),
    ) { backStackEntry ->
        val backupId = backStackEntry.arguments?.getString("backupId").orEmpty()
        ContactBackupDetailScreen(
            navController = navController,
            backupId = java.net.URLDecoder.decode(backupId, "UTF-8"),
        )
    }
}

private fun addInternetSpeedTestScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.InternetSpeedTestScreenRoute.route,
    ) {
        InternetSpeedTestScreen(navController = navController)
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

private fun addImageCategoryListScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ImageCategoryListScreenRoute.route,
        arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
    ) { backStackEntry ->
        val categoryId = backStackEntry.arguments?.getString("categoryId").orEmpty()
        ImageCategoryListScreen(
            navController = navController,
            categoryIdArg = categoryId,
        )
    }
}

private fun addSimilarPhotoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SimilarPhotoScreenRoute.route
    ) {
        SimilarPhotoScreen(navController = navController)
    }
}

private fun addBlurPhotosScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BlurPhotosScreenRoute.route,
    ) {
        BlurPhotosScreen(navController = navController)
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

private fun addScreenshotPhotosScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ScreenshotPhotosScreenRoute.route,
    ) {
        ScreenshotPhotosScreen(navController = navController)
    }
}

private fun addTrashPhotosScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.TrashPhotosScreenRoute.route,
    ) {
        TrashPhotosScreen(navController = navController)
    }
}

private fun addAllVideosScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AllVideosScreenRoute.route,
    ) {
        AllVideosScreen(navController = navController)
    }
}

private fun addScreenRecordingsScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ScreenRecordingsScreenRoute.route,
    ) {
        ScreenRecordingsScreen(navController = navController)
    }
}

private fun addSimilarVideoScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SimilarVideoScreenRoute.route,
    ) {
        SimilarVideoScreen(navController = navController)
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

private fun addDeletionSuccessScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SuccessScreenRoute.route,
        arguments = listOf(
            navArgument("deletedCount") { type = NavType.IntType },
            navArgument("failedCount") { type = NavType.IntType },
            navArgument("freedBytes") { type = NavType.LongType },
            navArgument("callerRoute") { type = NavType.StringType },
        ),
    ) { backStackEntry ->
        val deletedCount = backStackEntry.arguments?.getInt("deletedCount") ?: 0
        val failedCount = backStackEntry.arguments?.getInt("failedCount") ?: 0
        val freedBytes = backStackEntry.arguments?.getLong("freedBytes") ?: 0L
        val callerRoute = java.net.URLDecoder.decode(
            backStackEntry.arguments?.getString("callerRoute").orEmpty(),
            "UTF-8",
        )
        SuccessScreen(
            navController = navController,
            deletedCount = deletedCount,
            failedCount = failedCount,
            freedBytes = freedBytes,
            callerRoute = callerRoute,
        )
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
            onBack = { navController.popBackStackOnClick() }
        )
    }
}

private fun addImageViewerScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ImageViewerScreenRoute.route,
        arguments = listOf(navArgument("imagePath") { type = NavType.StringType }),
    ) { backStackEntry ->
        val imagePath = backStackEntry.arguments?.getString("imagePath") ?: ""
        ImageViewerScreen(
            imagePath = java.net.URLDecoder.decode(imagePath, "UTF-8"),
            onBack = { navController.popBackStackOnClick() }
        )
    }
}

val bottomBarRoutes =
    setOf(
        NavRoute.HomeScreenRoute.route,
        NavRoute.AiSmartScreenRoute.route,
        NavRoute.SwipeGalleryScreenRoute.route,
        NavRoute.CompressDashboardScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.ToolsScreenRoute.route
    )
