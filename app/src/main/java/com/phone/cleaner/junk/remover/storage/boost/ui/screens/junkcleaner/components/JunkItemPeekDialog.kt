package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlinx.coroutines.launch

private val PeekShape = RoundedCornerShape(30.dp)
private val ButtonShape = RoundedCornerShape(22.dp)
private val InfoShape = RoundedCornerShape(16.dp)
private val PeekMaxWidth = 340.dp
private const val START_SCALE = 0.82f
private const val START_TILT = 14f
private const val GHOST_ROTATION = 4f
private const val GHOST_ALPHA = 0.3f
private const val HINT_ALPHA = 0.85f
private const val CAMERA_DISTANCE_FACTOR = 12f
private val PeekSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow,
)

@Composable
internal fun JunkItemPeekDialog(
    item: CleanableItem,
    type: JunkCategoryType,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
) {
    val scale = remember { Animatable(START_SCALE) }
    val tilt = remember { Animatable(START_TILT) }
    LaunchedEffect(item.id) {
        launch { scale.animateTo(1f, PeekSpring) }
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
                            .clip(PeekShape)
                            .background(Color.White.copy(alpha = GHOST_ALPHA)),
                    )
                    PeekCard(
                        item = item,
                        type = type,
                        isSelected = isSelected,
                        onDismiss = onDismiss,
                        onToggle = onToggle,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                                rotationX = tilt.value
                                cameraDistance = CAMERA_DISTANCE_FACTOR * density
                            }
                            .click { },
                    )
                }
                Text(
                    text = stringResource(R.string.junk_peek_dismiss_hint),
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
    item: CleanableItem,
    type: JunkCategoryType,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    val palette = type.style.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = PeekShape, ambientColor = colors.contactShadow, spotColor = colors.contactShadow)
            .clip(PeekShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .background(Brush.linearGradient(listOf(palette.start, palette.end))),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(10.dp),
            ) {
                JunkItemIcon(item = item, type = type, size = 44.dp)
            }
        }
        Text(
            text = item.title,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (type.showsSize) {
            Text(
                text = item.sizeBytes.formatStorageSize(),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.end,
                ),
            )
        }
        Column(
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, top = 16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InfoBlock(label = stringResource(R.string.junk_peek_category), value = stringResource(type.titleRes))
            InfoBlock(label = stringResource(R.string.junk_peek_location), value = item.id.bidiIsolate(), maxLines = 3)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PeekButton(
                label = stringResource(R.string.junk_peek_keep),
                filled = false,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            PeekButton(
                label = stringResource(if (isSelected) R.string.junk_peek_deselect else R.string.junk_peek_select),
                filled = true,
                onClick = onToggle,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun InfoBlock(label: String, value: String, maxLines: Int = 1) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(InfoShape)
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 2.dp).then(if (maxLines == 1) Modifier.basicMarquee() else Modifier),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PeekButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(ButtonShape)
            .then(
                if (filled) {
                    Modifier.background(Brush.linearGradient(listOf(AppMainColor, Icon3DVioletEnd)))
                } else {
                    Modifier.border(1.2.dp, AppTheme.extendedColors.stroke, ButtonShape)
                },
            )
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (filled) Color.White else MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}
