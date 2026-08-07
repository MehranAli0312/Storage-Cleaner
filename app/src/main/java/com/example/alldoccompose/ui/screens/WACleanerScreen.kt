package com.example.alldoccompose.ui.screens

import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.WhatsAppMediaVM
import com.example.alldoccompose.util.WhatsAppMediaType
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.WhatsAppMediaLoadingState
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun WACleanerScreen(
    navController: NavHostController,
    vm: WhatsAppMediaVM = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadImages(context)
        vm.loadVideos(context)
        vm.loadAudios(context)
        vm.loadDocuments(context)
    }

    val imagesState by vm.imagesState.collectAsStateWithLifecycle()
    val videosState by vm.videosState.collectAsStateWithLifecycle()
    val audiosState by vm.audiosState.collectAsStateWithLifecycle()
    val documentsState by vm.documentsState.collectAsStateWithLifecycle()

    val imageItems = imagesState.allItems()
    val videoItems = videosState.allItems()
    val audioItems = audiosState.allItems()
    val documentItems = documentsState.allItems()

    val totalWaSizeBytes = imageItems.totalBytes() + videoItems.totalBytes() +
            audioItems.totalBytes() + documentItems.totalBytes()

    val (totalDeviceBytes, freeDeviceBytes) = remember {
        runCatching {
            val stat = StatFs(Environment.getExternalStorageDirectory().path)
            stat.totalBytes to stat.availableBytes
        }.getOrDefault(128L * 1024 * 1024 * 1024 to 64L * 1024 * 1024 * 1024)
    }

    val waPercent = if (totalDeviceBytes > 0) {
        ((totalWaSizeBytes.toFloat() / totalDeviceBytes.toFloat()) * 100f).coerceIn(0f, 100f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.wa_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick {
                        navController.popBackStack()
                    }
                )
            },
            menuItems = {},
        )

        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            StorageIndicatorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                waPercent = waPercent,
                waUsedBytes = totalWaSizeBytes,
                totalDeviceBytes = totalDeviceBytes,
                freeDeviceBytes = freeDeviceBytes,
            )


            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            ) {
                item {
                    MediaSection(
                        title = stringResource(R.string.images),
                        items = imageItems,
                        isLoading = imagesState.isLoading(),
                        onSeeAll = {
                            navController.navigate(
                                NavRoute.WASeeAllScreenRoute.createRoute(WhatsAppMediaType.IMAGE.name)
                            )
                        },
                        onPlay = { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
                item { MediaSectionDivider() }
                item {
                    MediaSection(
                        title = stringResource(R.string.video),
                        items = videoItems,
                        isLoading = videosState.isLoading(),
                        onSeeAll = {
                            navController.navigate(
                                NavRoute.WASeeAllScreenRoute.createRoute(WhatsAppMediaType.VIDEO.name)
                            )
                        },
                        onPlay = { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
                item { MediaSectionDivider() }
                item {
                    MediaSection(
                        title = stringResource(R.string.audio),
                        items = audioItems,
                        isLoading = audiosState.isLoading(),
                        onSeeAll = {
                            navController.navigate(NavRoute.WAAudioSeeAllScreenRoute.route)
                        },
                        onPlay = { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
                item { MediaSectionDivider() }
                item {
                    MediaSection(
                        title = stringResource(R.string.files),
                        items = documentItems,
                        isLoading = documentsState.isLoading(),
                        onSeeAll = {
                            navController.navigate(NavRoute.WADocSeeAllScreenRoute.route)
                        },
                        onPlay = { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageIndicatorCard(
    modifier: Modifier = Modifier,
    waPercent: Float,
    waUsedBytes: Long,
    totalDeviceBytes: Long,
    freeDeviceBytes: Long,
) {
    val hasData = waUsedBytes > 0L
    val targetFraction = if (hasData) (waPercent / 100f).coerceIn(0.02f, 1f) else 0f

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaProgress",
    )
    val animatedPercent by animateFloatAsState(
        targetValue = waPercent,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaPercent",
    )

    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        waPercent < 1f -> stringResource(R.string.less_than_one_percent)
        else -> stringResource(R.string.percent_label, animatedPercent.toInt())
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val onAccent = AppTheme.extendedColors.onSoftAccent
    val onAccentMuted = AppTheme.extendedColors.onSoftAccentMuted

    val infinite = rememberInfiniteTransition(label = "WaStorageLux")
    val shimmerPhase by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )
    val ripplePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ripple",
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.softAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.wa_memory_used),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = onAccentMuted,
                            letterSpacing = 0.3.sp,
                        ),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = waUsedBytes.formatStorageSize(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = onAccent,
                            fontSize = 26.sp,
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.wa_storage_of_device,
                            totalDeviceBytes.formatStorageSize(),
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = onAccentMuted,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    primary.copy(alpha = 0.18f),
                                    secondary.copy(alpha = 0.28f),
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = percentLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            fontSize = if (waPercent < 1f && hasData) 15.sp else 18.sp,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            LuxuryLinearProgress(
                progress = animatedFraction,
                showEffects = hasData && animatedFraction > 0f,
                primary = primary,
                secondary = secondary,
                trackColor = trackColor,
                shimmerPhase = shimmerPhase,
                glowPulse = glowPulse,
                ripplePhase = ripplePhase,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StorageStatChip(
                    color = primary,
                    label = stringResource(R.string.used_label),
                    value = waUsedBytes.formatStorageSize(),
                    muted = onAccentMuted,
                    strong = onAccent,
                )
                StorageStatChip(
                    color = secondary,
                    label = stringResource(R.string.device_free),
                    value = freeDeviceBytes.formatStorageSize(),
                    muted = onAccentMuted,
                    strong = onAccent,
                    alignEnd = true,
                )
            }
        }
    }
}

@Composable
private fun StorageStatChip(
    color: Color,
    label: String,
    value: String,
    muted: Color,
    strong: Color,
    alignEnd: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (!alignEnd) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.size(8.dp))
        }
        Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = muted),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = strong,
                ),
            )
        }
        if (alignEnd) {
            Spacer(Modifier.size(8.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun LuxuryLinearProgress(
    progress: Float,
    showEffects: Boolean,
    primary: Color,
    secondary: Color,
    trackColor: Color,
    shimmerPhase: Float,
    glowPulse: Float,
    ripplePhase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barHeight = 12.dp.toPx()
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f, barHeight / 2f)
        val fillWidth = (size.width * progress.coerceIn(0f, 1f)).coerceAtLeast(
            if (progress > 0f) barHeight else 0f
        )

        // Soft ambient glow behind the track
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(
                    primary.copy(alpha = 0.10f * glowPulse),
                    secondary.copy(alpha = 0.16f * glowPulse),
                    Color.Transparent,
                )
            ),
            topLeft = Offset(0f, top - 4.dp.toPx()),
            size = Size(size.width, barHeight + 8.dp.toPx()),
            cornerRadius = CornerRadius(barHeight, barHeight),
        )

        // Track
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, top),
            size = Size(size.width, barHeight),
            cornerRadius = radius,
        )

        if (fillWidth <= 0f) return@Canvas

        // Gradient fill
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(primary, secondary, primary.copy(alpha = 0.9f)),
                startX = 0f,
                endX = fillWidth,
            ),
            topLeft = Offset(0f, top),
            size = Size(fillWidth, barHeight),
            cornerRadius = radius,
        )

        if (!showEffects) return@Canvas

        // Moving shimmer highlight across the filled bar
        val shimmerCenter = fillWidth * shimmerPhase
        val shimmerHalf = fillWidth * 0.22f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    0.45f to Color.White.copy(alpha = 0.35f),
                    0.55f to Color.White.copy(alpha = 0.55f),
                    1f to Color.Transparent,
                ),
                startX = shimmerCenter - shimmerHalf,
                endX = shimmerCenter + shimmerHalf,
            ),
            topLeft = Offset(0f, top),
            size = Size(fillWidth, barHeight),
            cornerRadius = radius,
        )

        // Leading-edge glow + ripple rings
        val tipX = fillWidth - barHeight / 2f
        val tipY = size.height / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f * glowPulse),
                    secondary.copy(alpha = 0.4f * glowPulse),
                    Color.Transparent,
                ),
                center = Offset(tipX, tipY),
                radius = barHeight * 2.4f,
            ),
            radius = barHeight * 2.4f,
            center = Offset(tipX, tipY),
        )

        // Expanding ripple rings at the tip
        val rippleRadius = barHeight * (0.8f + ripplePhase * 1.8f)
        drawCircle(
            color = secondary.copy(alpha = (1f - ripplePhase) * 0.5f),
            radius = rippleRadius,
            center = Offset(tipX, tipY),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        val ripple2 = ((ripplePhase + 0.45f) % 1f)
        drawCircle(
            color = primary.copy(alpha = (1f - ripple2) * 0.35f),
            radius = barHeight * (0.8f + ripple2 * 1.8f),
            center = Offset(tipX, tipY),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )

        // Crisp tip jewel
        drawCircle(
            color = Color.White.copy(alpha = 0.95f),
            radius = barHeight * 0.32f,
            center = Offset(tipX, tipY),
        )
        drawCircle(
            color = primary,
            radius = barHeight * 0.16f,
            center = Offset(tipX, tipY),
        )
    }
}

