package com.example.alldoccompose.ui.screens.components

import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

@Composable
fun LaserRevealAsyncImage(
    foregroundUrl: Any,
    backgroundUrl: Any,
    revealBackground: Boolean,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    animationSpec: AnimationSpec<Float> = tween(durationMillis = 700),
) {
    val context = LocalContext.current
    val progress by animateFloatAsState(
        targetValue = if (revealBackground) 1f else 0f,
        animationSpec = animationSpec,
        label = "laserReveal",
    )

    val imageLoader = context.imageLoader
    val (foregroundPainter, backgroundPainter) = produceState<Pair<Painter?, Painter?>>(
        initialValue = null to null,
        foregroundUrl,
        backgroundUrl,
        imageLoader,
    ) {
        suspend fun load(data: Any): Painter? = withContext(Dispatchers.IO) {
            val request = ImageRequest.Builder(context)
                .data(data)
                .allowHardware(false)
                .build()
            val result = imageLoader.execute(request)
            if (result !is SuccessResult) return@withContext null
            val bitmap = (result.drawable as? BitmapDrawable)?.bitmap ?: return@withContext null
            BitmapPainter(bitmap.asImageBitmap())
        }

        val foreground = async { load(foregroundUrl) }
        val background = async { load(backgroundUrl) }
        value = foreground.await() to background.await()
    }.value

    Box(modifier = modifier.clipToBounds()) {
        backgroundPainter?.let { painter ->
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = lerp(1.2f, 1.0f, progress)
                        scaleY = scaleX
                    },
                contentScale = contentScale,
            )
        }

        foregroundPainter?.let { painter ->
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val revealX = size.width * progress
                        drawWithLayer {
                            val laserWidth = 2.dp.toPx()
                            drawContent()
                            drawRect(
                                color = Color.Transparent,
                                blendMode = BlendMode.Clear,
                                size = Size(revealX, size.height),
                            )
                            if (progress != 0f && progress != 1f) {
                                drawRect(
                                    color = Color.White,
                                    topLeft = Offset(x = revealX - laserWidth / 2f, y = 0f),
                                    size = Size(width = laserWidth, height = size.height),
                                )
                            }
                        }
                    }
                    .graphicsLayer {
                        scaleX = lerp(1.2f, 1.0f, progress)
                        scaleY = scaleX
                    },
                contentScale = contentScale,
            )
        }
    }
}

private fun ContentDrawScope.drawWithLayer(block: ContentDrawScope.() -> Unit) {
    with(drawContext.canvas.nativeCanvas) {
        val saveCount = saveLayer(null, null)
        block()
        restoreToCount(saveCount)
    }
}
