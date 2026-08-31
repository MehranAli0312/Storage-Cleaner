package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.defaultShimmerTheme
import com.valentinilk.shimmer.rememberShimmer

/**
 * Fill for loading placeholder blocks.
 *
 * Derived from [MaterialTheme.colorScheme] rather than a fixed value, so it lands on the right side
 * of the surface in either theme with no light/dark branching at the call site: a dark wash in the
 * light theme, a light wash in the dark theme.
 */
val shimmerBlockColor: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)

/**
 * Shimmer tuned for the current theme.
 *
 * The library sweeps a white highlight by default, which is right on light placeholder blocks but
 * glares on dark ones, so the highlight is dialled back in dark mode.
 */
@Composable
fun rememberAppShimmer(bounds: ShimmerBounds = ShimmerBounds.View): Shimmer {
    val isDark = isSystemInDarkTheme()
    val theme = remember(isDark) {
        val highlight =
            if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.75f)
        defaultShimmerTheme.copy(
            shaderColors = listOf(
                highlight.copy(alpha = 0f),
                highlight,
                highlight.copy(alpha = 0f),
            ),
            shaderColorStops = null,
        )
    }
    return rememberShimmer(shimmerBounds = bounds, theme = theme)
}

/**
 * One placeholder block of a loading skeleton. Always use this (rather than a raw background) so
 * every skeleton in the app stays readable in both themes.
 *
 * [alpha] can be raised for the heavier bars — a title line, a thumbnail — so the skeleton reads
 * with the same hierarchy as the content it stands in for.
 */
@Composable
fun ShimmerBlock(
    modifier: Modifier = Modifier,
    corner: Dp = 6.dp,
    alpha: Float = 0.3f,
    shape: Shape = RoundedCornerShape(corner),
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)),
    )
}
