package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

sealed class PermissionGuide(
    val key: String,
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val messageRes: Int,
    val steps: List<PermissionGuideStep>,
) {
    data object AllFilesAccess : PermissionGuide(
        key = "all_files_access",
        titleRes = R.string.permission_all_files_title,
        messageRes = R.string.permission_all_files_message,
        steps = listOf(PermissionGuideStep.TurnOnApp),
    )

    data object LegacyStorageAppDetails : PermissionGuide(
        key = "legacy_storage_app_details",
        titleRes = R.string.permission_all_files_title,
        messageRes = R.string.permission_all_files_message,
        steps = listOf(PermissionGuideStep.AllowInAppDetails(R.string.permission_guide_storage)),
    )

    data object ModifySystemSettings : PermissionGuide(
        key = "modify_system_settings",
        titleRes = R.string.permission_modify_settings_title,
        messageRes = R.string.permission_modify_settings_message,
        steps = listOf(PermissionGuideStep.TurnOnApp),
    )

    data object UsageAccessDirect : PermissionGuide(
        key = "usage_access_direct",
        titleRes = R.string.permission_usage_title,
        messageRes = R.string.permission_usage_access_message,
        steps = listOf(PermissionGuideStep.TurnOnApp),
    )

    data object UsageAccessList : PermissionGuide(
        key = "usage_access_list",
        titleRes = R.string.permission_usage_title,
        messageRes = R.string.permission_usage_access_message,
        steps = listOf(PermissionGuideStep.FindAppInList),
    )

    data object NotificationAccess : PermissionGuide(
        key = "notification_access",
        titleRes = R.string.permission_notification_title,
        messageRes = R.string.permission_notification_access_message,
        steps = listOf(PermissionGuideStep.FindAppInList),
    )

    data object ContactsAppDetails : PermissionGuide(
        key = "contacts_app_details",
        titleRes = R.string.permission_contacts_title,
        messageRes = R.string.permission_contacts_message,
        steps = listOf(PermissionGuideStep.AllowInAppDetails(R.string.contacts)),
    )

    data object CalendarAppDetails : PermissionGuide(
        key = "calendar_app_details",
        titleRes = R.string.permission_calendar_title,
        messageRes = R.string.permission_calendar_message,
        steps = listOf(PermissionGuideStep.AllowInAppDetails(R.string.permission_guide_calendar)),
    )

    data object AccessibilityServiceDetails : PermissionGuide(
        key = "accessibility_service_details",
        titleRes = R.string.accessibility,
        messageRes = R.string.accessibility_permission_message,
        steps = listOf(PermissionGuideStep.TurnOnService),
    )

    data object AccessibilityServiceList : PermissionGuide(
        key = "accessibility_service_list",
        titleRes = R.string.accessibility,
        messageRes = R.string.accessibility_permission_message,
        steps = listOf(
            PermissionGuideStep.OpenInstalledApps,
            PermissionGuideStep.SelectServiceAndTurnOn,
        ),
    )

    data object CleanerAccessibilityDetails : PermissionGuide(
        key = "cleaner_accessibility_details",
        titleRes = R.string.accessibility,
        messageRes = R.string.app_cache_accessibility_message,
        steps = listOf(PermissionGuideStep.TurnOnService),
    )

    data object CleanerAccessibilityList : PermissionGuide(
        key = "cleaner_accessibility_list",
        titleRes = R.string.accessibility,
        messageRes = R.string.app_cache_accessibility_message,
        steps = listOf(
            PermissionGuideStep.OpenInstalledApps,
            PermissionGuideStep.SelectServiceAndTurnOn,
        ),
    )

    data object AppNotifications : PermissionGuide(
        key = "app_notifications",
        titleRes = R.string.settings_notifications,
        messageRes = R.string.settings_notifications_desc,
        steps = listOf(PermissionGuideStep.TurnOnAppNotifications),
    )

    companion object {
        private val allGuides: List<PermissionGuide> by lazy {
            listOf(
                AllFilesAccess,
                LegacyStorageAppDetails,
                ModifySystemSettings,
                UsageAccessDirect,
                UsageAccessList,
                NotificationAccess,
                ContactsAppDetails,
                CalendarAppDetails,
                AccessibilityServiceDetails,
                AccessibilityServiceList,
                CleanerAccessibilityDetails,
                CleanerAccessibilityList,
                AppNotifications,
            )
        }

        fun fromKey(key: String?): PermissionGuide? = allGuides.firstOrNull { it.key == key }
    }
}
