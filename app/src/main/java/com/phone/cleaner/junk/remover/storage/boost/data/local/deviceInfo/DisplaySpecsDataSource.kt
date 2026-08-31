package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import kotlin.math.sqrt

/**
 * The panel's own numbers, not the app window's.
 *
 * `WindowMetrics` reports the full display bounds from API 30, which is what a spec sheet
 * means by resolution; below that the display's real metrics give the same answer. Reading
 * the app's own metrics instead would shrink with split screen or a cutout.
 */
class DisplaySpecsDataSource(
    private val context: Context,
) {

    fun getDisplaySpecs(): DisplaySpecs {
        val metrics = realDisplayMetrics()
        val display = defaultDisplay()
        val bounds = displayBounds() ?: (metrics.widthPixels to metrics.heightPixels)

        return DisplaySpecs(
            widthPixels = bounds.first,
            heightPixels = bounds.second,
            densityDpi = metrics.densityDpi,
            densityBucket = densityBucket(metrics.densityDpi),
            xDpi = metrics.xdpi.takeIf { it > 0f },
            yDpi = metrics.ydpi.takeIf { it > 0f },
            diagonalInches = diagonalInches(metrics),
            refreshRateHz = display?.refreshRate?.takeIf { it > 0f },
            hdrSupported = hdrSupported(display),
            brightnessPercent = brightnessPercent(),
            screenTimeoutMs = screenTimeoutMs(),
        )
    }

    /**
     * The display's full pixel size.
     *
     * From API 30 the maximum window metrics cover the whole display including system bars,
     * which is the panel resolution. `getRealMetrics` is the equivalent below that.
     */
    private fun displayBounds(): Pair<Int, Int>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return null

        return runCatching {
            val bounds = windowManager.maximumWindowMetrics.bounds
            bounds.width() to bounds.height()
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun realDisplayMetrics(): DisplayMetrics {
        val metrics = DisplayMetrics()
        val display = defaultDisplay()

        if (display != null) {
            runCatching { display.getRealMetrics(metrics) }
                .onSuccess { return metrics }
        }

        // Falls back to the configuration's metrics, which are still the device's density
        // even when the real ones cannot be read.
        return context.resources.displayMetrics
    }

    /**
     * Whether the panel can show HDR content.
     *
     * The platform only started answering this at API 26; below that the display genuinely
     * does not say, which is not the same as saying no.
     */
    private fun hdrSupported(display: Display?): Boolean? {
        if (display == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        return runCatching { display.isHdr }.getOrNull()
    }

    private fun defaultDisplay(): Display? = runCatching {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE)
            as? DisplayManager
        displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
    }.getOrNull()

    /** Physical diagonal, from the pixel count and the panel's own dpi in each axis. */
    private fun diagonalInches(metrics: DisplayMetrics): Float? {
        if (metrics.xdpi <= 0f || metrics.ydpi <= 0f) return null

        val widthInches = metrics.widthPixels / metrics.xdpi
        val heightInches = metrics.heightPixels / metrics.ydpi
        val diagonal = sqrt(widthInches * widthInches + heightInches * heightInches)

        return diagonal.takeIf { it.isFinite() && it > 0f }
    }

    /** Brightness as a share of the platform maximum, which is fixed at 255. */
    private fun brightnessPercent(): Int? = runCatching {
        val brightness = Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
        )
        ((brightness * 100f) / MAX_BRIGHTNESS).toInt().coerceIn(0, 100)
    }.getOrNull()

    private fun screenTimeoutMs(): Long? = runCatching {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_OFF_TIMEOUT,
        ).toLong()
    }.getOrNull()?.takeIf { it > 0L }

    /** The bucket the platform resolves resources against, for the density it reports. */
    private fun densityBucket(densityDpi: Int): String? = when {
        densityDpi <= DisplayMetrics.DENSITY_LOW -> "LDPI"
        densityDpi <= DisplayMetrics.DENSITY_MEDIUM -> "MDPI"
        densityDpi <= DisplayMetrics.DENSITY_HIGH -> "HDPI"
        densityDpi <= DisplayMetrics.DENSITY_XHIGH -> "XHDPI"
        densityDpi <= DisplayMetrics.DENSITY_XXHIGH -> "XXHDPI"
        densityDpi <= DisplayMetrics.DENSITY_XXXHIGH -> "XXXHDPI"
        else -> null
    }

    private companion object {

        /** `Settings.System.SCREEN_BRIGHTNESS` is defined over 0..255 on every release. */
        const val MAX_BRIGHTNESS = 255f
    }
}
