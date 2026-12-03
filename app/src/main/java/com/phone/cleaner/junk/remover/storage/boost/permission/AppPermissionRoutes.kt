package com.phone.cleaner.junk.remover.storage.boost.permission

import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

object AppPermissionRoutes {

    private val mediaAccessRoutes = setOf(
        NavRoute.AiSmartScreenRoute.route,
        NavRoute.SwipeGalleryScreenRoute.route,
        NavRoute.SwipeTrashScreenRoute.route,
        NavRoute.WACleanerScreenRoute.route,
        NavRoute.DuplicatePhotoScreenRoute.route,
        NavRoute.SimilarPhotoScreenRoute.route,
        NavRoute.BlurPhotosScreenRoute.route,
        NavRoute.DuplicateVideoScreenRoute.route,
        NavRoute.SimilarVideoScreenRoute.route,
        NavRoute.AllVideosScreenRoute.route,
        NavRoute.ScreenshotPhotosScreenRoute.route,
        NavRoute.ScreenRecordingsScreenRoute.route,
        NavRoute.TrashPhotosScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.PhotoCompressScreenRoute.route,
        NavRoute.VideosCompressScreenRoute.route,
        NavRoute.PhotoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressSuccessScreenRoute.route,
    )

    private val mediaAccessRoutePrefixes = listOf(
        "WA_SEE_ALL_SCREEN/",
        "IMAGE_CATEGORY_LIST_SCREEN/",
        "VIDEO_PLAYER_SCREEN/",
        "IMAGE_VIEWER_SCREEN/",
    )

    private val audioAccessRoutes = setOf(
        NavRoute.DuplicateAudioScreenRoute.route,
        NavRoute.WAAudioSeeAllScreenRoute.route,
    )

    private val optionalAudioAccessRoutes = setOf(
        NavRoute.WACleanerScreenRoute.route,
    )

    private val contactsRoutes = setOf(
        NavRoute.ContactsScreenRoute.route,
        NavRoute.ContactDuplicateNamesScreenRoute.route,
        NavRoute.ContactDuplicateNumbersScreenRoute.route,
        NavRoute.ContactDuplicateEmailsScreenRoute.route,
        NavRoute.ContactIncompleteNamesScreenRoute.route,
        NavRoute.ContactIncompleteNumbersScreenRoute.route,
        NavRoute.ContactWithoutNameScreenRoute.route,
        NavRoute.ContactAllContactsScreenRoute.route,
        NavRoute.ContactBackupContactsScreenRoute.route,
        NavRoute.ContactBackupDetailScreenRoute.route,
    )

    private const val CONTACT_BACKUP_DETAIL_PREFIX = "CONTACT_BACKUP_DETAIL_SCREEN/"

    fun permissionsForRoute(route: String): List<AppPermission> =
        listOfNotNull(permissionForRoute(route))

    fun optionalPermissionsForRoute(route: String): List<AppPermission> =
        if (route in optionalAudioAccessRoutes) listOf(AppPermission.AudioAccess) else emptyList()

    fun permissionForRoute(route: String): AppPermission? = when {
        route in mediaAccessRoutes -> AppPermission.MediaAccess
        mediaAccessRoutePrefixes.any { route.startsWith(it) } -> AppPermission.MediaAccess
        route in audioAccessRoutes -> AppPermission.AudioAccess
        route in contactsRoutes -> AppPermission.ReadContacts
        route.startsWith(CONTACT_BACKUP_DETAIL_PREFIX) -> AppPermission.ReadContacts
        else -> null
    }
}
