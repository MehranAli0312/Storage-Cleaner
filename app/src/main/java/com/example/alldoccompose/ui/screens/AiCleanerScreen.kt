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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.models.LargeFileEntity
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.AiCleanerViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.LargeFilesLoadingState
import com.example.alldoccompose.util.states.MediaLoadingState
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun AiCleanerScreen(
    navController: NavHostController,
    vm: AiCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadImages(context)
        vm.loadVideos(context)
        vm.loadApks()
        vm.loadLargeFiles(context)
    }

    val imagesState by vm.imagesState.collectAsStateWithLifecycle()
    val videosState by vm.videosState.collectAsStateWithLifecycle()
    val apkFiles by vm.apkFiles.collectAsStateWithLifecycle()
    val apkLoading by vm.apkLoading.collectAsStateWithLifecycle()
    val largeFilesState by vm.largeFilesState.collectAsStateWithLifecycle()

    val imageItems = imagesState.mediaItems()
    val videoItems = videosState.mediaItems()
    val largeFileItems = largeFilesState.largeFileItems()

    val totalSizeBytes = imageItems.sumOf { it.sizeInBytes } +
            videoItems.sumOf { it.sizeInBytes } +
            apkFiles.sumOf { it.sizeKb.toLong() * 1024L } +
            largeFileItems.sumOf { it.sizeInBytes }

    val totalDeviceBytes = remember {
        runCatching {
            StatFs(Environment.getExternalStorageDirectory().path).totalBytes
        }.getOrDefault(128L * 1024 * 1024 * 1024)
    }

    val usedPercent = if (totalDeviceBytes > 0) {
        ((totalSizeBytes.toFloat() / totalDeviceBytes.toFloat()) * 100f).coerceIn(0f, 100f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.ai_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = {},
        )

        Column(modifier = Modifier.weight(1f)) {
            AiStorageIndicatorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                usedPercent = usedPercent,
                usedBytes = totalSizeBytes,
                totalDeviceBytes = totalDeviceBytes,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            ) {
                item {
                    AiMediaSection(
                        title = stringResource(R.string.images),
                        count = imageItems.size,
                        totalBytes = imageItems.sumOf { it.sizeInBytes },
                        isLoading = imagesState.isLoading(),
                        onSeeAll = {
                            navController.navigate(
                                NavRoute.AiMediaSeeAllScreenRoute.createRoute("IMAGE")
                            )
                        },
                    ) {
                        AiImageThumbnailRow(items = imageItems)
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.video),
                        count = videoItems.size,
                        totalBytes = videoItems.sumOf { it.sizeInBytes },
                        isLoading = videosState.isLoading(),
                        onSeeAll = {
                            navController.navigate(
                                NavRoute.AiMediaSeeAllScreenRoute.createRoute("VIDEO")
                            )
                        },
                    ) {
                        AiVideoThumbnailRow(items = videoItems) { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.apk_files),
                        count = apkFiles.size,
                        totalBytes = apkFiles.sumOf { it.sizeKb.toLong() * 1024L },
                        isLoading = apkLoading,
                        onSeeAll = {
                            navController.navigate(NavRoute.AiApkSeeAllScreenRoute.route)
                        },
                    ) {
                        AiApkThumbnailRow(items = apkFiles)
                    }
                }
                item { AiSectionDivider() }
                item {
                    AiMediaSection(
                        title = stringResource(R.string.large_files),
                        count = largeFileItems.size,
                        totalBytes = largeFileItems.sumOf { it.sizeInBytes },
                        isLoading = largeFilesState.isLoading(),
                        onSeeAll = {
                            navController.navigate(NavRoute.AiLargeFilesSeeAllScreenRoute.route)
                        },
                    ) {
                        AiLargeFileThumbnailRow(items = largeFileItems) { path ->
                            navController.navigate(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                        }
                    }
                }
            }
        }
    }
}

// â”€â”€ Storage indicator card â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun AiStorageIndicatorCard(
    modifier: Modifier = Modifier,
    usedPercent: Float,
    usedBytes: Long,
    totalDeviceBytes: Long,
) {
    val animatedPercent by animateFloatAsState(
        targetValue = usedPercent,
        animationSpec = tween(durationMillis = 1200),
        label = "AiPercent",
    )
    val hasData = usedBytes > 0L
    val visualPercent by animateFloatAsState(
        targetValue = if (hasData) usedPercent.coerceAtLeast(2f) else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "AiPercentVisual",
    )
    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        usedPercent < 1f -> stringResource(R.string.less_than_one_percent)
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
                        fontSize = if (usedPercent < 1f && hasData) 14.sp else 20.sp,
                    ),
                )
            }

            Spacer(Modifier.width(20.dp))

            Column {
                Text(
                    text = stringResource(R.string.memory_used),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Text(
                    text = usedBytes.formatStorageSize(),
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

// â”€â”€ Generic section header + shimmer wrapper â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun AiMediaSection(
    title: String,
    count: Int,
    totalBytes: Long,
    isLoading: Boolean,
    onSeeAll: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLoading) title else "$title ($count)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = if (isLoading) stringResource(R.string.scanning)
                    else stringResource(R.string.size_label, totalBytes.formatStorageSize()),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    ),
                )
            }
            if (!isLoading && count > 0) {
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
            isLoading -> AiShimmerThumbnailRow()
            count == 0 -> AiEmptyHint(title)
            else -> content()
        }
    }
}

