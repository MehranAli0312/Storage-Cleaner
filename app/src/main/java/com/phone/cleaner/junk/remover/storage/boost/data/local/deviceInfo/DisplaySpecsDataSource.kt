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

        return context.resources.displayMetrics
    }

    private fun hdrSupported(display: Display?): Boolean? {
        if (display == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        return runCatching { display.isHdr }.getOrNull()
    }

    private fun defaultDisplay(): Display? = runCatching {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE)
            as? DisplayManager
        displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
    }.getOrNull()

    private fun diagonalInches(metrics: DisplayMetrics): Float? {
        if (metrics.xdpi <= 0f || metrics.ydpi <= 0f) return null

        val widthInches = metrics.widthPixels / metrics.xdpi
        val heightInches = metrics.heightPixels / metrics.ydpi
        val diagonal = sqrt(widthInches * widthInches + heightInches * heightInches)

        return diagonal.takeIf { it.isFinite() && it > 0f }
    }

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

        const val MAX_BRIGHTNESS = 255f
    }
}
