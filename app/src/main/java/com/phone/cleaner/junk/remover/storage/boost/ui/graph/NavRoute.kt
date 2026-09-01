package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory

private object Routes {

    const val SPLASH_SCREEN = "SPLASH_SCREEN"
    const val DASH_BOARD_SCREEN = "DASH_BOARD_SCREEN"
    const val LANGUAGE_SCREEN = "LANGUAGE_SCREEN"
    const val ONBOARD_SCREEN = "ONBOARD_SCREEN"
    const val SETTING_SCREEN = "SETTING_SCREEN"
    const val HOME_SCREEN = "HOME_SCREEN"
    const val CONTACTS_SCREEN = "CONTACTS_SCREEN"
    const val CONTACT_DUPLICATE_NAMES_SCREEN = "CONTACT_DUPLICATE_NAMES_SCREEN"
    const val CONTACT_DUPLICATE_NUMBERS_SCREEN = "CONTACT_DUPLICATE_NUMBERS_SCREEN"
    const val CONTACT_DUPLICATE_EMAILS_SCREEN = "CONTACT_DUPLICATE_EMAILS_SCREEN"
    const val CONTACT_INCOMPLETE_NAMES_SCREEN = "CONTACT_INCOMPLETE_NAMES_SCREEN"
    const val CONTACT_INCOMPLETE_NUMBERS_SCREEN = "CONTACT_INCOMPLETE_NUMBERS_SCREEN"
    const val CONTACT_WITHOUT_NAME_SCREEN = "CONTACT_WITHOUT_NAME_SCREEN"
    const val CONTACT_ALL_CONTACTS_SCREEN = "CONTACT_ALL_CONTACTS_SCREEN"
    const val CONTACT_BACKUP_CONTACTS_SCREEN = "CONTACT_BACKUP_CONTACTS_SCREEN"
    const val CONTACT_BACKUP_DETAIL_SCREEN = "CONTACT_BACKUP_DETAIL_SCREEN/{backupId}"
    const val TOOLS_SCREEN = "TOOLS_SCREEN"
    const val AI_SMART_SCREEN = "AI_SMART_SCREEN"
    const val PRO_SCREEN = "UPGRADE_SCREEN"
    const val COMPRESS_GRAPH = "PHOTO_COMPRESS_GRAPH"
    const val COMPRESS_DASHBOARD_SCREEN = "COMPRESS_DASHBOARD_SCREEN"
    const val PHOTO_COMPRESS_SCREEN = "PHOTO_COMPRESS_SCREEN"
    const val VIDEO_COMPRESS_SCREEN = "VIDEO_COMPRESS_SCREEN"
    const val PHOTO_COMPRESS_PREVIEW_SCREEN = "PHOTO_COMPRESS_PREVIEW_SCREEN"
    const val PHOTO_COMPRESS_SUCCESS_SCREEN = "PHOTO_COMPRESS_SUCCESS_SCREEN"
    const val VIDEO_COMPRESS_PREVIEW_SCREEN = "VIDEO_COMPRESS_PREVIEW_SCREEN"
    const val VIDEO_COMPRESS_SUCCESS_SCREEN = "VIDEO_COMPRESS_SUCCESS_SCREEN"
    const val SUCCESS_SCREEN =
        "DELETION_SUCCESS_SCREEN/{deletedCount}/{freedBytes}/{callerRoute}"

