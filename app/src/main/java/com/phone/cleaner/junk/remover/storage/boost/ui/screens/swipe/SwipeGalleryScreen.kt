package com.phone.cleaner.junk.remover.storage.boost.ui.screens.swipe

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaCleanEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionActionBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SwipeGalleryViewModel
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

private enum class SwipeDecision { KEEP, DELETE }

@Composable
fun SwipeGalleryScreen(
    navController: NavHostController,
    viewModel: SwipeGalleryViewModel,
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasStorageAccess = permissionState.isGranted(AppPermission.MediaAccess)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(hasStorageAccess) {
        if (hasStorageAccess) viewModel.loadImages(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SwipeHeader(
            current = when {
                state.totalCount == 0 -> 0
                state.current == null -> state.totalCount
                else -> state.reviewedCount + 1
            },
            total = state.totalCount,
            canShare = state.current != null,
            onMenuClick = { navController.navigateOnClick(NavRoute.SettingScreenRoute.route) },
            onShare = { state.current?.let { shareImage(context, it.path) } },
        )

        when {
            !hasStorageAccess -> MediaCleanEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            state.isLoading -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            state.errorMessage != null -> MediaCleanEmptyHint(
                modifier = Modifier.weight(1f),
                message = state.errorMessage.orEmpty(),
            )

            state.current == null -> MediaCleanEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(
                    if (state.totalCount == 0) R.string.swipe_no_photos else R.string.swipe_all_reviewed,
                ),
            )

            else -> SwipeCardStack(
                current = state.current!!,
                next = state.next,
                onDecision = { decision ->
                    when (decision) {
                        SwipeDecision.KEEP -> viewModel.keepCurrent()
                        SwipeDecision.DELETE -> viewModel.trashCurrent()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }

        SelectionActionBar(
            visible = true,
            title = pluralStringResource(
                R.plurals.swipe_items_in_trash,
                state.trash.size,
                state.trash.size,
            ),
            actionLabel = stringResource(R.string.empty_trash),
            actionColor = MaterialTheme.colorScheme.primary,
            enabled = hasStorageAccess && state.trash.isNotEmpty(),
            onAction = { navController.navigateOnClick(NavRoute.SwipeTrashScreenRoute.route) },
        )
    }
}

@Composable
private fun SwipeHeader(
    current: Int,
    total: Int,
    canShare: Boolean,
    onMenuClick: () -> Unit,
    onShare: () -> Unit,
) {
    AppBarMixTitle(
        text = AnnotatedString(stringResource(R.string.swipe_photo_title)),
        navItem = {
            Icon(
                painter = painterResource(R.drawable.ic_menu_drawer),
                contentDescription = stringResource(R.string.item_settings),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.bounceClick(onClick = onMenuClick),
            )
        },
        menuItems = {
            SwipeHeaderActions(
                current = current,
                total = total,
                canShare = canShare,
                onShare = onShare,
            )
        },
    )
}

@Composable
private fun SwipeHeaderActions(
    current: Int,
    total: Int,
    canShare: Boolean,
    onShare: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.swipe_progress, current, total),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .then(if (canShare) Modifier.bounceClick(onClick = onShare) else Modifier)
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.share),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_share_app),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SwipeCardStack(
    current: MediaFile,
    next: MediaFile?,
    onDecision: (SwipeDecision) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val scope = rememberCoroutineScope()
        val threshold = with(density) { 92.dp.toPx() }
        val exitDistance = with(density) { maxWidth.toPx() * 1.35f }
        var offsetX by remember(current.path) { mutableFloatStateOf(0f) }
        var isSettling by remember(current.path) { androidx.compose.runtime.mutableStateOf(false) }

        suspend fun finishSwipe(decision: SwipeDecision) {
            if (isSettling) return
            isSettling = true
            val target = if (decision == SwipeDecision.KEEP) exitDistance else -exitDistance
            animate(
                initialValue = offsetX,
                targetValue = target,
                animationSpec = tween(durationMillis = 220),
            ) { value, _ -> offsetX = value }
            onDecision(decision)
        }

        if (next != null) {
            PhotoCard(
                file = next,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 5.dp)
                    .graphicsLayer {
                        scaleX = 0.965f
                        scaleY = 0.965f
                    },
            )
        }

        PhotoCard(
            file = current,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = offsetX
                    rotationZ = (offsetX / exitDistance) * 12f
                }
                .draggable(
                    enabled = !isSettling,
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offsetX = (offsetX + delta).coerceIn(-exitDistance, exitDistance)
                    },
                    onDragStopped = {
                        when {
                            offsetX >= threshold -> finishSwipe(SwipeDecision.KEEP)
                            offsetX <= -threshold -> finishSwipe(SwipeDecision.DELETE)
                            else -> animate(
                                initialValue = offsetX,
                                targetValue = 0f,
                                animationSpec = spring(),
                            ) { value, _ -> offsetX = value }
                        }
                    },
                ),
        )

        val labelAlpha = (abs(offsetX) / threshold).coerceIn(0f, 1f)
        if (labelAlpha > 0f) {
            SwipeStamp(
                text = stringResource(
                    if (offsetX > 0f) R.string.swipe_like else R.string.delete,
                ),
                color = if (offsetX > 0f) Color(0xFF16B86A) else MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(if (offsetX > 0f) Alignment.TopStart else Alignment.TopEnd)
                    .padding(top = 34.dp, start = 30.dp, end = 30.dp)
                    .graphicsLayer { alpha = labelAlpha },
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SwipeCircleButton(
                icon = R.drawable.ic_delete,
                color = MaterialTheme.colorScheme.error,
                contentDescription = stringResource(R.string.delete),
                onClick = { scope.launch { finishSwipe(SwipeDecision.DELETE) } },
            )
            SwipeCircleButton(
                icon = R.drawable.ic_check_mark,
                color = Color(0xFF20C997),
                contentDescription = stringResource(R.string.swipe_keep),
                onClick = { scope.launch { finishSwipe(SwipeDecision.KEEP) } },
            )
        }
    }
}

@Composable
private fun PhotoCard(
    file: MediaFile,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface),
    ) {
        AsyncImage(
            model = File(file.path),
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(92.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        )
    }
}

@Composable
private fun SwipeStamp(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .border(3.dp, color, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        style = MaterialTheme.typography.headlineSmall.copy(
            color = color,
            fontWeight = FontWeight.ExtraBold,
        ),
    )
}

@Composable
private fun SwipeCircleButton(
    icon: Int,
    color: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .shadow(8.dp, CircleShape, spotColor = color)
            .clip(CircleShape)
            .background(color)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(28.dp),
        )
    }
}

private fun shareImage(context: Context, path: String) {
    val resolver = context.contentResolver
    val contentUri = if (path.startsWith("content://")) {
        path.toUri()
    } else {
        resolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DATA}=?",
            arrayOf(path),
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    cursor.getLong(0),
                )
            } else null
        }
    } ?: return

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
}
