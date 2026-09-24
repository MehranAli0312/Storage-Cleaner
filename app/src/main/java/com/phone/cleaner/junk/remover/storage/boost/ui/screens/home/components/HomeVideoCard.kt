package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeVideoCardAccent
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val CardHeight = 62.dp
private val CardShape = RoundedCornerShape(16.dp)
private val IconCircleSize = 33.dp
private val PlayGlyphWidth = 11.dp
private val PlayGlyphHeight = 14.dp
private const val SUBTITLE_ALPHA = 0.75f

@Composable
fun HomeVideoCard(
    title: String,
    cardState: HomeFeatureCardState,
    accent: HomeVideoCardAccent,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = accent.toCardColors()

    Row(
        modifier = modifier
            .height(CardHeight)
            .bounceClick(onClick = onClick)
            .clip(CardShape)
            .background(color = colors.container)
            .padding(start = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(IconCircleSize)
                .clip(CircleShape)
                .background(color = colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play_triangle),
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(width = PlayGlyphWidth, height = PlayGlyphHeight),
            )
        }

        Spacer(modifier = Modifier.width(9.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.content,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )

            if (cardState is HomeFeatureCardState.Ready) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.home_tile_count_size,
                        cardState.itemCount,
                        cardState.sizeLabel,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.content.copy(alpha = SUBTITLE_ALPHA),
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
        }
    }
}

private data class HomeVideoCardColors(
    val container: Color,
    val content: Color,
    val accent: Color,
    val onAccent: Color,
)

@Composable
private fun HomeVideoCardAccent.toCardColors(): HomeVideoCardColors {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    return when (this) {
        HomeVideoCardAccent.Primary -> HomeVideoCardColors(
            container = colorScheme.primaryContainer,
            content = colorScheme.onPrimaryContainer,
            accent = colorScheme.primary,
            onAccent = colorScheme.onPrimary,
        )

        HomeVideoCardAccent.Secondary -> HomeVideoCardColors(
            container = colorScheme.tertiaryContainer,
            content = colorScheme.onTertiaryContainer,
            accent = colorScheme.tertiary,
            onAccent = colorScheme.onTertiary,
        )

        HomeVideoCardAccent.Tertiary -> HomeVideoCardColors(
            container = extendedColors.softAccentOrange,
            content = extendedColors.onSoftAccentOrange,
            accent = extendedColors.accentOrange,
            onAccent = extendedColors.onAccentOrange,
        )

        HomeVideoCardAccent.Quaternary -> HomeVideoCardColors(
            container = extendedColors.softAccentGreen,
            content = extendedColors.onSoftAccentGreen,
            accent = extendedColors.accentGreen,
            onAccent = extendedColors.onAccentGreen,
        )
    }
}
