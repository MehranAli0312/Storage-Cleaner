package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * Where a recommended action sends the user.
 *
 * Every entry is a screen or a system page the app already has. Fix My Phone diagnoses and
 * then hands the problem over — it never cleans, stops or changes anything itself, so there
 * is no target here that does not simply open something.
 */
enum class FixMyPhoneActionTarget {
    JUNK_CLEANER,
    FILE_CLEANER,
    COMPRESS_MEDIA,
    APP_CLEANER,
    PROCESS_MANAGER,
    BATTERY_MANAGER,
    BATTERY_USAGE,
    APP_USAGE,
    APP_ACTIVITY,
    DATA_USAGE,
    INTERNET_SPEED_TEST,
    DEVICE_INFO,
    APP_DETAILS_SETTINGS,
    APP_DATA_USAGE_SETTINGS,
    PLAY_STORE,
    WIFI_SETTINGS,
    GRANT_USAGE_ACCESS,
    GRANT_NOTIFICATION_ACCESS,
}

/**
 * What returning from this target can be checked against.
 *
 * The mapping is deliberately narrow. Freeing storage moves a number the device will report
 * again; stopping background apps moves another; the Battery Manager writes two settings that
 * can simply be read back. Everything else — a speed test, an app's own settings page, a
 * permission grant — leaves nothing this app can measure before and after, and an empty set
 * is what stops the UI from claiming otherwise.
 */
val FixMyPhoneActionTarget.verifiableMetrics: Set<FixMyPhoneMetric>
    get() = when (this) {
        FixMyPhoneActionTarget.JUNK_CLEANER,
        FixMyPhoneActionTarget.FILE_CLEANER,
        FixMyPhoneActionTarget.COMPRESS_MEDIA,
        FixMyPhoneActionTarget.APP_CLEANER,
        -> setOf(FixMyPhoneMetric.FREE_STORAGE)

        FixMyPhoneActionTarget.BATTERY_MANAGER ->
            setOf(FixMyPhoneMetric.BRIGHTNESS, FixMyPhoneMetric.SCREEN_TIMEOUT)

        FixMyPhoneActionTarget.PROCESS_MANAGER -> setOf(FixMyPhoneMetric.RUNNING_APPS)

        else -> emptySet()
    }

/**
 * One thing the user can do about a finding.
 *
 * [app] is set only by targets that act on a single package — the app's own settings page, its
 * data usage page, its store listing — and is null everywhere else.
 */
data class FixMyPhoneAction(
    val target: FixMyPhoneActionTarget,
    val app: FixMyPhoneApp? = null,
)
