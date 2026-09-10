package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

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
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
