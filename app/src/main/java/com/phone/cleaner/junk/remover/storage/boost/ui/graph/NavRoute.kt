package com.phone.cleaner.junk.remover.storage.boost.ui.graph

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
    const val SWIPE_GALLERY_SCREEN = "SWIPE_GALLERY_SCREEN"
    const val SWIPE_TRASH_SCREEN = "SWIPE_TRASH_SCREEN"
    const val PRO_SCREEN = "UPGRADE_SCREEN"
    const val SPLASH_PRO_SCREEN = "SPLASH_UPGRADE_SCREEN"
    const val COMPRESS_GRAPH = "PHOTO_COMPRESS_GRAPH"
    const val COMPRESS_DASHBOARD_SCREEN = "COMPRESS_DASHBOARD_SCREEN"
    const val PHOTO_COMPRESS_SCREEN = "PHOTO_COMPRESS_SCREEN"
    const val VIDEO_COMPRESS_SCREEN = "VIDEO_COMPRESS_SCREEN"
    const val PHOTO_COMPRESS_PREVIEW_SCREEN = "PHOTO_COMPRESS_PREVIEW_SCREEN"
    const val PHOTO_COMPRESS_SUCCESS_SCREEN = "PHOTO_COMPRESS_SUCCESS_SCREEN"
    const val VIDEO_COMPRESS_PREVIEW_SCREEN = "VIDEO_COMPRESS_PREVIEW_SCREEN"
    const val VIDEO_COMPRESS_SUCCESS_SCREEN = "VIDEO_COMPRESS_SUCCESS_SCREEN"
    const val SUCCESS_SCREEN =
        "DELETION_SUCCESS_SCREEN/{deletedCount}/{failedCount}/{freedBytes}/{callerRoute}"

    const val WA_CLEANER_SCREEN = "WA_CLEANER_SCREEN"
    const val WA_SEE_ALL_SCREEN = "WA_SEE_ALL_SCREEN/{mediaType}"
    const val WA_AUDIO_SEE_ALL_SCREEN = "WA_AUDIO_SEE_ALL_SCREEN"
    const val CLEANER_PROCESSING_SCREEN = "CLEANER_PROCESSING_SCREEN/{callerRoute}"
    const val APP_CLEANER_SCREEN = "APP_CLEANER_SCREEN"
    const val DUPLICATE_PHOTO_SCREEN = "DUPLICATE_PHOTO_SCREEN"
    const val SIMILAR_PHOTO_SCREEN = "SIMILAR_PHOTO_SCREEN"
    const val BLUR_PHOTOS_SCREEN = "BLUR_PHOTOS_SCREEN"
    const val DUPLICATE_VIDEO_SCREEN = "DUPLICATE_VIDEO_SCREEN"
    const val SIMILAR_VIDEO_SCREEN = "SIMILAR_VIDEO_SCREEN"
    const val ALL_VIDEOS_SCREEN = "ALL_VIDEOS_SCREEN"
    const val SCREENSHOT_PHOTOS_SCREEN = "SCREENSHOT_PHOTOS_SCREEN"
    const val SCREEN_RECORDINGS_SCREEN = "SCREEN_RECORDINGS_SCREEN"
    const val TRASH_PHOTOS_SCREEN = "TRASH_PHOTOS_SCREEN"
    const val DUPLICATE_AUDIO_SCREEN = "DUPLICATE_AUDIO_SCREEN"
    const val IMAGE_CATEGORY_LIST_SCREEN = "IMAGE_CATEGORY_LIST_SCREEN/{categoryId}"
    const val INTERNET_SPEED_TEST_SCREEN = "INTERNET_SPEED_TEST_SCREEN"
    const val VIDEO_PLAYER_SCREEN = "VIDEO_PLAYER_SCREEN/{videoPath}"
    const val IMAGE_VIEWER_SCREEN = "IMAGE_VIEWER_SCREEN/{imagePath}"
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

    data object SwipeGalleryScreenRoute : NavRoute(Routes.SWIPE_GALLERY_SCREEN)
    data object SwipeTrashScreenRoute : NavRoute(Routes.SWIPE_TRASH_SCREEN)

    data object LanguageScreenRoute : NavRoute(Routes.LANGUAGE_SCREEN)
    data object OnboardScreenRoute : NavRoute(Routes.ONBOARD_SCREEN)
    data object ProScreenRoute : NavRoute(Routes.PRO_SCREEN)
    data object SplashProScreenRoute : NavRoute(Routes.SPLASH_PRO_SCREEN)

    data object CompressGraphRoute : NavRoute(Routes.COMPRESS_GRAPH)
    data object CompressDashboardScreenRoute : NavRoute(Routes.COMPRESS_DASHBOARD_SCREEN)
    data object PhotoCompressScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_SCREEN)
    data object VideosCompressScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_SCREEN)
    data object PhotoCompressPreviewScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_PREVIEW_SCREEN)
    data object PhotoCompressSuccessScreenRoute : NavRoute(Routes.PHOTO_COMPRESS_SUCCESS_SCREEN)
    data object VideoCompressPreviewScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_PREVIEW_SCREEN)
    data object VideoCompressSuccessScreenRoute : NavRoute(Routes.VIDEO_COMPRESS_SUCCESS_SCREEN)

    data object SuccessScreenRoute : NavRoute(Routes.SUCCESS_SCREEN) {
        fun createRoute(deletedCount: Int, failedCount: Int, freedBytes: Long, callerRoute: String) =
            "DELETION_SUCCESS_SCREEN/$deletedCount/$failedCount/$freedBytes/$callerRoute"
    }

    data object WACleanerScreenRoute : NavRoute(Routes.WA_CLEANER_SCREEN)
    data object WASeeAllScreenRoute : NavRoute(Routes.WA_SEE_ALL_SCREEN) {
        fun createRoute(mediaType: String) = "WA_SEE_ALL_SCREEN/$mediaType"
    }

    data object WAAudioSeeAllScreenRoute : NavRoute(Routes.WA_AUDIO_SEE_ALL_SCREEN)
    data object CleanerProcessingScreenRoute : NavRoute(Routes.CLEANER_PROCESSING_SCREEN) {
        fun createRoute(callerRoute: String) = "CLEANER_PROCESSING_SCREEN/$callerRoute"
    }
    data object AppCleanerScreenRoute : NavRoute(Routes.APP_CLEANER_SCREEN)
    data object DuplicatePhotoScreenRoute : NavRoute(Routes.DUPLICATE_PHOTO_SCREEN)
    data object SimilarPhotoScreenRoute : NavRoute(Routes.SIMILAR_PHOTO_SCREEN)
    data object BlurPhotosScreenRoute : NavRoute(Routes.BLUR_PHOTOS_SCREEN)
    data object DuplicateVideoScreenRoute : NavRoute(Routes.DUPLICATE_VIDEO_SCREEN)
    data object SimilarVideoScreenRoute : NavRoute(Routes.SIMILAR_VIDEO_SCREEN)
    data object AllVideosScreenRoute : NavRoute(Routes.ALL_VIDEOS_SCREEN)
    data object ScreenshotPhotosScreenRoute : NavRoute(Routes.SCREENSHOT_PHOTOS_SCREEN)
    data object ScreenRecordingsScreenRoute : NavRoute(Routes.SCREEN_RECORDINGS_SCREEN)
    data object TrashPhotosScreenRoute : NavRoute(Routes.TRASH_PHOTOS_SCREEN)
    data object DuplicateAudioScreenRoute : NavRoute(Routes.DUPLICATE_AUDIO_SCREEN)

    data object ImageCategoryListScreenRoute : NavRoute(Routes.IMAGE_CATEGORY_LIST_SCREEN) {
        fun createRoute(categoryId: String) =
            "IMAGE_CATEGORY_LIST_SCREEN/${java.net.URLEncoder.encode(categoryId, "UTF-8")}"
    }

    data object InternetSpeedTestScreenRoute : NavRoute(Routes.INTERNET_SPEED_TEST_SCREEN)

    data object VideoPlayerScreenRoute : NavRoute(Routes.VIDEO_PLAYER_SCREEN) {
        fun createRoute(videoPath: String) =
            "VIDEO_PLAYER_SCREEN/${java.net.URLEncoder.encode(videoPath, "UTF-8")}"
    }

    data object ImageViewerScreenRoute : NavRoute(Routes.IMAGE_VIEWER_SCREEN) {
        fun createRoute(imagePath: String) =
            "IMAGE_VIEWER_SCREEN/${java.net.URLEncoder.encode(imagePath, "UTF-8")}"
    }
}
