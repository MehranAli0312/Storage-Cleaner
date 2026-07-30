package com.example.alldoccompose.ui.screens.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.models.CleanerSuccessItem
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.theme.BrandGradient

@Composable
fun CleanerCard(
    item: CleanerSuccessItem,
    onActionClick: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val onAccent = AppTheme.extendedColors.onSoftAccent
    val onAccentMuted = AppTheme.extendedColors.onSoftAccentMuted
    val softAccent = AppTheme.extendedColors.softAccent
    val shape = RoundedCornerShape(22.dp)

    val infinite = rememberInfiniteTransition(label = "CleanerCardLux")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )
    val sheenPhase by infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheen",
    )
    val arrowNudge by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "arrow",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.45f),
                        secondary.copy(alpha = 0.55f),
                        primary.copy(alpha = 0.2f),
                    )
                ),
                shape = shape,
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        softAccent,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                        softAccent.copy(alpha = 0.85f),
                    )
                )
            )
            .bounceClick(onClick = onActionClick),
    ) {
        // Soft ambient glow in the corner
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 28.dp, y = (-24).dp)
                .size(110.dp)
                .graphicsLayer { alpha = 0.35f * glowPulse }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.55f),
                            Color.Transparent,
                        )
                    ),
                    shape = CircleShape,
                ),
        )

        // Moving diagonal sheen across the card
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val band = size.width * 0.28f
                    val center = size.width * sheenPhase
                    drawRect(
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0f to Color.Transparent,
                                0.45f to Color.White.copy(alpha = 0.08f),
                                0.5f to Color.White.copy(alpha = 0.18f),
                                0.55f to Color.White.copy(alpha = 0.08f),
                                1f to Color.Transparent,
                            ),
                            start = Offset(center - band, 0f),
                            end = Offset(center + band, size.height),
                        )
                    )
                },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 0.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Living accent rail
            Box(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .width(4.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primary.copy(alpha = 0.35f + 0.45f * glowPulse),
                                secondary,
                                primary.copy(alpha = 0.55f),
                            )
                        )
                    ),
            )

            // Icon jewel
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primary.copy(alpha = 0.28f * glowPulse),
                                    Color.Transparent,
                                )
                            ),
                            radius = size.minDimension * 0.72f,
                        )
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                primary.copy(alpha = 0.16f),
                                secondary.copy(alpha = 0.22f),
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                secondary.copy(alpha = 0.35f),
                            )
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ),
            ) {
                Image(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(item.titleRes),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = onAccent,
                        letterSpacing = 0.2.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(item.descriptionRes),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = onAccentMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.15.sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Compact luxury CTA chip
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(brush = BrandGradient.brush, shape = RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(item.actionRes),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        fontSize = 12.sp,
                    ),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(14.dp)
                        .offset(x = arrowNudge.dp),
                )
            }
        }
    }
}
