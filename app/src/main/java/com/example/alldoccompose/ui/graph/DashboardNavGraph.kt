package com.example.alldoccompose.ui.graph

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.example.alldoccompose.ui.common.addScreenWithTransitions
import com.example.alldoccompose.ui.screens.AiApkSeeAllScreen
import com.example.alldoccompose.ui.screens.AiCleanerScreen
import com.example.alldoccompose.ui.screens.AiLargeFilesSeeAllScreen
import com.example.alldoccompose.ui.screens.AiMediaSeeAllScreen
import com.example.alldoccompose.ui.screens.AppCleanerScreen
import com.example.alldoccompose.ui.screens.BatteryInfoScreen
import com.example.alldoccompose.ui.screens.BatteryManagerScreen
import com.example.alldoccompose.ui.screens.CleanerProcessingScreen
import com.example.alldoccompose.ui.screens.CleanerSuccessScreen
import com.example.alldoccompose.ui.screens.DeletionSuccessScreen
import com.example.alldoccompose.ui.screens.FileCleanerScreen
import com.example.alldoccompose.ui.screens.HomeScreen
import com.example.alldoccompose.ui.screens.InternetSpeedGoScreen
import com.example.alldoccompose.ui.screens.InternetSpeedTestScreen
import com.example.alldoccompose.ui.screens.JunkCleanerScreen
import com.example.alldoccompose.ui.screens.LocalizeScreen
import com.example.alldoccompose.ui.screens.MoreFeatureSuccessScreen
import com.example.alldoccompose.ui.screens.ProScreen
import com.example.alldoccompose.ui.screens.SettingScreen
import com.example.alldoccompose.ui.screens.WAAudioSeeAllScreen
import com.example.alldoccompose.ui.screens.WACleanerScreen
import com.example.alldoccompose.ui.screens.WADocSeeAllScreen
import com.example.alldoccompose.ui.screens.WASeeAllScreen
import com.example.alldoccompose.ui.screens.category.ImageCategoryListScreen
import com.example.alldoccompose.ui.screens.contacts.ContactsScreen
import com.example.alldoccompose.ui.screens.contacts.backup.ContactBackupDetailScreen
import com.example.alldoccompose.ui.screens.contacts.backup.ContactBackupsScreen
import com.example.alldoccompose.ui.screens.contacts.duplicate.DuplicateContactEmailsScreen
import com.example.alldoccompose.ui.screens.contacts.duplicate.DuplicateContactNamesScreen
import com.example.alldoccompose.ui.screens.contacts.duplicate.DuplicateContactNumbersScreen
import com.example.alldoccompose.ui.screens.contacts.list.AllContactsScreen
import com.example.alldoccompose.ui.screens.contacts.list.ContactsWithoutNameScreen
import com.example.alldoccompose.ui.screens.contacts.list.IncompleteContactNamesScreen
import com.example.alldoccompose.ui.screens.contacts.list.IncompleteContactNumbersScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateAudioScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateFileScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicatePhotoScreen
import com.example.alldoccompose.ui.screens.duplicate.DuplicateVideoScreen
import com.example.alldoccompose.ui.screens.duplicate.RemoveDuplicateScreen
import com.example.alldoccompose.ui.screens.duplicate.ScreenshotPhotosScreen
import com.example.alldoccompose.ui.screens.duplicate.SimilarPhotoScreen
import com.example.alldoccompose.ui.screens.duplicate.TrashPhotosScreen
import com.example.alldoccompose.ui.screens.tools.ToolsScreen
import com.example.alldoccompose.ui.screens.video.AllVideosScreen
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
        addContactsScreen(navController, this)
        addContactDetailScreens(navController, this)
        addToolsScreen(navController, this)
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

        addImageCategoryListScreen(navController, this)
        addRemoveDuplicateScreen(navController, this)
        addSimilarPhotoScreen(navController, this)
        addDuplicatePhotoScreen(navController, this)
        addScreenshotPhotosScreen(navController, this)
        addTrashPhotosScreen(navController, this)
        addAllVideosScreen(navController, this)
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
        addDeletionSuccessScreen(navController, this)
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

private fun addContactsScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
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

private fun addToolsScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ToolsScreenRoute.route,
    ) {
        ToolsScreen(navController = navController)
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

private fun addRemoveDuplicateScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.RemoveDuplicateScreenRoute.route
    ) {
        RemoveDuplicateScreen(navController = navController)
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

private fun addDeletionSuccessScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder,
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DeletionSuccessScreenRoute.route,
        arguments = listOf(
            navArgument("deletedCount") { type = NavType.IntType },
            navArgument("freedBytes") { type = NavType.LongType },
            navArgument("callerRoute") { type = NavType.StringType },
        ),
    ) { backStackEntry ->
        val deletedCount = backStackEntry.arguments?.getInt("deletedCount") ?: 0
        val freedBytes = backStackEntry.arguments?.getLong("freedBytes") ?: 0L
        val callerRoute = java.net.URLDecoder.decode(
            backStackEntry.arguments?.getString("callerRoute").orEmpty(),
            "UTF-8",
        )
        DeletionSuccessScreen(
            navController = navController,
            deletedCount = deletedCount,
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
            onBack = { navController.popBackStack() }
        )
    }
}


val bottomBarRoutes =
    setOf(
        NavRoute.HomeScreenRoute.route,
        NavRoute.CompressDashboardScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.ContactsScreenRoute.route,
        NavRoute.ToolsScreenRoute.route
    )