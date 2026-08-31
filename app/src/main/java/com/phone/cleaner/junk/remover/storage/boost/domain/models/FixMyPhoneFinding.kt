package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * Everything a diagnosis is allowed to report.
 *
 * The list is closed on purpose: each entry is a sentence the app can stand behind, tied to a
 * rule that either measured something or admits it could not. There is no free-text finding,
 * so nothing can reach the screen that was not written down here first.
 */
enum class FixMyPhoneFindingId {
    LOW_STORAGE,
    STORAGE_FILLING_UP,
    HIGH_BATTERY_TEMPERATURE,
    WARM_WHILE_CHARGING,
    MANY_RUNNING_APPS,
    HIGH_CPU_LOAD,
    CPU_LOAD_UNAVAILABLE,
    HIGH_BRIGHTNESS,
    LONG_SCREEN_TIMEOUT,
    HEAVY_SCREEN_TIME_APP,
    UNUSED_APPS,
    NO_INTERNET,
    SLOW_WIFI_LINK,
    ON_MOBILE_DATA,
    HIGH_MOBILE_DATA,
    DATA_HEAVY_APP,
    MANY_NOTIFICATIONS,
    NOISY_APP,
    CRASHES_NOT_MEASURABLE,
    LAUNCH_TIME_NOT_MEASURABLE,
    USAGE_ACCESS_MISSING,
    NOTIFICATION_ACCESS_MISSING,
    NOTHING_MEASURED,
}

/**
 * One thing the diagnosis found, with the number it was found from.
 *
 * The measured values travel as separate optional fields rather than a formatted string: the
 * rule that raises a finding knows which of them it measured, the UI knows how to phrase that
 * finding, and neither has to agree on a sentence. A field left null was not measured, so the
 * screen shows the finding without a figure instead of inventing one.
 */
data class FixMyPhoneFinding(
    val id: FixMyPhoneFindingId,
    val confidence: FixMyPhoneConfidence,
    val actions: List<FixMyPhoneAction> = emptyList(),
    val app: FixMyPhoneApp? = null,
    val bytes: Long? = null,
    val percent: Int? = null,
    val count: Int? = null,
    val celsius: Float? = null,
    val durationMs: Long? = null,
)
