package com.phone.cleaner.junk.remover.storage.boost.permission

import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

object AppPermissionRoutes {

    private val allFilesAccessRoutes = setOf(
        NavRoute.AiSmartScreenRoute.route,
        NavRoute.JunkCleanerScreenRoute.route,
        NavRoute.WACleanerScreenRoute.route,
        NavRoute.WAAudioSeeAllScreenRoute.route,
        NavRoute.WADocSeeAllScreenRoute.route,
        NavRoute.FileCleanerScreenRoute.route,
        NavRoute.RemoveDuplicateScreenRoute.route,
        NavRoute.DuplicatePhotoScreenRoute.route,
        NavRoute.SimilarPhotoScreenRoute.route,
        NavRoute.BlurPhotosScreenRoute.route,
        NavRoute.DuplicateVideoScreenRoute.route,
        NavRoute.SimilarVideoScreenRoute.route,
        NavRoute.AllVideosScreenRoute.route,
        NavRoute.ScreenshotPhotosScreenRoute.route,
        NavRoute.ScreenRecordingsScreenRoute.route,
        NavRoute.TrashPhotosScreenRoute.route,
        NavRoute.DuplicateAudioScreenRoute.route,
        NavRoute.DuplicateFileScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.PhotoCompressScreenRoute.route,
        NavRoute.VideosCompressScreenRoute.route,
        NavRoute.PhotoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressSuccessScreenRoute.route,
    )

    fun permissionsForRoute(route: String): List<AppPermission> =
        listOfNotNull(permissionForRoute(route))

    fun permissionForRoute(route: String): AppPermission? {
        if (route in allFilesAccessRoutes) return AppPermission.AllFilesAccess
        if (route.startsWith("WA_SEE_ALL_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("IMAGE_CATEGORY_LIST_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("VIDEO_PLAYER_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("IMAGE_VIEWER_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        return null
    }
}