@Composable
private fun MediaSection(
    title: String,
    items: List<WhatsAppMediaEntity>,
    isLoading: Boolean,
    onSeeAll: () -> Unit,
    onPlay: (String) -> Unit
) {
    val totalSize = remember(items) { items.sumOf { it.sizeInBytes }.formatStorageSize() }

    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLoading) title else "$title (${items.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Text(
                    text = if (isLoading) stringResource(R.string.scanning)
                    else stringResource(R.string.size_label, totalSize),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    ),
                )
            }
            if (!isLoading && items.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.clickable(onClick = onSeeAll),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when {
            isLoading -> ShimmerThumbnailRow()
            items.isEmpty() -> EmptyMediaHint(title)
            else -> ThumbnailRow(items = items) { path ->
                onPlay(path)
            }
        }
    }
}

@Composable
private fun ThumbnailRow(
    items: List<WhatsAppMediaEntity>,
    onPlay: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = items.take(20), key = { it.path }) { entity ->
            MediaThumbnail(entity = entity, onPlay = onPlay)
        }
    }
}

@Composable
private fun MediaThumbnail(
    entity: WhatsAppMediaEntity,
    onPlay: (String) -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val thumbSize = Modifier
        .size(80.dp)
        .clip(shape)

    when (entity.mediaType) {
        WhatsAppMediaType.IMAGE -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(entity.path))
                    .crossfade(true)
                    .build(),
                contentDescription = entity.name,
                contentScale = ContentScale.Crop,
                modifier = thumbSize.background(AppTheme.extendedColors.mediaPlaceholder, shape),
                error = painterResource(R.drawable.home_feature_empty_photos),
            )
        }

        WhatsAppMediaType.VIDEO -> {
            Box(
                modifier = thumbSize.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    shape
                ),
                contentAlignment = Alignment.Center,
            ) {
                // thumbPath on API 29+ is a content:// URI; on older APIs it's a file path
                val videoModel = entity.thumbnailPath
                    ?.let { path ->
                        if (path.startsWith("content://")) path.toUri() else File(path)
                    }
                // fallback: extract frame directly from the video file
                    ?: File(entity.path)

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(videoModel)
                        .crossfade(true)
                        .build(),
                    contentDescription = entity.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Image(
                    painterResource(R.drawable.ic_video_play),
                    contentDescription = stringResource(R.string.video),
                    modifier = Modifier.bounceClick { onPlay(entity.path) }
                )
            }
        }

        WhatsAppMediaType.AUDIO -> {
            Box(
                modifier = thumbSize.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    shape
                ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(R.drawable.audio_place),
                    contentDescription = stringResource(R.string.audio)
                )
            }
        }

        WhatsAppMediaType.DOCUMENT -> {
            val iconRes = docIconRes(File(entity.path).extension.lowercase())
            Box(
                modifier = thumbSize.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    shape
                ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = entity.name
                )
            }
        }
    }
}

