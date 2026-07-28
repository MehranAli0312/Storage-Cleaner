package com.example.alldoccompose.ui.screens

import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.alldoccompose.ui.graph.NavRoute
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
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

    val totalDeviceBytes = remember {
        runCatching {
            StatFs(Environment.getExternalStorageDirectory().path).totalBytes
        }.getOrDefault(128L * 1024 * 1024 * 1024)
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
) {
    // Actual percent used for label — keep real precision
    val animatedPercent by animateFloatAsState(
        targetValue = waPercent,
        animationSpec = tween(durationMillis = 1200),
        label = "WaPercent",
    )

    // Visual arc always shows at least 2% so the ring is never empty when
    // there IS data, even if the true value rounds to 0%
    val hasData = waUsedBytes > 0L
    val visualPercent by animateFloatAsState(
        targetValue = if (hasData) waPercent.coerceAtLeast(2f) else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "WaPercentVisual",
    )

    // Label: show "< 1%" instead of "0%" for tiny but non-zero values
    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        waPercent < 1f -> stringResource(R.string.less_than_one_percent)
        else -> stringResource(R.string.percent_label, animatedPercent.toInt())
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.softAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp),
            ) {
                val trackColor = MaterialTheme.colorScheme.primaryContainer
                val progressColor = MaterialTheme.colorScheme.primary
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val sweepAngle = 270f * (visualPercent / 100f)
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (sweepAngle > 0f) {
                        drawArc(
                            color = progressColor,
                            startAngle = 135f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }
                Text(
                    text = percentLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = if (waPercent < 1f && hasData) 14.sp else 20.sp,
                    ),
                )
            }

            Spacer(Modifier.width(20.dp))

            Column {
                Text(
                    text = stringResource(R.string.wa_memory_used),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Text(
                    text = waUsedBytes.formatStorageSize(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.extendedColors.onSoftAccent,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.remaining_memory),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.of_storage,
                        totalDeviceBytes.formatStorageSize()
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.extendedColors.onSoftAccent,
                    ),
                )
            }
        }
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
                error = painterResource(R.drawable.ic_files),
            )
        }

        WhatsAppMediaType.VIDEO -> {
            Box(
                modifier = thumbSize.background(Color(0xFF1A1A2E), shape),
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
                modifier = thumbSize.background(AppTheme.extendedColors.softAccent, shape),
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
                modifier = thumbSize.background(AppTheme.extendedColors.softAccent, shape),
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
            .height(80.dp),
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
