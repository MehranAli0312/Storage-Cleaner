package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground

private val ProgressHeight = 4.dp
private val ProgressSpacing = 4.dp

@Composable
internal fun OnboardProgressIndicator(
    totalPages: Int,
    currentPage: Int,
    currentPageProgress: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ProgressHeight),
        horizontalArrangement = Arrangement.spacedBy(ProgressSpacing),
    ) {
        repeat(totalPages) { page ->
            val progress = when {
                page < currentPage -> 1f
                page == currentPage -> currentPageProgress
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .brandGradientBackground(CircleShape),
                )
            }
        }
    }
}
