package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardSlide
import kotlin.math.abs
import kotlin.math.min

private const val LEADING_CHIP_Y = 48f
private const val TRAILING_CHIP_Y = 222f
private val ArtEdgeMargin = 16.dp
private val LeadingChipInset = 12.dp
private val TrailingChipInset = 16.dp
private const val DRIFT_DURATION_MS = 2800
private const val LEADING_CHIP_DEPTH = 1f
private const val TRAILING_CHIP_DEPTH = 1.4f
private val ChipDrift = 5.dp
private val ChipParallax = 56.dp

@Composable
internal fun OnboardContentPage(
    slide: OnboardSlide,
    pageOffset: () -> Float,
) {
    val transition = rememberInfiniteTransition(label = "onboardDrift")
    val drift = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(DRIFT_DURATION_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "onboardDriftValue",
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val artScale = min(
            (maxWidth - ArtEdgeMargin * 2).value / ART_WIDTH,
            maxHeight.value / ART_HEIGHT,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((ART_HEIGHT * artScale).dp),
        ) {
            OnboardIllustration(
                illustration = slide.illustration,
                drift = drift,
                pageOffset = pageOffset,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size((ART_WIDTH * artScale).dp, (ART_HEIGHT * artScale).dp),
            )
            OnboardStatChip(
                stat = slide.leadingStat,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = LeadingChipInset, y = (LEADING_CHIP_Y * artScale).dp)
                    .floatingDepth(drift, pageOffset, LEADING_CHIP_DEPTH),
            )
            OnboardStatChip(
                stat = slide.trailingStat,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = -TrailingChipInset, y = (TRAILING_CHIP_Y * artScale).dp)
                    .floatingDepth(drift, pageOffset, -TRAILING_CHIP_DEPTH),
            )
        }
    }
}

private fun Modifier.floatingDepth(
    drift: State<Float>,
    pageOffset: () -> Float,
    depth: Float,
): Modifier = graphicsLayer {
    translationY = drift.value * ChipDrift.toPx() * depth
    translationX = -pageOffset() * ChipParallax.toPx() * abs(depth)
}
