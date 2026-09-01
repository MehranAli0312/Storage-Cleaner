package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

/** What asking for the notification permission should do on this device, right now. */
enum class NotificationPermissionStep {
    /** Nothing to ask for: below Android 13, or already granted. */
    NONE,

    /** The one-shot system dialog is still available. */
    SYSTEM_DIALOG,

    /** The dialog is spent; only the app's own settings page can undo a refusal. */
    APP_SETTINGS,
}

/**
 * Where the notification permission is asked for, in one place.
 *
 * Two screens need it — onboarding, which is the only moment most users will ever be asked,
 * and Settings, which is the only way back afterwards. Having one function decide keeps the
 * one-shot rule in a single place: Android raises the dialog once per install, and a second
 * `launch()` after a refusal does nothing at all, silently. Code that does not track that
 * ends up with a switch the user taps repeatedly to no effect.
 */
object NotificationPermissionRequest {

    fun nextStep(granted: Boolean, alreadyAsked: Boolean): NotificationPermissionStep = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> NotificationPermissionStep.NONE
        granted -> NotificationPermissionStep.NONE
        alreadyAsked -> NotificationPermissionStep.APP_SETTINGS
        else -> NotificationPermissionStep.SYSTEM_DIALOG
    }

    /**
     * Opens this app's notification settings.
     *
     * Wrapped because the action is not guaranteed to resolve on every OEM build, and a
     * missing settings screen must not take the app down with it.
     */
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
