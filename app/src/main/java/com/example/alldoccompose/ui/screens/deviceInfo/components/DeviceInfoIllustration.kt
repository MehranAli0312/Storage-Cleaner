package com.example.alldoccompose.ui.screens.deviceInfo.components

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.ui.common.LottieView

/** The 100dp artwork the Device, Camera and Display tabs open with. */
@Composable
internal fun DeviceInfoIllustration(
    @RawRes animationRes: Int,
    modifier: Modifier = Modifier,
) {
    LottieView(
        animationRes = animationRes,
        modifier = modifier.size(100.dp),
    )
}