    const val BATTERY_INFO_SCREEN = "BATTERY_INFO_SCREEN"
    const val JUNK_CLEANER_SCREEN = "JUNK_CLEANER_SCREEN"
    const val WA_CLEANER_SCREEN = "WA_CLEANER_SCREEN"
    const val WA_SEE_ALL_SCREEN = "WA_SEE_ALL_SCREEN/{mediaType}"
    const val WA_AUDIO_SEE_ALL_SCREEN = "WA_AUDIO_SEE_ALL_SCREEN"
    const val WA_DOC_SEE_ALL_SCREEN = "WA_DOC_SEE_ALL_SCREEN"
    const val AI_CLEANER_SCREEN = "AI_CLEANER_SCREEN"
    const val CLEANER_PROCESSING_SCREEN = "CLEANER_PROCESSING_SCREEN"
    const val AI_MEDIA_SEE_ALL_SCREEN = "AI_MEDIA_SEE_ALL_SCREEN/{mediaType}"
    const val AI_APK_SEE_ALL_SCREEN = "AI_APK_SEE_ALL_SCREEN"
    const val AI_LARGE_FILES_SEE_ALL_SCREEN = "AI_LARGE_FILES_SEE_ALL_SCREEN"
    const val FILE_CLEANER_SCREEN = "FILE_CLEANER_SCREEN"
    const val APP_CLEANER_SCREEN = "APP_CLEANER_SCREEN"
    const val REMOVE_DUPLICATE_SCREEN = "REMOVE_DUPLICATE_SCREEN"
    const val DUPLICATE_PHOTO_SCREEN = "DUPLICATE_PHOTO_SCREEN"
    const val SIMILAR_PHOTO_SCREEN = "SIMILAR_PHOTO_SCREEN"
    const val DUPLICATE_VIDEO_SCREEN = "DUPLICATE_VIDEO_SCREEN"
    const val ALL_VIDEOS_SCREEN = "ALL_VIDEOS_SCREEN"
    const val SCREENSHOT_PHOTOS_SCREEN = "SCREENSHOT_PHOTOS_SCREEN"
    const val TRASH_PHOTOS_SCREEN = "TRASH_PHOTOS_SCREEN"
    const val DUPLICATE_AUDIO_SCREEN = "DUPLICATE_AUDIO_SCREEN"
    const val DUPLICATE_FILE_SCREEN = "DUPLICATE_FILE_SCREEN"
    const val IMAGE_CATEGORY_LIST_SCREEN = "IMAGE_CATEGORY_LIST_SCREEN/{categoryId}"
    const val BATTERY_MANAGER_SCREEN = "BATTERY_MANAGER_SCREEN"
    const val INTERNET_SPEED_TEST_SCREEN = "INTERNET_SPEED_TEST_SCREEN"
    const val BATTERY_USAGE_SCREEN = "BATTERY_USAGE_SCREEN"
    const val CALENDAR_CLEANER_SCREEN = "CALENDAR_CLEANER_SCREEN"
    const val CALENDAR_CLEANER_CATEGORY_SCREEN = "CALENDAR_CLEANER_CATEGORY_SCREEN/{category}"
    const val PROCESS_MANAGER_SCREEN_BASE = "PROCESS_MANAGER_SCREEN"
    const val PROCESS_MANAGER_SCREEN = "$PROCESS_MANAGER_SCREEN_BASE?packageName={packageName}"
    const val PROCESS_MANAGER_START_SCREEN = "PROCESS_MANAGER_START_SCREEN"
    const val PROCESS_MANAGER_SUCCESS_SCREEN = "PROCESS_MANAGER_SUCCESS_SCREEN"
    const val APP_ACTIVITY_DETAILS_SCREEN = "APP_ACTIVITY_DETAILS_SCREEN/{metric}"
    const val APP_USAGE_DETAIL_SCREEN = "APP_USAGE_DETAIL_SCREEN/{packageName}/{metric}"
    const val DATA_USAGE_SCREEN = "DATA_USAGE_SCREEN"
    const val DATA_USAGE_APP_SCREEN = "DATA_USAGE_APP_SCREEN/{packageName}"
    const val FIX_MY_PHONE_SCREEN = "FIX_MY_PHONE_SCREEN"
    const val VIDEO_PLAYER_SCREEN = "VIDEO_PLAYER_SCREEN/{videoPath}"
}

sealed class NavRoute(val route: String) {
    data object SplashScreenRoute : NavRoute(Routes.SPLASH_SCREEN)
    data object DashboardScreenRoute : NavRoute(Routes.DASH_BOARD_SCREEN)
    data object SettingScreenRoute : NavRoute(Routes.SETTING_SCREEN)
    data object HomeScreenRoute : NavRoute(Routes.HOME_SCREEN)
    data object ContactsScreenRoute : NavRoute(Routes.CONTACTS_SCREEN)
    data object ContactDuplicateNamesScreenRoute : NavRoute(Routes.CONTACT_DUPLICATE_NAMES_SCREEN)
    data object ContactDuplicateNumbersScreenRoute :
        NavRoute(Routes.CONTACT_DUPLICATE_NUMBERS_SCREEN)

    data object ContactDuplicateEmailsScreenRoute : NavRoute(Routes.CONTACT_DUPLICATE_EMAILS_SCREEN)
    data object ContactIncompleteNamesScreenRoute : NavRoute(Routes.CONTACT_INCOMPLETE_NAMES_SCREEN)
    data object ContactIncompleteNumbersScreenRoute :
        NavRoute(Routes.CONTACT_INCOMPLETE_NUMBERS_SCREEN)

