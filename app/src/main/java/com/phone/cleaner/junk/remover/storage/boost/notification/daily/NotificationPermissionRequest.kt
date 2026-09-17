package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionGuide
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionSettingsLauncher
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionSettingsRequest

enum class NotificationPermissionStep {
    NONE,

    SYSTEM_DIALOG,

    APP_SETTINGS,
}

object NotificationPermissionRequest {

    fun nextStep(granted: Boolean, alreadyAsked: Boolean): NotificationPermissionStep = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> NotificationPermissionStep.NONE
        granted -> NotificationPermissionStep.NONE
        alreadyAsked -> NotificationPermissionStep.APP_SETTINGS
        else -> NotificationPermissionStep.SYSTEM_DIALOG
    }

    fun openAppNotificationSettings(context: Context) {
        PermissionSettingsLauncher.open(
            context = context,
            requests = listOf(
                PermissionSettingsRequest(
                    intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    guide = PermissionGuide.AppNotifications,
                ),
            ),
        )
    }
}
