package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneActionTarget
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDetailsSettings

/** What the button says: the thing to do, phrased as an instruction. */
@get:StringRes
val FixMyPhoneActionTarget.labelRes: Int
    get() = when (this) {
        FixMyPhoneActionTarget.JUNK_CLEANER -> R.string.fix_action_junk_cleaner
        FixMyPhoneActionTarget.FILE_CLEANER -> R.string.fix_action_file_cleaner
        FixMyPhoneActionTarget.COMPRESS_MEDIA -> R.string.fix_action_compress
        FixMyPhoneActionTarget.APP_CLEANER -> R.string.fix_action_app_cleaner
        FixMyPhoneActionTarget.PROCESS_MANAGER -> R.string.fix_action_process_manager
        FixMyPhoneActionTarget.BATTERY_MANAGER -> R.string.fix_action_battery_manager
        FixMyPhoneActionTarget.BATTERY_USAGE -> R.string.fix_action_battery_usage
        FixMyPhoneActionTarget.APP_USAGE -> R.string.fix_action_app_usage
        FixMyPhoneActionTarget.APP_ACTIVITY -> R.string.fix_action_app_activity
        FixMyPhoneActionTarget.DATA_USAGE -> R.string.fix_action_data_usage
        FixMyPhoneActionTarget.INTERNET_SPEED_TEST -> R.string.fix_action_speed_test
        FixMyPhoneActionTarget.DEVICE_INFO -> R.string.fix_action_device_info
        FixMyPhoneActionTarget.APP_DETAILS_SETTINGS -> R.string.fix_action_app_settings
        FixMyPhoneActionTarget.APP_DATA_USAGE_SETTINGS -> R.string.fix_action_app_data_settings
        FixMyPhoneActionTarget.PLAY_STORE -> R.string.fix_action_play_store
        FixMyPhoneActionTarget.WIFI_SETTINGS -> R.string.fix_action_wifi_settings
        FixMyPhoneActionTarget.GRANT_USAGE_ACCESS -> R.string.fix_action_grant_usage
        FixMyPhoneActionTarget.GRANT_NOTIFICATION_ACCESS -> R.string.fix_action_grant_notifications
    }

/**
 * Where the action lands, said the way a person would.
 *
 * A plan step names its destination so the trip is never a surprise, but it names it in
 * ordinary words — "Free up space", not "Junk Cleaner" — because the point of Fix My Phone is
 * that the user never had to learn which tool does what.
 */
@get:StringRes
val FixMyPhoneActionTarget.featureNameRes: Int
    get() = when (this) {
        FixMyPhoneActionTarget.JUNK_CLEANER -> R.string.fix_feature_junk_cleaner
        FixMyPhoneActionTarget.FILE_CLEANER -> R.string.fix_feature_file_cleaner
        FixMyPhoneActionTarget.COMPRESS_MEDIA -> R.string.fix_feature_compress
        FixMyPhoneActionTarget.APP_CLEANER -> R.string.fix_feature_app_cleaner
        FixMyPhoneActionTarget.PROCESS_MANAGER -> R.string.fix_feature_process_manager
        FixMyPhoneActionTarget.BATTERY_MANAGER -> R.string.fix_feature_battery_manager
        FixMyPhoneActionTarget.BATTERY_USAGE -> R.string.fix_feature_battery_usage
        FixMyPhoneActionTarget.APP_USAGE -> R.string.fix_feature_app_usage
        FixMyPhoneActionTarget.APP_ACTIVITY -> R.string.fix_feature_app_activity
        FixMyPhoneActionTarget.DATA_USAGE -> R.string.fix_feature_data_usage
        FixMyPhoneActionTarget.INTERNET_SPEED_TEST -> R.string.fix_feature_speed_test
        FixMyPhoneActionTarget.DEVICE_INFO -> R.string.fix_feature_device_info
        FixMyPhoneActionTarget.APP_DETAILS_SETTINGS,
        FixMyPhoneActionTarget.APP_DATA_USAGE_SETTINGS,
        FixMyPhoneActionTarget.WIFI_SETTINGS,
        FixMyPhoneActionTarget.GRANT_USAGE_ACCESS,
        FixMyPhoneActionTarget.GRANT_NOTIFICATION_ACCESS,
        -> R.string.fix_feature_android_settings

        FixMyPhoneActionTarget.PLAY_STORE -> R.string.fix_feature_play_store
    }