    data object ContactWithoutNameScreenRoute : NavRoute(Routes.CONTACT_WITHOUT_NAME_SCREEN)
    data object ContactAllContactsScreenRoute : NavRoute(Routes.CONTACT_ALL_CONTACTS_SCREEN)
    data object ContactBackupContactsScreenRoute : NavRoute(Routes.CONTACT_BACKUP_CONTACTS_SCREEN)
    data object ContactBackupDetailScreenRoute : NavRoute(Routes.CONTACT_BACKUP_DETAIL_SCREEN) {
        fun createRoute(backupId: String) =
            "CONTACT_BACKUP_DETAIL_SCREEN/${java.net.URLEncoder.encode(backupId, "UTF-8")}"
    }

    data object ToolsScreenRoute : NavRoute(Routes.TOOLS_SCREEN)

    data object AiSmartScreenRoute : NavRoute(Routes.AI_SMART_SCREEN)

    data object LanguageScreenRoute : NavRoute(Routes.LANGUAGE_SCREEN)
    data object OnboardScreenRoute : NavRoute(Routes.ONBOARD_SCREEN)
    data object ProScreenRoute : NavRoute(Routes.PRO_SCREEN)

    data object CompressGraphRoute : NavRoute(Routes.COMPRESS_GRAPH)
    data object CompressDashboardScreenRoute : NavRoute(Routes.COMPRESS_DASHBOARD_SCREEN)
    data object PhotoCompressScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_SCREEN)
    data object VideosCompressScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_SCREEN)
    data object PhotoCompressPreviewScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_PREVIEW_SCREEN)
    data object PhotoCompressSuccessScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_SUCCESS_SCREEN)
    data object VideoCompressPreviewScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_PREVIEW_SCREEN)
    data object VideoCompressSuccessScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_SUCCESS_SCREEN)

    data object SuccessScreenRoute : NavRoute(Routes.SUCCESS_SCREEN) {
        fun createRoute(deletedCount: Int, freedBytes: Long, callerRoute: String) =
            "DELETION_SUCCESS_SCREEN/$deletedCount/$freedBytes/$callerRoute"
    }


    data object BatteryInfoScreenRoute : NavRoute(Routes.BATTERY_INFO_SCREEN)
    data object JunkCleanerScreenRoute : NavRoute(Routes.JUNK_CLEANER_SCREEN)
    data object WACleanerScreenRoute : NavRoute(Routes.WA_CLEANER_SCREEN)
    data object WASeeAllScreenRoute : NavRoute(Routes.WA_SEE_ALL_SCREEN) {
        fun createRoute(mediaType: String) = "WA_SEE_ALL_SCREEN/$mediaType"
    }

    data object WAAudioSeeAllScreenRoute : NavRoute(Routes.WA_AUDIO_SEE_ALL_SCREEN)
    data object WADocSeeAllScreenRoute : NavRoute(Routes.WA_DOC_SEE_ALL_SCREEN)
    data object AiCleanerScreenRoute : NavRoute(Routes.AI_CLEANER_SCREEN)
    data object CleanerProcessingScreenRoute : NavRoute(Routes.CLEANER_PROCESSING_SCREEN)
    data object AiMediaSeeAllScreenRoute : NavRoute(Routes.AI_MEDIA_SEE_ALL_SCREEN) {
        fun createRoute(mediaType: String) = "AI_MEDIA_SEE_ALL_SCREEN/$mediaType"
    }

    data object AiApkSeeAllScreenRoute : NavRoute(Routes.AI_APK_SEE_ALL_SCREEN)
    data object AiLargeFilesSeeAllScreenRoute : NavRoute(Routes.AI_LARGE_FILES_SEE_ALL_SCREEN)
    data object FileCleanerScreenRoute : NavRoute(Routes.FILE_CLEANER_SCREEN)
    data object AppCleanerScreenRoute : NavRoute(Routes.APP_CLEANER_SCREEN)
    data object RemoveDuplicateScreenRoute : NavRoute(Routes.REMOVE_DUPLICATE_SCREEN)
    data object DuplicatePhotoScreenRoute : NavRoute(Routes.DUPLICATE_PHOTO_SCREEN)
    data object SimilarPhotoScreenRoute : NavRoute(Routes.SIMILAR_PHOTO_SCREEN)
    data object DuplicateVideoScreenRoute : NavRoute(Routes.DUPLICATE_VIDEO_SCREEN)
    data object AllVideosScreenRoute : NavRoute(Routes.ALL_VIDEOS_SCREEN)
    data object ScreenshotPhotosScreenRoute : NavRoute(Routes.SCREENSHOT_PHOTOS_SCREEN)
    data object TrashPhotosScreenRoute : NavRoute(Routes.TRASH_PHOTOS_SCREEN)
    data object DuplicateAudioScreenRoute : NavRoute(Routes.DUPLICATE_AUDIO_SCREEN)
    data object DuplicateFileScreenRoute : NavRoute(Routes.DUPLICATE_FILE_SCREEN)

    data object ImageCategoryListScreenRoute : NavRoute(Routes.IMAGE_CATEGORY_LIST_SCREEN) {
        fun createRoute(categoryId: String) =
            "IMAGE_CATEGORY_LIST_SCREEN/${java.net.URLEncoder.encode(categoryId, "UTF-8")}"
    }

    data object BatteryManagerScreenRoute : NavRoute(Routes.BATTERY_MANAGER_SCREEN)
    data object InternetSpeedTestScreenRoute : NavRoute(Routes.INTERNET_SPEED_TEST_SCREEN)

    data object BatteryUsageScreenRoute : NavRoute(Routes.BATTERY_USAGE_SCREEN)
    data object CalendarCleanerScreenRoute : NavRoute(Routes.CALENDAR_CLEANER_SCREEN)

    data object CalendarCleanerCategoryScreenRoute :
        NavRoute(Routes.CALENDAR_CLEANER_CATEGORY_SCREEN) {
        /** [category] travels as the enum name; the screen resolves it back on arrival. */
        fun createRoute(category: CalendarJunkCategory) =
            "CALENDAR_CLEANER_CATEGORY_SCREEN/${category.name}"

        const val ARG_CATEGORY = "category"
    }

    data object ProcessManagerScreenRoute : NavRoute(Routes.PROCESS_MANAGER_SCREEN) {
        /**
         * The package is optional: the screen is normally opened to manage everything that is
         * running, and only Battery Drain arrives pointing at one app to pre-select. Omitting
         * it navigates to the bare route, which the optional query argument still matches.
         */
        fun createRoute(packageName: String? = null): String =
            if (packageName.isNullOrEmpty()) {
                Routes.PROCESS_MANAGER_SCREEN_BASE
            } else {
                Routes.PROCESS_MANAGER_SCREEN_BASE +
                    "?packageName=" + java.net.URLEncoder.encode(packageName, "UTF-8")
            }

        const val ARG_PACKAGE_NAME = "packageName"
    }
    data object ProcessManagerStartScreenRoute : NavRoute(Routes.PROCESS_MANAGER_START_SCREEN)
    data object ProcessManagerSuccessScreenRoute : NavRoute(Routes.PROCESS_MANAGER_SUCCESS_SCREEN)

    /**
     * The ranked app list, locked to one metric. Screen time and Notification stats are the
     * same screen reading a different figure, so they are one route with an argument rather
     * than two screens that would have to be kept in step.
     */
    data object AppActivityDetailsScreenRoute : NavRoute(Routes.APP_ACTIVITY_DETAILS_SCREEN) {
        fun createRoute(metric: AppUsageMetric) = "APP_ACTIVITY_DETAILS_SCREEN/${metric.name}"

        const val ARG_METRIC = "metric"
    }

    data object AppUsageDetailScreenRoute : NavRoute(Routes.APP_USAGE_DETAIL_SCREEN) {
        /**
         * The metric travels with the package because this screen reports whichever figure
         * the list was ranked on, not one of its own choosing.
         */
        fun createRoute(packageName: String, metric: String) =
            "APP_USAGE_DETAIL_SCREEN/" + java.net.URLEncoder.encode(packageName, "UTF-8") + "/" + metric

        const val ARG_PACKAGE_NAME = "packageName"
        const val ARG_METRIC = "metric"
    }

    data object DataUsageScreenRoute : NavRoute(Routes.DATA_USAGE_SCREEN)

    data object DataUsageAppScreenRoute : NavRoute(Routes.DATA_USAGE_APP_SCREEN) {
        fun createRoute(packageName: String) =
            "DATA_USAGE_APP_SCREEN/" + java.net.URLEncoder.encode(packageName, "UTF-8")

        const val ARG_PACKAGE_NAME = "packageName"
    }


    data object FixMyPhoneScreenRoute : NavRoute(Routes.FIX_MY_PHONE_SCREEN)

    data object VideoPlayerScreenRoute : NavRoute(Routes.VIDEO_PLAYER_SCREEN) {
        fun createRoute(videoPath: String) =
            "VIDEO_PLAYER_SCREEN/${java.net.URLEncoder.encode(videoPath, "UTF-8")}"
    }
}