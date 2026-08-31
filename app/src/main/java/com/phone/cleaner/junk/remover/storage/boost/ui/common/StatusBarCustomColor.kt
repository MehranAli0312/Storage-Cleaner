package com.phone.cleaner.junk.remover.storage.boost.ui.common

import android.app.Activity
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.SurfaceBar
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.SurfaceBarDark

/** Status + navigation bars — global immersive policy (not caption bar). */
private val AppImmersiveBarTypes: Int =
    WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()

/**
 * App-wide immersive policy: hide status/navigation bars and use Android's native
 * transient reveal on edge swipe ([BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE]).
 *
 * Does not use timers; Android owns the transient timeout.
 * Safe to call more than once (idempotent). Prefer calling from Activity startup and
 * once from [AppSystemBars] — do **not** call from a per-composition [SideEffect]
 * that would re-hide during a transient reveal.
 */
fun Window.applyAppImmersiveSystemBars() {
    val controller = WindowCompat.getInsetsController(this, decorView)
    controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(AppImmersiveBarTypes)
}

/**
 * Central system-bar controller for the whole app:
 * - edge-to-edge + light/dark status & navigation bar colors ([enableEdgeToEdge])
 * - global immersive hide + [BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE]
 *
 * Theme/color updates run in [SideEffect]. Immersive hide runs once via
 * [DisposableEffect] so recomposition does not re-hide transient bars.
 */
@Composable
fun AppSystemBars(isDarkTheme: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return

    val activity = LocalContext.current as? ComponentActivity ?: return
    val barColor = (if (isDarkTheme) SurfaceBarDark else SurfaceBar).toArgb()
    val darkScrim = SurfaceBarDark.toArgb()

    SideEffect {
        val statusBarStyle = if (isDarkTheme) {
            SystemBarStyle.dark(barColor)
        } else {
            SystemBarStyle.light(barColor, darkScrim)
        }
        val navigationBarStyle = if (isDarkTheme) {
            SystemBarStyle.dark(barColor)
        } else {
            SystemBarStyle.light(barColor, darkScrim)
        }
        activity.enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle,
        )
        // Keep swipe-transient behavior after theme/edge-to-edge updates; do not hide here.
        WindowCompat.getInsetsController(activity.window, view).systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    DisposableEffect(activity) {
        activity.window.applyAppImmersiveSystemBars()
        onDispose {
            // Policy is app-lifetime; nothing to restore for other activities.
        }
    }
}

@Composable
fun getActivity(): Activity? {
    return LocalContext.current as? Activity
}