/** The in-app destination, or null for the targets that leave the app entirely. */
val FixMyPhoneActionTarget.navRoute: String?
    get() = when (this) {
        FixMyPhoneActionTarget.JUNK_CLEANER -> NavRoute.JunkCleanerScreenRoute.route
        FixMyPhoneActionTarget.FILE_CLEANER -> NavRoute.FileCleanerScreenRoute.route
        FixMyPhoneActionTarget.COMPRESS_MEDIA -> NavRoute.CompressGraphRoute.route
        FixMyPhoneActionTarget.APP_CLEANER -> NavRoute.AppCleanerScreenRoute.route
        FixMyPhoneActionTarget.PROCESS_MANAGER -> NavRoute.ProcessManagerScreenRoute.route
        FixMyPhoneActionTarget.BATTERY_MANAGER -> NavRoute.BatteryManagerScreenRoute.route
        FixMyPhoneActionTarget.BATTERY_USAGE -> NavRoute.BatteryUsageScreenRoute.route
        FixMyPhoneActionTarget.APP_USAGE -> NavRoute.AppUsageScreenRoute.route
        FixMyPhoneActionTarget.APP_ACTIVITY -> NavRoute.AppActivityDetailsScreenRoute.route
        FixMyPhoneActionTarget.DATA_USAGE -> NavRoute.DataUsageScreenRoute.route
        FixMyPhoneActionTarget.INTERNET_SPEED_TEST -> NavRoute.InternetSpeedTestScreenRoute.route
        FixMyPhoneActionTarget.DEVICE_INFO -> NavRoute.DeviceInfoScreenRoute.route
        else -> null
    }

/**
 * Opens what an action points at, and reports back only once it actually went somewhere.
 *
 * In-app destinations go through the permission manager keyed on the route they are heading
 * for, so a step inherits exactly the gate its target screen already declares — Fix My Phone
 * asks for nothing of its own. When that gate turns the step back, [onOpened] is not called,
 * and nothing is queued up to be verified for a trip that never happened.
 */
fun runFixMyPhoneAction(
    action: FixMyPhoneAction,
    context: Context,
    navController: NavHostController,
    permissionManager: AppPermissionManager,
    onOpened: (FixMyPhoneAction) -> Unit,
) {
    val route = action.target.navRoute
    if (route != null) {
        permissionManager.runWithRoute(route) {
            onOpened(action)
            navController.navigate(route)
        }
        return
    }

    val packageName = action.app?.packageName
    when (action.target) {
        FixMyPhoneActionTarget.APP_DETAILS_SETTINGS ->
            packageName?.let { context.openAppDetailsSettings(it) }

        FixMyPhoneActionTarget.APP_DATA_USAGE_SETTINGS ->
            packageName?.let { context.openAppDataUsageSettings(it) }

        FixMyPhoneActionTarget.PLAY_STORE ->
            packageName?.let { ProcessManagerAppActions.openPlayStore(context, it) }

        FixMyPhoneActionTarget.WIFI_SETTINGS -> context.openWifiSettings()

        // The grants have no in-app screen to gate: the toggle only exists in Settings, so
        // the action is to put the user in front of it.
        FixMyPhoneActionTarget.GRANT_USAGE_ACCESS ->
            permissionManager.openPermissionSettings(context, AppPermission.UsageAccess)

        FixMyPhoneActionTarget.GRANT_NOTIFICATION_ACCESS ->
            permissionManager.openPermissionSettings(context, AppPermission.NotificationAccess)

        else -> Unit
    }

    onOpened(action)
}

private fun Context.openWifiSettings() {
    val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // A build with no Wi-Fi settings screen still has the top-level settings app.
        runCatching {
            startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
