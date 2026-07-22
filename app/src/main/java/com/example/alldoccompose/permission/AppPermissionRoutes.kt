package com.example.alldoccompose.permission

import com.example.alldoccompose.ui.graph.NavRoute

object AppPermissionRoutes {

    private val allFilesAccessRoutes = setOf(
        NavRoute.JunkCleanerScreenRoute.route,
        NavRoute.AiCleanerScreenRoute.route,
        NavRoute.WACleanerScreenRoute.route,
        NavRoute.WAAudioSeeAllScreenRoute.route,
        NavRoute.WADocSeeAllScreenRoute.route,
        NavRoute.AiApkSeeAllScreenRoute.route,
        NavRoute.AiLargeFilesSeeAllScreenRoute.route,
        NavRoute.FileCleanerScreenRoute.route,
        NavRoute.AppCleanerScreenRoute.route,
        NavRoute.RemoveDuplicateScreenRoute.route,
        NavRoute.DuplicatePhotoScreenRoute.route,
        NavRoute.DuplicateVideoScreenRoute.route,
        NavRoute.DuplicateAudioScreenRoute.route,
        NavRoute.DuplicateFileScreenRoute.route,
        NavRoute.CompressGraphRoute.route,
        NavRoute.PhotoCompressScreenRoute.route,
        NavRoute.VideosCompressScreenRoute.route,
        NavRoute.PhotoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressPreviewScreenRoute.route,
        NavRoute.VideoCompressSuccessScreenRoute.route,
    )

    private val modifySettingsRoutes = setOf(
        NavRoute.BatteryManagerScreenRoute.route,
    )

    fun permissionForRoute(route: String): AppPermission? {
        if (route in modifySettingsRoutes) return AppPermission.ModifySystemSettings
        if (route in allFilesAccessRoutes) return AppPermission.AllFilesAccess
        if (route.startsWith("WA_SEE_ALL_SCREEN/") ||
            route.startsWith("AI_MEDIA_SEE_ALL_SCREEN/")
        ) {
            return AppPermission.AllFilesAccess
        }
        return null
    }
}
