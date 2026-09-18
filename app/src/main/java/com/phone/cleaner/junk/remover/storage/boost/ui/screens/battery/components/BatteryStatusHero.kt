package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LtrLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

@Composable
fun BatteryStatusHero(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val level = state.level.coerceIn(0, 100)
    val progress = level / 100f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800),
        label = "battery_fill",
    )
    val levelColor = batteryLevelColor(level)

    if (compact) {
        BatteryStatusHeroCompact(
            state = state,
            level = level,
            animatedProgress = animatedProgress,
            levelColor = levelColor,
            modifier = modifier,
        )
    } else {
        BatteryStatusHeroFull(
            state = state,
            level = level,
            animatedProgress = animatedProgress,
            levelColor = levelColor,
            modifier = modifier,
        )
    }
}

@Composable
internal fun BatteryStatusHeroFull(
    state: BatteryUiState,
    level: Int,
    animatedProgress: Float,
    levelColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        levelColor.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ),
            )
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BatteryGlyph(
            progress = animatedProgress,
            color = levelColor,
            modifier = Modifier.size(width = 72.dp, height = 112.dp),
        )

        Spacer(modifier = Modifier.width(18.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.battery_level),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 0.4.sp,
                ),
            )

            LtrLayout {
                Row(
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = "$level",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 52.sp,
                        ),
                    )
                    Text(
                        text = "%",
                        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = levelColor,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BatteryChip(text = state.chargeStatus, accent = levelColor)
                BatteryChip(
                    text = state.powerStatus,
                    accent = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
            }
        }
    }
}

@Composable
internal fun BatteryStatusHeroCompact(
    state: BatteryUiState,
    level: Int,
    animatedProgress: Float,
    levelColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BatteryGlyph(
            progress = animatedProgress,
            color = levelColor,
            modifier = Modifier.size(width = 34.dp, height = 52.dp),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$level%",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = "${state.chargeStatus} · ${state.powerStatus}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun BatteryChip(
    text: String,
    accent: Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accent.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        maxLines = 1,
    )
}

@Composable
internal fun BatteryGlyph(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)
    val track = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.06f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tipH = h * 0.08f
        val tipW = w * 0.38f
        val bodyTop = tipH
        val bodyH = h - tipH
        val stroke = (w * 0.08f).coerceIn(2.5f, 4.5f)
        val radius = CornerRadius(w * 0.18f, w * 0.18f)
        val inset = stroke

        drawRoundRect(
            color = outline,
            topLeft = Offset((w - tipW) / 2f, 0f),
            size = Size(tipW, tipH + radius.x),
            cornerRadius = CornerRadius(tipW * 0.25f, tipW * 0.25f),
        )

        drawRoundRect(
            color = track,
            topLeft = Offset(inset, bodyTop + inset),
            size = Size(w - inset * 2f, bodyH - inset * 2f),
            cornerRadius = radius,
        )

        val fillFrac = progress.coerceIn(0f, 1f)
        val innerH = bodyH - inset * 2f
        val fillH = innerH * fillFrac
        if (fillH > 0f) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = 0.75f), color),
                    startY = bodyTop + inset + innerH - fillH,
                    endY = bodyTop + inset + innerH,
                ),
                topLeft = Offset(inset, bodyTop + inset + innerH - fillH),
                size = Size(w - inset * 2f, fillH),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            )
        }

        drawRoundRect(
            color = outline,
            topLeft = Offset(stroke / 2f, bodyTop + stroke / 2f),
            size = Size(w - stroke, bodyH - stroke),
            cornerRadius = radius,
            style = Stroke(width = stroke),
        )
    }
}

internal fun batteryLevelColor(level: Int): Color = when {
    level <= 20 -> Color(0xFFEF4444)
    level <= 50 -> Color(0xFFF59E0B)
    else -> AppMainColor
}
