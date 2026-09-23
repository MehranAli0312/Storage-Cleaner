package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupOverview
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletStart
import java.text.NumberFormat

private val StackLayerShape = RoundedCornerShape(12.dp)
private const val FLOAT_DURATION_MS = 2_600
private const val FLOAT_SWAY_DEGREES = 7f
private const val FLOAT_LIFT_DP = 3f
private const val CAMERA_DISTANCE_FACTOR = 12f

internal fun MediaGroupKind.heroGradient(): List<Color> = when (this) {
    MediaGroupKind.PHOTO -> listOf(AppMainColor, Icon3DVioletEnd)
    MediaGroupKind.VIDEO -> listOf(Icon3DVioletStart, Icon3DIndigoEnd)
}

@Composable
internal fun MediaGroupHero(
    overview: MediaGroupOverview,
    kind: MediaGroupKind,
    selectedBytes: Long,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    DuplicateHeroCard(
        gradient = kind.heroGradient(),
        reclaimableBytes = overview.reclaimableBytes,
        totalBytes = overview.totalBytes,
        selectedBytes = selectedBytes,
        summary = stringResource(
            R.string.media_group_summary,
            pluralStringResource(R.plurals.media_group_count, overview.groupCount, numberFormat.format(overview.groupCount)),
            pluralStringResource(kind.itemCountRes, overview.fileCount, numberFormat.format(overview.fileCount)),
        ),
        modifier = modifier,
    ) {
        MediaHeroStack(files = overview.stackFiles, modifier = Modifier.fillMaxSize())
    }
}

@Composable
internal fun Modifier.floatingSway(): Modifier {
    val transition = rememberInfiniteTransition(label = "heroFloat")
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(FLOAT_DURATION_MS), RepeatMode.Reverse),
        label = "heroSway",
    )
    return graphicsLayer {
        rotationY = sway * FLOAT_SWAY_DEGREES
        translationY = sway * FLOAT_LIFT_DP * density
        cameraDistance = CAMERA_DISTANCE_FACTOR * density
    }
}

private data class StackLayer(val width: Dp, val height: Dp, val offsetX: Dp, val offsetY: Dp, val rotation: Float)

private val StackLayers = listOf(
    StackLayer(width = 72.dp, height = 90.dp, offsetX = 22.dp, offsetY = 10.dp, rotation = -2f),
    StackLayer(width = 62.dp, height = 78.dp, offsetX = 0.dp, offsetY = 0.dp, rotation = -14f),
    StackLayer(width = 62.dp, height = 78.dp, offsetX = 50.dp, offsetY = -6.dp, rotation = 12f),
)

@Composable
private fun MediaHeroStack(
    files: List<MediaFile>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.floatingSway(), contentAlignment = Alignment.CenterStart) {
        files.indices.reversed().forEach { index ->
            val layer = StackLayers[index]
            Box(
                modifier = Modifier
                    .offset(x = layer.offsetX, y = layer.offsetY)
                    .size(width = layer.width, height = layer.height)
                    .graphicsLayer { rotationZ = layer.rotation }
                    .shadow(elevation = 8.dp, shape = StackLayerShape)
                    .clip(StackLayerShape)
                    .background(Color.White)
                    .padding(3.dp),
            ) {
                MediaThumbnailImage(
                    file = files[index],
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp)),
                )
            }
        }
    }
}