// â”€â”€ Thumbnail rows â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun AiImageThumbnailRow(items: List<MediaFile>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTheme.extendedColors.mediaPlaceholder, RoundedCornerShape(10.dp)),
                error = painterResource(R.drawable.ic_files),
            )
        }
    }
}

@Composable
private fun AiVideoThumbnailRow(
    items: List<MediaFile>,
    onPlay: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1A2E), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(file.path))
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier.bounceClick { onPlay(file.path) }
                )
            }
        }
    }
}

@Composable
private fun AiApkThumbnailRow(items: List<AppInfo>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { apk ->

            val imageBitmap = remember(apk.icon) {
                apk.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTheme.extendedColors.softAccent, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = apk.appName,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_apk_cache),
                        contentDescription = apk.appName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AiLargeFileThumbnailRow(
    items: List<LargeFileEntity>,
    onPlay: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            AiLargeFileThumbnail(file = file, onPlay = onPlay)
        }
    }
}

@Composable
private fun AiLargeFileThumbnail(
    file: LargeFileEntity,
    onPlay: (String) -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val modifier = Modifier
        .size(80.dp)
        .clip(shape)

    when {
        file.mimeType?.startsWith("image/") == true -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = modifier.background(AppTheme.extendedColors.mediaPlaceholder, shape),
                error = painterResource(R.drawable.ic_files),
            )
        }

        file.mimeType?.startsWith("video/") == true -> {
            Box(
                modifier = modifier.background(Color(0xFF1A1A2E), shape),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(file.path))
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier.bounceClick { onPlay(file.path) }
                )
            }
        }

        else -> {
            Box(
                modifier = modifier.background(AppTheme.extendedColors.softAccent, shape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(largeFileIconRes(file.extension, file.mimeType)),
                    contentDescription = file.name
                )
            }
        }
    }
}

// â”€â”€ Shimmer + empty helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun AiShimmerThumbnailRow() {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.shimmer(shimmer),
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
private fun AiEmptyHint(type: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_media_found, type),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}

@Composable
private fun AiSectionDivider() {
    Spacer(Modifier.height(4.dp))
}

// â”€â”€ State helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

private fun MediaLoadingState.mediaItems(): List<MediaFile> = when (this) {
    is MediaLoadingState.Success -> mediaFiles
    is MediaLoadingState.Complete -> mediaFiles
    else -> emptyList()
}

private fun MediaLoadingState.isLoading(): Boolean =
    this is MediaLoadingState.Loading || this is MediaLoadingState.Idle

private fun LargeFilesLoadingState.largeFileItems(): List<LargeFileEntity> = when (this) {
    is LargeFilesLoadingState.Success -> files
    is LargeFilesLoadingState.Complete -> files
    else -> emptyList()
}

private fun LargeFilesLoadingState.isLoading(): Boolean =
    this is LargeFilesLoadingState.Loading || this is LargeFilesLoadingState.Idle

// â”€â”€ Icon helper â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

internal fun largeFileIconRes(extension: String, mimeType: String?): Int = when {
    extension == "pdf" -> R.drawable.ic_pdf
    extension in listOf("doc", "docx") -> R.drawable.ic_doc
    extension in listOf("xls", "xlsx") -> R.drawable.ic_xl
    extension in listOf("ppt", "pptx") -> R.drawable.ic_ppt
    extension == "txt" -> R.drawable.ic_text
    extension in listOf("zip", "rar", "7z", "gz", "tar", "bz2") -> R.drawable.ic_text
    extension == "apk" -> R.drawable.ic_apk_cache
    extension in listOf(
        "mp3",
        "m4a",
        "aac",
        "wav",
        "ogg",
        "flac",
        "opus",
        "wma"
    ) -> R.drawable.audio_place

    mimeType?.startsWith("audio/") == true -> R.drawable.audio_place
    else -> R.drawable.ic_text
}

