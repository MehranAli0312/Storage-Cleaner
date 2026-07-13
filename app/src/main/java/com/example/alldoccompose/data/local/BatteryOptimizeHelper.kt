package com.example.alldoccompose.data.local

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import com.example.alldoccompose.domain.models.BatteryOptimizeStep

/**
 * Applies each battery-saving action. Settings that need [Settings.ACTION_MANAGE_WRITE_SETTINGS]
 * are attempted best-effort; failures are swallowed so the UI progress can still complete.
 */
class BatteryOptimizeHelper(
    private val context: Context,
) {

    fun apply(step: BatteryOptimizeStep) {
        when (step) {
            BatteryOptimizeStep.SCREEN_TIMEOUT -> applyScreenTimeout()
            BatteryOptimizeStep.SOUND -> applyLowSound()
            BatteryOptimizeStep.BRIGHTNESS -> applyAutoBrightness()
            BatteryOptimizeStep.VIBRATION -> applyDisableVibration()
        }
    }

    private fun applyScreenTimeout() {
        runCatching {
            if (!Settings.System.canWrite(context)) return
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                SCREEN_TIMEOUT_MS,
            )
        }
    }

    private fun applyLowSound() {
        runCatching {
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
        }
    }

    private fun applyAutoBrightness() {
        runCatching {
            if (!Settings.System.canWrite(context)) return
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC,
            )
        }
    }

    private fun applyDisableVibration() {
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            // Prefer silent over vibrate so haptic/ring vibration stops.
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
        }
    }

    private companion object {
        const val SCREEN_TIMEOUT_MS = 15_000
        const val LOW_VOLUME_RATIO = 0.2f
    }
}
