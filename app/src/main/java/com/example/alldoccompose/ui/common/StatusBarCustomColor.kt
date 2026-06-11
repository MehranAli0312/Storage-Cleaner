package com.example.alldoccompose.ui.common

import android.app.Activity
import android.os.Build
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat


@Composable
fun LightStatusBarContent() {
    val activity = getActivity()
    val view = LocalView.current
    SideEffect {
        activity?.window?.statusBarColor = Color.Transparent.toArgb()
        // Set the status bar icons and text to white
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity?.window?.insetsController?.setSystemBarsAppearance(
                0, // clear flags
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            ViewCompat.getWindowInsetsController(view)?.isAppearanceLightStatusBars = false
        }
    }
}

@Composable
fun DarkStatusBarContent() {
    val activity = getActivity()
    val view = LocalView.current
    SideEffect {
        // Set the status bar color to white
        activity?.window?.statusBarColor = Color.Transparent.toArgb()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity?.window?.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            ViewCompat.getWindowInsetsController(view)?.isAppearanceLightStatusBars = true
        }
    }
}

@Composable
fun getActivity(): Activity? {
    return LocalContext.current as? Activity
}