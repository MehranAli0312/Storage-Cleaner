package com.phone.cleaner.junk.remover.storage.boost.ui.animation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Fade + slide-up entrance with per-item stagger delay.
 * Use on LazyVerticalGrid items: `.staggeredEnter(index = index)`.
 */
fun Modifier.staggeredEnter(
    index: Int,
    staggerDelayMillis: Int = AppAnimation.STAGGER_DELAY_MS,
    slideOffset: Dp = AppAnimation.ENTER_SLIDE_OFFSET_DP.dp,
): Modifier = composed {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(index * staggerDelayMillis.toLong())
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = AppAnimation.SPRING_DAMPING_RATIO),
        label = "staggerAlpha_$index",
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else slideOffset,
        animationSpec = spring(dampingRatio = AppAnimation.SPRING_DAMPING_RATIO),
        label = "staggerOffsetY_$index",
    )

    this
        .offset(y = offsetY)
        .graphicsLayer { this.alpha = alpha }
}
