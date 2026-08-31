package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep

/**
 * Applies each battery-saving action.
 * Returns true when the step was applied (or partially applied), false when it could not run
 * (typically missing [Settings.System.canWrite]).
 */
class BatteryOptimizeHelper(
    private val context: Context,
) {

    fun apply(step: BatteryOptimizeStep): Boolean = when (step) {
        BatteryOptimizeStep.SCREEN_TIMEOUT -> applyScreenTimeout()
        BatteryOptimizeStep.SOUND -> applyLowSound()
        BatteryOptimizeStep.BRIGHTNESS -> applyAutoBrightness()
        BatteryOptimizeStep.VIBRATION -> applyDisableVibration()
    }

    private fun applyScreenTimeout(): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                SCREEN_TIMEOUT_MS,
            )
        }.getOrDefault(false)
    }

    private fun applyLowSound(): Boolean {
        return runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            listOf(
                AudioManager.STREAM_MUSIC,
                AudioManager.STREAM_RING,
                AudioManager.STREAM_NOTIFICATION,
                AudioManager.STREAM_SYSTEM,
            ).forEach { stream ->
                val max = audio.getStreamMaxVolume(stream)
                val target = (max * LOW_VOLUME_RATIO).toInt().coerceAtLeast(0)
                audio.setStreamVolume(stream, target, 0)
            }
            true
        }.getOrDefault(false)
    }

    private fun applyAutoBrightness(): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC,
            )
        }.getOrDefault(false)
    }

    private fun applyDisableVibration(): Boolean {
        return runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (audio.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                audio.ringerMode = AudioManager.RINGER_MODE_SILENT
            }
            if (Settings.System.canWrite(context)) {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.VIBRATE_WHEN_RINGING,
                    0,
                )
            }
            true
        }.getOrDefault(false)
    }

    private companion object {
        const val SCREEN_TIMEOUT_MS = 15_000
        const val LOW_VOLUME_RATIO = 0.2f
    }
}
