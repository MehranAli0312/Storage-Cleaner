package com.phone.cleaner.junk.remover.storage.boost.ui.common.applist

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val RowHighlightShape = RoundedCornerShape(18.dp)
private val IconShape = RoundedCornerShape(12.dp)
private val ShareBarHeight = 4.dp
private const val PRESSED_SCALE = 0.96f
private const val MIN_SHARE_FRACTION = 0.02f

@Composable
fun AppListRow(
    packageName: String,
    title: String,
    subtitle: String,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    share: Float? = null,
    shareColor: Color = MaterialTheme.colorScheme.primary,
    badge: (@Composable () -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PRESSED_SCALE else 1f,
        animationSpec = spring(stiffness = 300f),
        label = "appListRowPressScale",
    )
    val highlight by animateColorAsState(
        targetValue = if (isSelected) AppTheme.extendedColors.softAccent else Color.Transparent,
        label = "appListRowHighlight",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RowHighlightShape)
                .background(highlight)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick?.let { peek ->
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            peek()
                        }
                    },
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                packageName = packageName,
                contentDescription = title,
                fallbackRes = R.drawable.ic_apk_cache,
                modifier = Modifier
                    .size(42.dp)
                    .clip(IconShape),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .basicMarquee(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                        maxLines = 1,
                    )
                    badge?.invoke()
                }
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 3.dp).basicMarquee(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = subtitleColor,
                    ),
                    maxLines = 1,
                )
                if (share != null) {
                    ShareBar(
                        fraction = share,
                        color = shareColor,
                        modifier = Modifier.padding(top = 7.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            trailing()
        }
    }
}

@Composable
private fun ShareBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val target = if (fraction <= 0f) 0f else fraction.coerceIn(MIN_SHARE_FRACTION, 1f)
    val animated by animateFloatAsState(targetValue = target, label = "appListShareBar")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ShareBarHeight)
            .clip(CircleShape)
            .background(AppTheme.extendedColors.pedestalShade),
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(ShareBarHeight)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun AppListValue(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
        ),
        maxLines = 1,
    )
}

@Composable
fun AppListBadge(
    text: String,
    background: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = content,
        ),
        maxLines = 1,
    )
}