@Composable
private fun ShimmerThumbnailRow() {
    val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.shimmer(shimmerInstance),
    ) {
        items(5) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTheme.extendedColors.mediaPlaceholder),
            )
        }
    }
}

@Composable
private fun EmptyMediaHint(type: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_wa_media_found, type),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}

@Composable
private fun MediaSectionDivider() {
    Spacer(Modifier.height(4.dp))
}


private fun docIconRes(ext: String): Int = when (ext) {
    "pdf" -> R.drawable.ic_pdf
    "ppt", "pptx" -> R.drawable.ic_ppt
    "xls", "xlsx" -> R.drawable.ic_xl
    "doc", "docx" -> R.drawable.ic_doc
    "txt" -> R.drawable.ic_text
    else -> R.drawable.ic_files_sample
}

private fun WhatsAppMediaLoadingState.allItems(): List<WhatsAppMediaEntity> = when (this) {
    is WhatsAppMediaLoadingState.Success -> received + sent
    is WhatsAppMediaLoadingState.Complete -> received + sent
    else -> emptyList()
}

private fun WhatsAppMediaLoadingState.isLoading(): Boolean =
    this is WhatsAppMediaLoadingState.Loading || this is WhatsAppMediaLoadingState.Idle

private fun List<WhatsAppMediaEntity>.totalBytes(): Long = sumOf { it.sizeInBytes }
