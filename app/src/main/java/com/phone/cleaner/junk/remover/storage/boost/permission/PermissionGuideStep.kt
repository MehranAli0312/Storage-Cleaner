package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.annotation.StringRes

sealed interface PermissionGuideStep {

    data object TurnOnApp : PermissionGuideStep

    data object FindAppInList : PermissionGuideStep

    data object TurnOnAppNotifications : PermissionGuideStep

    data object OpenInstalledApps : PermissionGuideStep

    data object SelectServiceAndTurnOn : PermissionGuideStep

    data object TurnOnService : PermissionGuideStep

    data class AllowInAppDetails(
        @param:StringRes @get:StringRes val permissionNameRes: Int,
    ) : PermissionGuideStep
}
