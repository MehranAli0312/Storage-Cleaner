package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.media3.ui.R as Media3R
import java.io.File

private const val SEEK_INCREMENT_MS = 5_000L
private object PreviewControlsScrimTag

@OptIn(UnstableApi::class)
@Composable
fun VideoCompressPreviewPlayer(
    path: String,
    modifier: Modifier = Modifier,
    playWhenReady: Boolean = true,
    useControls: Boolean = true,
    controllerBottomInsetPx: Int = 0,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fadeHeightPx = with(LocalDensity.current) { PreviewSizeFadeHeight.roundToPx() }
    val uri = remember(path) { Uri.fromFile(File(path)) }

    val exoPlayer = remember(path) {
        ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(SEEK_INCREMENT_MS)
            .setSeekForwardIncrementMs(SEEK_INCREMENT_MS)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
                this.playWhenReady = playWhenReady
            }
    }

    LaunchedEffect(playWhenReady, exoPlayer) {
        exoPlayer.playWhenReady = playWhenReady
        if (!playWhenReady) {
            exoPlayer.pause()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP,
                -> {
                    exoPlayer.playWhenReady = false
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = {
            PlayerView(context).apply {
                player = exoPlayer
                this.useController = useControls
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                installPreviewControlsScrim(fadeHeightPx)
            }
        },
        update = { playerView ->
            playerView.player = exoPlayer
            playerView.useController = useControls
            val controller = playerView.findViewById<View>(Media3R.id.exo_controller)
            if (controller != null && controller.paddingBottom != controllerBottomInsetPx) {
                controller.updatePadding(bottom = controllerBottomInsetPx)
            }
            playerView.overlayFrameLayout
                ?.findViewWithTag<PreviewControlsScrim>(PreviewControlsScrimTag)
                ?.setOverlayInset(controllerBottomInsetPx)
        },
        modifier = modifier,
    )
}

@OptIn(UnstableApi::class)
private fun PlayerView.installPreviewControlsScrim(fadeHeightPx: Int) {
    val overlay = overlayFrameLayout ?: return
    val scrim = PreviewControlsScrim(context, fadeHeightPx).apply {
        tag = PreviewControlsScrimTag
        visibility = View.INVISIBLE
    }
    overlay.addView(
        scrim,
        FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, fadeHeightPx, Gravity.BOTTOM),
    )
    findViewById<View>(Media3R.id.exo_controls_background)?.background = null
    findViewById<View>(Media3R.id.exo_bottom_bar)?.background = null

    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
        scrim.setControlsShowing(visibility == View.VISIBLE)
    })
    scrim.setControlsShowing(findViewById<View>(Media3R.id.exo_controller)?.visibility == View.VISIBLE)
}

private class PreviewControlsScrim(context: Context, private val fadeHeightPx: Int) : View(context) {
    private val controlsHeightPx = resources.getDimensionPixelSize(Media3R.dimen.exo_styled_progress_margin_bottom) +
        resources.getDimensionPixelSize(Media3R.dimen.exo_styled_progress_layout_height)
    private val paint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, fadeHeightPx.coerceAtLeast(1).toFloat(),
            android.graphics.Color.TRANSPARENT, PreviewSizeScrimColor.toArgb(), Shader.TileMode.CLAMP,
        )
    }
    private var sizeOverlayInsetPx = 0
    private var controlsShowing = false

    fun setOverlayInset(insetPx: Int) {
        if (sizeOverlayInsetPx == insetPx) return
        sizeOverlayInsetPx = insetPx
        syncLayout()
    }

    fun setControlsShowing(showing: Boolean) {
        if (controlsShowing == showing) return
        controlsShowing = showing
        syncLayout()
    }

    private fun syncLayout() {
        val params = layoutParams as? FrameLayout.LayoutParams ?: return
        // Extend through the reserved fade area to meet the solid size band.
        val bottomMargin = (sizeOverlayInsetPx - fadeHeightPx).coerceAtLeast(0)
        val height = if (controlsShowing) fadeHeightPx * 2 + controlsHeightPx else fadeHeightPx
        if (params.bottomMargin != bottomMargin || params.height != height) {
            params.bottomMargin = bottomMargin
            params.height = height
            layoutParams = params
        }
        visibility = if (sizeOverlayInsetPx > 0) VISIBLE else INVISIBLE
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
