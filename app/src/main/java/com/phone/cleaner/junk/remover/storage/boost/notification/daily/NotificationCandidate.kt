package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.config.FeatureFlags
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

/**
 * Which side of the threshold counts as worth saying something about.
 *
 * Most signals are problems that grow — junk, duplicates, WhatsApp media — and cross their
 * threshold from below. Free storage is the opposite: it is a problem as it *falls*, so its
 * score has to rise as the reading drops.
 */
enum class ThresholdDirection { ABOVE, BELOW }

/**
 * One thing the app might say tonight, and the measurement that earns it the right to.
 *
 * Every candidate names the screen it opens, because a notification that lands on the
 * dashboard makes the user do the finding again; and every candidate is scored from a real
 * reading, because a message without a device-specific number is the kind of noise this app
 * exists to remove.
 */
enum class NotificationCandidate(
    val id: String,
    val signal: SignalType,
    val direction: ThresholdDirection,
    val defaultThreshold: Double,
    val defaultWeight: Double,
    val route: String,
    val isReward: Boolean = false,
) {
    STORAGE(
        id = "c_storage",
        signal = SignalType.FREE_STORAGE_PERCENT,
        direction = ThresholdDirection.BELOW,
        defaultThreshold = 15.0,
        defaultWeight = 1.2,
        route = ROUTE_RECLAIM_SPACE,
    ),
    JUNK(
        id = "c_junk",
        signal = SignalType.JUNK_TOTAL_BYTES,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 500.0 * BYTES_PER_MB,
        defaultWeight = 1.0,
        route = NavRoute.JunkCleanerScreenRoute.route,
    ),
    DUPLICATE(
        id = "c_duplicate",
        signal = SignalType.DUPLICATE_PHOTO_COUNT,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 30.0,
        defaultWeight = 0.9,
        route = NavRoute.DuplicatePhotoScreenRoute.route,
    ),
    WHATSAPP(
        id = "c_whatsapp",
        signal = SignalType.WHATSAPP_MEDIA_BYTES,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 1024.0 * BYTES_PER_MB,
        defaultWeight = 0.9,
        route = NavRoute.WACleanerScreenRoute.route,
    ),
    UNUSED_APPS(
        id = "c_unused_apps",
        signal = SignalType.UNUSED_APPS_COUNT,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 3.0,
        defaultWeight = 0.8,
        route = NavRoute.AppCleanerScreenRoute.route,
    ),

    /**
     * The one candidate that reports something the app already did rather than something
     * left to do. It lands on the notification tally the App Usage feature already keeps.
     */
    BLOCKED(
        id = "c_blocked",
        signal = SignalType.BLOCKED_NOTIFICATIONS_WEEK,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 100.0,
        defaultWeight = 0.8,
        route = ROUTE_NOTIFICATION_STATS,
        isReward = true,
    ),
    SCREENSHOTS(
        id = "c_screenshots",
        signal = SignalType.SCREENSHOT_COUNT,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 50.0,
        defaultWeight = 0.7,
        route = NavRoute.ScreenshotPhotosScreenRoute.route,
    ),
    COMPRESS(
        id = "c_compress",
        signal = SignalType.COMPRESSIBLE_SAVINGS_BYTES,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 500.0 * BYTES_PER_MB,
        defaultWeight = 0.7,
        route = NavRoute.CompressGraphRoute.route,
    ),
    RAM(
        id = "c_ram",
        signal = SignalType.RAM_USED_PERCENT,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 85.0,
        defaultWeight = 0.6,
        route = ROUTE_PROCESS_MANAGER,
    ),
    DATA(
        id = "c_data",
        signal = SignalType.DATA_USAGE_PERCENT,
        direction = ThresholdDirection.ABOVE,
        defaultThreshold = 80.0,
        defaultWeight = 0.5,
        route = NavRoute.DataUsageScreenRoute.route,
    ),
    ;

    companion object {

        fun byId(id: String): NotificationCandidate? = entries.firstOrNull { it.id == id }
    }
}

private const val BYTES_PER_MB = 1024.0 * 1024.0

/** The App Usage list already ranked by notifications posted — no screen of its own. */
private val ROUTE_NOTIFICATION_STATS: String
    get() = NavRoute.AppActivityDetailsScreenRoute.createRoute(AppUsageMetric.NOTIFICATIONS)

/** Process Manager opens to everything running, with no app pre-selected. */
private val ROUTE_PROCESS_MANAGER: String
    get() = NavRoute.ProcessManagerScreenRoute.createRoute()

/**
 * Where a message lands when the screen it is really about is one the user cannot reach.
 *
 * AI Cleaner is finished and routed, but it is held back behind
 * [FeatureFlags.isAiCleanerEnabled] and the tools menu filters it out for that reason. A
 * notification navigates by route rather than through that menu, so the filter never sees
 * it — which would leave the one screen the user cannot find anywhere in the app as the
 * one a notification opens for them. These two make the same decision the menu already
 * makes, and hand the messages back to AI Cleaner on the day the flag flips.
 */
internal val ROUTE_RECLAIM_SPACE: String
    get() = if (FeatureFlags.isAiCleanerEnabled) {
        NavRoute.AiCleanerScreenRoute.route
    } else {
        // The fastest space back, and the card Home already leads with.
        NavRoute.JunkCleanerScreenRoute.route
    }

/** Where a report on what was freed sends the user next. */
internal val ROUTE_WHAT_IS_NEXT: String
    get() = if (FeatureFlags.isAiCleanerEnabled) {
        NavRoute.AiCleanerScreenRoute.route
    } else {
        // The menu of everything still worth clearing, AI Cleaner already filtered out of it.
        NavRoute.ToolsScreenRoute.route
    }
