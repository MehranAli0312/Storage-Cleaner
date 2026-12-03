package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardSlide

private val AnimationPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
private const val COMPLETION_PROGRESS = 0.999f

@Composable
internal fun OnboardContentPage(
    slide: OnboardSlide,
    isActive: Boolean,
    onProgressChanged: (Float) -> Unit,
    onAnimationComplete: () -> Unit,
) {
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.RawRes(slide.animationRes),
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        isPlaying = isActive,
        restartOnPlay = true,
    )
    var completionDispatched by remember(slide.animationRes) { mutableStateOf(false) }

    LaunchedEffect(isActive) {
        if (!isActive) {
            completionDispatched = false
        }
    }

    LaunchedEffect(isActive, progress) {
        if (isActive) {
            onProgressChanged(progress.coerceIn(0f, 1f))
            if (progress >= COMPLETION_PROGRESS && !completionDispatched) {
                completionDispatched = true
                onAnimationComplete()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(AnimationPadding),
        contentAlignment = Alignment.Center,
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}
