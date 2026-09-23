package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaPeekTarget
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.durationLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlinx.coroutines.launch

private val PeekCardShape = RoundedCornerShape(28.dp)
private val PeekImageShape = RoundedCornerShape(22.dp)
private val ActionsShape = RoundedCornerShape(24.dp)
private val ChipShape = RoundedCornerShape(12.dp)
private val PeekMaxWidth = 320.dp
private const val PEEK_START_SCALE = 0.82f
private const val PEEK_START_ROTATION = 8f
private const val PEEK_REST_ROTATION = 2f
private const val GHOST_ROTATION = -5f
private const val GHOST_ALPHA = 0.35f
private const val HINT_ALPHA = 0.8f
private const val DANGER_BADGE_ALPHA = 0.12f
private const val CAMERA_DISTANCE_FACTOR = 12f
private val PeekSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow,
)

@Composable
internal fun MediaPeekDialog(
    target: MediaPeekTarget,
    kind: MediaGroupKind,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onKeepBestOnly: () -> Unit,
) {
    val scale = remember { Animatable(PEEK_START_SCALE) }
    val rotation = remember { Animatable(PEEK_START_ROTATION) }
    val tilt = remember { Animatable(-PEEK_START_ROTATION) }
    LaunchedEffect(target) {
        launch { scale.animateTo(1f, PeekSpring) }
        launch { rotation.animateTo(PEEK_REST_ROTATION, PeekSpring) }
        launch { tilt.animateTo(0f, PeekSpring) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .click(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = PeekMaxWidth)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { rotationZ = GHOST_ROTATION }
                            .clip(PeekCardShape)
                            .background(Color.White.copy(alpha = GHOST_ALPHA)),
                    )
                    PeekCard(
                        target = target,
                        kind = kind,
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            rotationZ = rotation.value
                            rotationX = tilt.value
                            cameraDistance = CAMERA_DISTANCE_FACTOR * density
                        },
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                PeekActions(
                    target = target,
                    isSelected = isSelected,
                    onOpen = onOpen,
                    onToggle = onToggle,
                    onKeepBestOnly = onKeepBestOnly,
                )
                Text(
                    text = stringResource(R.string.media_peek_dismiss_hint),
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = HINT_ALPHA),
                    ),
                )
            }
        }
    }
}

@Composable
private fun PeekCard(
    target: MediaPeekTarget,
    kind: MediaGroupKind,
    modifier: Modifier = Modifier,
) {
    val file = target.file
    val colors = AppTheme.extendedColors
    val secondary = if (kind == MediaGroupKind.VIDEO) file.durationLabel ?: file.readableDate else file.readableDate
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = PeekCardShape)
            .clip(PeekCardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .click()
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(PeekImageShape),
        ) {
            MediaThumbnailImage(file = file, modifier = Modifier.fillMaxSize())
            if (kind == MediaGroupKind.VIDEO) {
                MediaPlayBadge(size = 56.dp, modifier = Modifier.align(Alignment.Center))
            }
        }
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.media_group_file_meta,
                        file.sizeInBytes.formatStorageSize(),
                        secondary,
                    ),
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val (chipBackground, chipContent, chipLabel) = if (target.isBest) {
                Triple(colors.softAccentGreen, colors.onSoftAccentGreen, R.string.media_peek_best)
            } else {
                Triple(colors.softAccentOrange, colors.onSoftAccentOrange, R.string.media_peek_duplicate)
            }
            Text(
                text = stringResource(chipLabel),
                modifier = Modifier
                    .clip(ChipShape)
                    .background(chipBackground)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = chipContent,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PeekActions(
    target: MediaPeekTarget,
    isSelected: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onKeepBestOnly: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val colors = AppTheme.extendedColors
    val danger = MaterialTheme.colorScheme.error
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(ActionsShape)
            .click()
            .padding(vertical = 6.dp),
    ) {
        PeekActionRow(
            iconRes = R.drawable.ic_app_action_open,
            label = stringResource(R.string.media_peek_open),
            tint = primary,
            badgeColor = colors.softAccent,
            onClick = onOpen,
        )
        PeekDivider()
        PeekActionRow(
            iconRes = R.drawable.ic_check_mark,
            label = stringResource(if (isSelected) R.string.media_peek_deselect else R.string.media_peek_select),
            tint = primary,
            badgeColor = colors.softAccent,
            onClick = onToggle,
        )
        if (target.group.others.isNotEmpty()) {
            PeekDivider()
            PeekActionRow(
                iconRes = R.drawable.ic_delete,
                label = stringResource(R.string.media_peek_keep_best_only),
                tint = danger,
                badgeColor = danger.copy(alpha = DANGER_BADGE_ALPHA),
                labelColor = danger,
                trailing = stringResource(
                    R.string.selection_frees_size,
                    target.group.reclaimableBytes.formatStorageSize(),
                ),
                onClick = onKeepBestOnly,
            )
        }
    }
}

@Composable
private fun PeekActionRow(
    @DrawableRes iconRes: Int,
    label: String,
    tint: Color,
    badgeColor: Color,
    onClick: () -> Unit,
    labelColor: Color = MaterialTheme.colorScheme.onBackground,
    trailing: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            Text(
                text = trailing,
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

@Composable
private fun PeekDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(AppTheme.extendedColors.stroke),
    )
}
