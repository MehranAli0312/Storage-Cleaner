package com.phone.cleaner.junk.remover.storage.boost.permission

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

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
        NavRoute.RemoveDuplicateScreenRoute.route,
        NavRoute.DuplicatePhotoScreenRoute.route,
        NavRoute.SimilarPhotoScreenRoute.route,
        NavRoute.DuplicateVideoScreenRoute.route,
        NavRoute.AllVideosScreenRoute.route,
        NavRoute.ScreenshotPhotosScreenRoute.route,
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

    /**
     * Process Manager is listed by the route it is *navigated* to, not by the pattern the
     * nav graph registers. Those are two different strings — the graph carries the optional
     * `?packageName={packageName}` argument and a plain open does not — and matching on the
     * pattern silently gated nothing at all.
     */
    private val usageAccessRoutes = setOf(
        NavRoute.AppCleanerScreenRoute.route,
        NavRoute.ProcessManagerScreenRoute.createRoute(),
        NavRoute.ProcessManagerStartScreenRoute.route,
        NavRoute.BatteryUsageScreenRoute.route,
        NavRoute.DataUsageScreenRoute.route,
    )

    private val modifySettingsRoutes = setOf(
        NavRoute.BatteryManagerScreenRoute.route,
    )

    private val calendarRoutes = setOf(
        NavRoute.CalendarCleanerScreenRoute.route,
    )

    /**
     * Contact hub ([NavRoute.ContactsScreenRoute]) is intentionally omitted:
     * the hub screen self-gates with an in-screen permission UI.
     * Sub-feature routes still use the dashboard [PermissionNoticeCard].
     */
    private val contactsRoutes = setOf(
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

    /**
     * Bottom tabs that ask for their own permission inside the screen. Showing the dashboard
     * [PermissionNoticeCard] on top of that would put two different asks on one screen — the tab's
     * own (contacts) and the tab-default All Files card — so the card stays hidden here.
     */
    private val selfGatedTabRoutes = setOf(
        NavRoute.ContactsScreenRoute.route,
    )

    fun hasInScreenPermissionUi(route: String?): Boolean = route in selfGatedTabRoutes

    fun permissionsForRoute(route: String): List<AppPermission> {
        if (route.startsWith("APP_ACTIVITY_DETAILS_SCREEN/") &&
            route.endsWith(AppUsageMetric.NOTIFICATIONS.name)
        ) {
            return listOf(AppPermission.NotificationAccess, AppPermission.UsageAccess)
        }
        return listOfNotNull(permissionForRoute(route))
    }

    fun permissionForRoute(route: String): AppPermission? {
        // Both usage tools are the same list, so what they ask for is decided by the metric
        // in the route: Notification stats leads with the tally it is built on, Screen time
        // with the usage access everything else here needs.
        if (route.startsWith("APP_ACTIVITY_DETAILS_SCREEN/")) {
            return if (route.endsWith(AppUsageMetric.NOTIFICATIONS.name)) {
                AppPermission.NotificationAccess
            } else {
                AppPermission.UsageAccess
            }
        }
        if (route in usageAccessRoutes ||
            route.startsWith("APP_USAGE_DETAIL_SCREEN") ||
            route.startsWith("DATA_USAGE_APP_SCREEN/") ||
            // The base route reaches Process Manager with nothing pre-selected; Battery
            // Drain reaches it carrying the app to select, and both read the same stats.
            route.startsWith(PROCESS_MANAGER_PREFIX)
        ) {
            return AppPermission.UsageAccess
        }
        if (route in modifySettingsRoutes) return AppPermission.ModifySystemSettings
        if (route in contactsRoutes) return AppPermission.ReadContacts
        if (route in calendarRoutes ||
            route.startsWith("CALENDAR_CLEANER_CATEGORY_SCREEN/")
        ) {
            return AppPermission.CalendarAccess
        }
        if (route in allFilesAccessRoutes) return AppPermission.AllFilesAccess
        if (route.startsWith("WA_SEE_ALL_SCREEN/") ||
            route.startsWith("AI_MEDIA_SEE_ALL_SCREEN/")
        ) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("IMAGE_CATEGORY_LIST_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("VIDEO_PLAYER_SCREEN/")) {
            return AppPermission.AllFilesAccess
        }
        if (route.startsWith("CONTACT_BACKUP_DETAIL_SCREEN/")) {
            return AppPermission.ReadContacts
        }
        return null
    }

    private const val PROCESS_MANAGER_PREFIX = "PROCESS_MANAGER_SCREEN?"
}
