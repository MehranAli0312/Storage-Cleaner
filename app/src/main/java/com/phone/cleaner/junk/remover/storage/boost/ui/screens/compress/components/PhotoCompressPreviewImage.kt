package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.ImageCompressor
import com.phone.cleaner.junk.remover.storage.boost.util.photoJpegQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

private val CompareHandleRadius = 18.dp
private val CompareBadgeColor = Color.Black.copy(alpha = 0.68f)
private val comparisonDispatcher = Dispatchers.IO.limitedParallelism(1)

private data class ComparisonPreview(val photo: ImageBitmap?)

@Composable
internal fun PhotoCompressPreviewImage(path: String, compressionLevel: Int) {
    val context = LocalContext.current
    val request = remember(context, path) {
        ImageRequest.Builder(context)
            .data(File(path))
            .build()
    }
    val quality = compressionLevel.photoJpegQuality()
    var preview by remember(path, quality) { mutableStateOf<ComparisonPreview?>(null) }
    var originalReady by remember(path) { mutableStateOf(false) }
    var originalFailed by remember(path) { mutableStateOf(false) }
    var split by rememberSaveable(path) { mutableFloatStateOf(0.5f) }

    LaunchedEffect(path, quality) {
        delay(110)
        preview = withContext(comparisonDispatcher) {
            ComparisonPreview(ImageCompressor.compressedPreview(path, quality)?.asImageBitmap())
        }
    }

    val compressed = preview?.photo
    val canCompare = originalReady && compressed != null
    val compareLabel = stringResource(R.string.photo_compress_compare)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth.toFloat()
        val inset = with(LocalDensity.current) { (CompareHandleRadius + 2.dp).toPx() }
            .coerceAtMost(width / 2f)
        val travel = (width - inset * 2f).coerceAtLeast(1f)
        val dividerX = { inset + travel * (if (isRtl) 1f - split else split) }
        val dragState = rememberDraggableState { delta ->
            val forwardDelta = if (isRtl) -delta else delta
            split = (split + forwardDelta / travel).coerceIn(0f, 1f)
        }
        val compareModifier = if (canCompare) {
            Modifier
                .draggable(state = dragState, orientation = Orientation.Horizontal)
                .semantics {
                    contentDescription = compareLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(split, 0f..1f)
                    setProgress { value ->
                        val next = value.coerceIn(0f, 1f)
                        if (abs(split - next) < 0.001f) false else {
                            split = next
                            true
                        }
                    }
                }
        } else {
            Modifier
        }

        Box(Modifier.fillMaxSize().then(compareModifier)) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onSuccess = {
                    originalReady = true
                    originalFailed = false
                },
                onError = {
                    originalReady = false
                    originalFailed = true
                },
            )

            if (canCompare) {
                Image(
                    bitmap = compressed,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .drawWithContent {
                            val divider = dividerX()
                            clipRect(
                                left = if (isRtl) 0f else divider,
                                right = if (isRtl) divider else size.width,
                            ) {
                                this@drawWithContent.drawContent()
                            }
                        },
                )
                PhotoCompareDivider(dividerX)
                PhotoCompareBadge(stringResource(R.string.original), Modifier.align(Alignment.TopStart))
                PhotoCompareBadge(stringResource(R.string.compressed), Modifier.align(Alignment.TopEnd))
            } else if (originalFailed || (preview != null && compressed == null)) {
                PhotoCompareBadge(
                    stringResource(R.string.photo_compress_compare_unavailable),
                    Modifier.align(Alignment.TopEnd),
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp)
                        .background(CompareBadgeColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoCompareBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(12.dp)
            .background(CompareBadgeColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun PhotoCompareDivider(dividerX: () -> Float) {
    Canvas(Modifier.fillMaxSize()) {
        val x = dividerX()
        val grip = Offset(x, center.y)
        val radius = CompareHandleRadius.toPx()
        val outline = 1.5.dp.toPx()
        val chevron = 3.5.dp.toPx()
        val arrowInset = 4.dp.toPx()

        drawLine(CompareBadgeColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 3.dp.toPx())
        drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), strokeWidth = outline)
        drawCircle(CompareBadgeColor, radius, grip)
        drawCircle(Color.White, radius - outline / 2f, grip, style = Stroke(outline))

        val arrows = Path().apply {
            moveTo(x - arrowInset, grip.y - chevron)
            lineTo(x - arrowInset - chevron, grip.y)
            lineTo(x - arrowInset, grip.y + chevron)
            moveTo(x + arrowInset, grip.y - chevron)
            lineTo(x + arrowInset + chevron, grip.y)
            lineTo(x + arrowInset, grip.y + chevron)
        }
        drawPath(arrows, Color.White, style = Stroke(outline, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
