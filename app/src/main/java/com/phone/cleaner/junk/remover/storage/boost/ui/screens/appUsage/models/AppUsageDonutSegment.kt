package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.models

import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageEntry

/** One wedge of the overview ring: a name, its share of the day, and its colour. */
data class AppUsageDonutSegment(
    val label: String,
    val fraction: Float,
    val color: Color,
)

object AppUsageDonutSegments {

    /** How many apps the ring names before the rest are gathered together. */
    const val TOP_APP_COUNT = 5

    private val AppColors = listOf(
        Color(0xFF1E9BF0),
        Color(0xFFFFA51F),
        Color(0xFF00C853),
        Color(0xFF7B1FA2),
        Color(0xFFE31EC3),
    )

    private val OthersColor = Color(0xFFE3342B)

    /**
     * The five heaviest apps of the day, plus everything else.
     *
     * The ring is drawn against [screenOnTimeMs] — the whole time the screen was on —
     * rather than against the five wedges alone, so what the ring adds up to is the same
     * figure printed in its middle. Everything the five do not account for falls into
     * "Others": the apps below them, and the time on screen that no installed app claims.
     */
    fun from(
        apps: List<AppUsageEntry>,
        screenOnTimeMs: Long,
        othersLabel: String,
    ): List<AppUsageDonutSegment> {
        val topApps = apps
            .filter { it.measure.screenTimeMs > 0L }
            .sortedByDescending { it.measure.screenTimeMs }
            .take(TOP_APP_COUNT)
        if (topApps.isEmpty()) return emptyList()

        val topTotalMs = topApps.sumOf { it.measure.screenTimeMs }
        // Foreground time can add up past the measured screen-on time on some devices;
        // widening the total keeps every wedge a real share instead of overflowing the ring.
        val totalMs = maxOf(screenOnTimeMs, topTotalMs)
        if (totalMs <= 0L) return emptyList()

        val segments = topApps.mapIndexed { index, app ->
            AppUsageDonutSegment(
                label = app.appName,
                fraction = app.measure.screenTimeMs.toFloat() / totalMs,
                color = AppColors[index % AppColors.size],
            )
        }

        val othersMs = totalMs - topTotalMs
        if (othersMs <= 0L) return segments

        return segments + AppUsageDonutSegment(
            label = othersLabel,
            fraction = othersMs.toFloat() / totalMs,
            color = OthersColor,
        )
    }
}
