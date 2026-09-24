package com.phone.cleaner.junk.remover.storage.boost.ui.common.applist

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekAction
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AppPeekStat
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val PeekCardShape = RoundedCornerShape(28.dp)
private val ActionsCardShape = RoundedCornerShape(24.dp)
private val IconShape = RoundedCornerShape(18.dp)
private val StatShape = RoundedCornerShape(16.dp)
private val BadgeShape = RoundedCornerShape(11.dp)
private const val PEEK_START_SCALE = 0.86f
private const val ACTION_TINT_ALPHA = 0.12f
private const val HINT_ALPHA = 0.8f

@Composable
fun AppPeekDialog(
    packageName: String,
    appName: String,
    stats: List<AppPeekStat>,
    actions: List<AppPeekAction>,
    onDismiss: () -> Unit,
    badge: AppPeekBadge? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val lift = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            lift.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .graphicsLayer {
                        val scale = PEEK_START_SCALE + (1f - PEEK_START_SCALE) * lift.value
                        scaleX = scale
                        scaleY = scale
                        alpha = lift.value.coerceIn(0f, 1f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppPeekCard(
                    packageName = packageName,
                    appName = appName,
                    badge = badge,
                    stats = stats,
                )
                AppPeekActionsCard(
                    actions = actions,
                    onDismiss = onDismiss,
                )
                Text(
                    text = stringResource(R.string.am_tap_outside_to_close),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = HINT_ALPHA),
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AppPeekCard(
    packageName: String,
    appName: String,
    badge: AppPeekBadge?,
    stats: List<AppPeekStat>,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = PeekCardShape)
            .clip(PeekCardShape)
            .background(colorScheme.secondaryContainer)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(
                packageName = packageName,
                contentDescription = appName,
                fallbackRes = R.drawable.ic_apk_cache,
                modifier = Modifier
                    .size(60.dp)
                    .clip(IconShape),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName.ifBlank { packageName },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = packageName,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
                if (badge != null) {
                    Text(
                        text = badge.text,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(BadgeShape)
                            .background(badge.background)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badge.content,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
        if (stats.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                stats.forEach { stat ->
                    PeekStat(stat = stat, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PeekStat(
    stat: AppPeekStat,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(StatShape)
            .background(colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(
            text = stat.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
            modifier = Modifier.basicMarquee()
        )
        Text(
            text = stat.value,
            modifier = Modifier
                .padding(top = 6.dp)
                .basicMarquee(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground,
            ),
            maxLines = 2,
        )
        if (stat.caption != null) {
            Text(
                text = stat.caption,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .basicMarquee(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AppPeekActionsCard(
    actions: List<AppPeekAction>,
    onDismiss: () -> Unit,
) {
    val dividerColor = AppTheme.extendedColors.stroke
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = ActionsCardShape)
            .clip(ActionsCardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 4.dp),
    ) {
        actions.forEachIndexed { index, action ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                    color = dividerColor
                )
            }
            PeekActionRow(
                action = action,
                onClick = {
                    onDismiss()
                    action.onClick()
                },
            )
        }
    }
}

@Composable
private fun PeekActionRow(
    action: AppPeekAction,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(action.tint.copy(alpha = ACTION_TINT_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(action.iconRes),
                contentDescription = null,
                tint = action.tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = action.label,
            modifier = Modifier.weight(1f).basicMarquee(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = action.labelColor ?: MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
        if (action.trailing != null) {
            Text(
                text = action.trailing,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.extendedColors.accentGreen,
                ),
                maxLines = 1,
            )
        }
    }
}
