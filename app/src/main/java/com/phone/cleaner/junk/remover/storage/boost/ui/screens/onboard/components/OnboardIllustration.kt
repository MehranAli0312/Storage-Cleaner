package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardIllustration
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import kotlin.math.abs
import kotlin.math.min

private const val PAGE_TILT_DEGREES = -18f
private const val PAGE_FADE = 0.35f
private const val CAMERA_DISTANCE = 12f
private val ArtDrift = 7.dp

@Composable
internal fun OnboardIllustration(
    illustration: OnboardIllustration,
    drift: State<Float>,
    pageOffset: () -> Float,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Box(
        modifier = modifier.graphicsLayer {
            val offset = pageOffset()
            rotationY = offset * PAGE_TILT_DEGREES
            alpha = 1f - min(abs(offset), 1f) * PAGE_FADE
            cameraDistance = CAMERA_DISTANCE * density
        },
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawArt { drawPedestal(colors) },
        )
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = drift.value * ArtDrift.toPx() }
                .drawArt {
                    when (illustration) {
                        OnboardIllustration.CleanOrb -> drawCleanOrbArt(colors)
                        OnboardIllustration.SpeedGauge -> drawSpeedGaugeArt(colors)
                        OnboardIllustration.Shield -> drawShieldArt(colors)
                    }
                },
        )
    }
}

private fun Modifier.drawArt(block: DrawScope.() -> Unit): Modifier = drawBehind {
    val artScale = min(size.width / ART_WIDTH, size.height / ART_HEIGHT)
    translate(
        left = (size.width - ART_WIDTH * artScale) / 2f,
        top = (size.height - ART_HEIGHT * artScale) / 2f,
    ) {
        scale(artScale, pivot = Offset.Zero) { block() }
    }
}
