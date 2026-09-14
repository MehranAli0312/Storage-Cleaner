package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.phone.cleaner.junk.remover.storage.boost.ui.common.addScreenWithTransitions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.AiSmartScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.AiApkSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.AiCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.AiLargeFilesSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.AiMediaSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.AppCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.AppActivityDetailsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.AppUsageDetailScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.DataUsageAppScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.DataUsageScreen
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.BatteryInfoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.BatteryManagerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.BatteryUsageScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomBar.InScreenBottomBarHost
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.CalendarCategoryScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.CalendarCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.CleanerProcessingScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.FileCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.FixMyPhoneScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.HomeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.InternetSpeedTestScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.JunkCleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.ProcessManagerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.ProcessManagerSuccessScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.ProcessManagerStartScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.language.LocalizeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.ProScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.SettingScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.SuccessScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WAAudioSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WACleanerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WADocSeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.WASeeAllScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.category.ImageCategoryListScreen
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicateAudioScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicateFileScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicatePhotoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.DuplicateVideoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.RemoveDuplicateScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.ScreenshotPhotosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.SimilarPhotoScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.TrashPhotosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.image.ImageViewerScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.ToolsScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.AllVideosScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.VideoPlayerScreen
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType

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
        addAiSmartScreen(navController, this)
        addSettingScreen(navController, this)

        addJunkCleanerScreen(navController, this)
        addWACleanerScreen(navController, this)
        addWASeeAllScreen(navController, this)
        addWAAudioSeeAllScreen(navController, this)
        addWADocSeeAllScreen(navController, this)

        addAiCleanerScreen(navController, this)
        addCleanerProcessingScreen(navController, this)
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
        addInternetSpeedTestScreen(navController, this)
        addBatteryUsageScreen(navController, this)
        addCalendarCleanerScreen(navController, this)
        addProcessManagerScreens(navController, this)
        addAppUsageScreens(navController, this)
        addDataUsageScreen(navController, this)
        addFixMyPhoneScreen(navController, this)
        addLanguageScreen(navController, this)

        addProScreen(navController, this)

        addPhotoCompressGraph(navController, this)

        addDeletionSuccessScreen(navController, this)
        addVideoPlayerScreen(navController, this)
        addImageViewerScreen(navController, this)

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

private fun addContactsScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ContactsScreenRoute.route,
    ) { backStackEntry ->
        InScreenBottomBarHost(destination = backStackEntry.destination) {
            ContactsScreen(navController = navController)
        }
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

private fun addInternetSpeedTestScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.InternetSpeedTestScreenRoute.route
    ) {
        InternetSpeedTestScreen(navController = navController)
    }
}

private fun addBatteryUsageScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BatteryUsageScreenRoute.route
    ) {
        BatteryUsageScreen(navController = navController)
    }
}

private fun addCalendarCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.CalendarCleanerScreenRoute.route
    ) {
        CalendarCleanerScreen(navController = navController)
    }

    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.CalendarCleanerCategoryScreenRoute.route,
        arguments = listOf(
            navArgument(NavRoute.CalendarCleanerCategoryScreenRoute.ARG_CATEGORY) {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        val category = backStackEntry.arguments
            ?.getString(NavRoute.CalendarCleanerCategoryScreenRoute.ARG_CATEGORY)
            ?.let { name -> CalendarJunkCategory.entries.firstOrNull { it.name == name } }

        if (category != null) {
            CalendarCategoryScreen(navController = navController, category = category)
        } else {
            LaunchedEffect(Unit) { navController.popBackStack() }
        }
    }
}

private fun addAppUsageScreens(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AppActivityDetailsScreenRoute.route,
        arguments = listOf(
            navArgument(NavRoute.AppActivityDetailsScreenRoute.ARG_METRIC) {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        AppActivityDetailsScreen(
            navController = navController,
            metric = backStackEntry.arguments
                ?.getString(NavRoute.AppActivityDetailsScreenRoute.ARG_METRIC)
                ?.let { name -> AppUsageMetric.entries.firstOrNull { it.name == name } }
                ?: AppUsageMetric.SCREEN_TIME,
        )
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.AppUsageDetailScreenRoute.route,
        arguments = listOf(
            navArgument(NavRoute.AppUsageDetailScreenRoute.ARG_PACKAGE_NAME) {
                type = NavType.StringType
            },
            navArgument(NavRoute.AppUsageDetailScreenRoute.ARG_METRIC) {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        val arguments = backStackEntry.arguments
        AppUsageDetailScreen(
            navController = navController,
            packageName = arguments
                ?.getString(NavRoute.AppUsageDetailScreenRoute.ARG_PACKAGE_NAME)
                .orEmpty(),
            metric = arguments
                ?.getString(NavRoute.AppUsageDetailScreenRoute.ARG_METRIC)
                ?.let { name -> AppUsageMetric.entries.firstOrNull { it.name == name } }
                ?: AppUsageMetric.SCREEN_TIME,
        )
    }
}

private fun addDataUsageScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DataUsageScreenRoute.route,
    ) {
        DataUsageScreen(navController = navController)
    }

    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DataUsageAppScreenRoute.route,
        arguments = listOf(
            navArgument(NavRoute.DataUsageAppScreenRoute.ARG_PACKAGE_NAME) {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        DataUsageAppScreen(
            navController = navController,
            packageName = backStackEntry.arguments
                ?.getString(NavRoute.DataUsageAppScreenRoute.ARG_PACKAGE_NAME)
                .orEmpty(),
        )
    }
}

private fun addFixMyPhoneScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.FixMyPhoneScreenRoute.route,
    ) {
        FixMyPhoneScreen(navController = navController)
    }
}

private fun addProcessManagerScreens(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ProcessManagerScreenRoute.route,
        arguments = listOf(
            navArgument(NavRoute.ProcessManagerScreenRoute.ARG_PACKAGE_NAME) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
    ) { backStackEntry ->
        ProcessManagerScreen(
            navController = navController,
            preselectPackage = backStackEntry.arguments
                ?.getString(NavRoute.ProcessManagerScreenRoute.ARG_PACKAGE_NAME),
        )
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ProcessManagerStartScreenRoute.route
    ) {
        ProcessManagerStartScreen(navController = navController)
    }
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ProcessManagerSuccessScreenRoute.route
    ) {
        ProcessManagerSuccessScreen(navController = navController)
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
        SuccessScreen(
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
        NavRoute.CompressDashboardScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.ContactsScreenRoute.route,
        NavRoute.ToolsScreenRoute.route
    )