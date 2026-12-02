package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

enum class ThresholdDirection { ABOVE, BELOW }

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
}

private const val BYTES_PER_MB = 1024.0 * 1024.0

internal val ROUTE_RECLAIM_SPACE: String
    get() = NavRoute.JunkCleanerScreenRoute.route

internal val ROUTE_WHAT_IS_NEXT: String
    get() = NavRoute.ToolsScreenRoute.route
