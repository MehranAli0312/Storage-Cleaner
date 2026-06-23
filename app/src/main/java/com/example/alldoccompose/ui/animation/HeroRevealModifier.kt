package com.example.alldoccompose.ui.animation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Slide down from top + fade-in. Use on hero containers that should enter as one block.
 */
fun Modifier.slideDownReveal(
    visible: Boolean,
    slideOffset: Dp = AppAnimation.HERO_REVEAL_SLIDE_OFFSET_DP.dp,
): Modifier = composed {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = AppAnimation.SPRING_DAMPING_RATIO),
        label = "heroRevealAlpha",
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else -slideOffset,
        animationSpec = spring(dampingRatio = AppAnimation.SPRING_DAMPING_RATIO),
        label = "heroRevealOffsetY",
    )

    this
        .offset(y = offsetY)
        .graphicsLayer { this.alpha = alpha }
}
