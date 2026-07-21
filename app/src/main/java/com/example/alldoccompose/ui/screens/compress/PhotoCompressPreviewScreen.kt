package com.example.alldoccompose.ui.screens.compress

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToMoreFeatureSuccess
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.CompressedPhoto
import com.example.alldoccompose.util.states.PhotoCompressUiState
import com.example.common.showToast
import com.smarttoolfactory.beforeafter.BeforeAfterImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun PhotoCompressPreviewScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedPhotos by vm.selectedPhotos.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val results = when (val state = uiState) {
        is PhotoCompressUiState.Ready -> state.photos
        is PhotoCompressUiState.Saving -> state.photos
        else -> emptyList()
    }
    val hasResults = results.isNotEmpty()
    val pageCount = if (hasResults) results.size else selectedPhotos.size
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val thumbnailListState = rememberLazyListState()

    val totalBytes = selectedPhotos.sumOf { it.sizeInBytes }
    val totalSizeLabel = totalBytes.formatStorageSize()
    val compressedBytes = results.sumOf { it.compressedSizeBytes }
    val compressedSizeLabel = compressedBytes.formatStorageSize()
    val savedSizeLabel = (totalBytes - compressedBytes).coerceAtLeast(0L).formatStorageSize()
    val isBusy = uiState is PhotoCompressUiState.Compressing ||
            uiState is PhotoCompressUiState.Saving
    var compareProgress by remember { mutableFloatStateOf(50f) }
    val previewHeight = (LocalConfiguration.current.screenHeightDp * 0.35f).dp

    LaunchedEffect(pagerState.currentPage, pageCount) {
        if (pageCount > 1) {
            thumbnailListState.animateScrollToItem(
                pagerState.currentPage.coerceIn(0, pageCount - 1),
            )
        }
    }

    LaunchedEffect(pagerState.currentPage, hasResults) {
        if (hasResults) compareProgress = 50f
    }

    LaunchedEffect(uiState) {
        if (uiState is PhotoCompressUiState.Saved) {
            navController.navigateToMoreFeatureSuccess(NavRoute.PhotoCompressScreenRoute.route)
            vm.clearSelection()
        }
    }

    LaunchedEffect(Unit) {
        vm.errors.collect {
            context.showToast(context.getString(R.string.save_photos_failed))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.photo_compressor),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = { },
        )

        HighlightedSummary(
            text = stringResource(
                R.string.photo_compress_selected_summary,
                selectedPhotos.size,
                totalSizeLabel,
            ),
            highlights = listOf(selectedPhotos.size.toString(), totalSizeLabel),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        if (hasResults) {
            HighlightedSummary(
                text = stringResource(
                    R.string.photo_compress_result_summary,
                    compressedSizeLabel,
                    savedSizeLabel,
                ),
                highlights = listOf(compressedSizeLabel, savedSizeLabel),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 8.dp),
            )
        }

        when {
            selectedPhotos.isEmpty() -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(previewHeight)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds(),
                        ) { page ->
                            if (hasResults) {
                                CompressedPage(
                                    photo = results[page],
                                    progress = compareProgress,
                                    onProgressChange = { compareProgress = it },
                                )
                            } else {
                                PreviewImage(path = selectedPhotos[page].path)
                            }
                        }

                        if (isBusy) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = AppMainColor)
                            }
                        }
                    }

                    if (hasResults) {
                        Text(
                            text = stringResource(R.string.photo_compress_compare),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        )
                        CompareSlider(
                            value = compareProgress,
                            onValueChange = { compareProgress = it },
                        )
                    } else {
                        Text(
                            text = stringResource(
                                R.string.photo_compress_level,
                                compressionLevel,
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AppMainColor,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        )
                        Text(
                            text = stringResource(R.string.photo_compress_level_hint),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 2.dp),
                        )
                        CompareSlider(
                            value = compressionLevel.toFloat(),
                            onValueChange = { vm.setCompressionLevel(it.toInt()) },
                            enabled = !isBusy,
                        )
                    }

                    if (pageCount > 1) {
                        PagerDotIndicator(
                            pageCount = pageCount,
                            currentPage = pagerState.currentPage,
                            onPageClick = { index ->
                                scope.launch { pagerState.animateScrollToPage(index) }
                            },
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                        )
                        PreviewThumbnailStrip(
                            pageCount = pageCount,
                            currentPage = pagerState.currentPage,
                            listState = thumbnailListState,
                            thumbnailPath = { index ->
                                if (hasResults) results[index].compressedPath
                                else selectedPhotos[index].path
                            },
                            onPageClick = { index ->
                                scope.launch { pagerState.animateScrollToPage(index) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        )
                    }
                }
            }
        }

        val isSaving = uiState is PhotoCompressUiState.Saving
        AnimatedButton(
            cornerRadius = 12.dp,
            enabled = if (hasResults) !isSaving else selectedPhotos.isNotEmpty() && !isBusy,
            onClick = {
                if (hasResults) vm.saveCompressed(context)
                else vm.compressSelected(context)
            },
        ) {
            Text(
                text = when {
                    isSaving -> stringResource(R.string.saving)
                    hasResults -> stringResource(R.string.save)
                    else -> stringResource(
                        R.string.compress_with_size,
                        selectedPhotos.size,
                        totalSizeLabel,
                    )
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun CompareSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean = true,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = 0f..100f,
        enabled = enabled,
        colors = SliderDefaults.colors(
            thumbColor = AppMainColor,
            activeTrackColor = AppMainColor,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    )
}

@Composable
private fun PreviewImage(path: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(path))
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun CompressedPage(
    photo: CompressedPhoto,
    progress: Float,
    onProgressChange: (Float) -> Unit,
) {
    val matchedBitmaps by rememberMatchedImageBitmaps(
        beforePath = photo.original.path,
        afterPath = photo.compressedPath,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center,
    ) {
        val bitmaps = matchedBitmaps
        if (bitmaps == null) {
            CircularProgressIndicator(color = AppMainColor)
            return@BoxWithConstraints
        }

        val before = bitmaps.first
        val imageAspect = before.width.toFloat() / before.height.toFloat().coerceAtLeast(1f)
        val boxAspect = maxWidth / maxHeight.coerceAtLeast(1.dp)
        val (drawWidth, drawHeight) = if (imageAspect >= boxAspect) {
            maxWidth to (maxWidth / imageAspect)
        } else {
            (maxHeight * imageAspect) to maxHeight
        }

        BeforeAfterImage(
            modifier = Modifier
                .size(drawWidth, drawHeight)
                .clip(RoundedCornerShape(10.dp)),
            beforeImage = before,
            afterImage = bitmaps.second,
            enableProgressWithTouch = false,
            enableZoom = false,
            progress = progress,
            onProgressChange = onProgressChange,
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
private fun rememberMatchedImageBitmaps(
    beforePath: String,
    afterPath: String,
) = produceState<Pair<ImageBitmap, ImageBitmap>?>(
    initialValue = null,
    key1 = beforePath,
    key2 = afterPath,
) {
    value = withContext(Dispatchers.IO) {
        decodeMatchedBitmaps(beforePath, afterPath)
    }
}

/** Decode before/after at the same pixel size so overlays align. */
private fun decodeMatchedBitmaps(
    beforePath: String,
    afterPath: String,
    maxSide: Int = 1280,
): Pair<ImageBitmap, ImageBitmap>? {
    val before = decodeSampledBitmap(beforePath, maxSide) ?: return null
    val afterRaw = decodeSampledBitmap(afterPath, maxSide) ?: run {
        before.recycle()
        return null
    }
    val after = if (afterRaw.width == before.width && afterRaw.height == before.height) {
        afterRaw
    } else {
        Bitmap.createScaledBitmap(afterRaw, before.width, before.height, true).also { scaled ->
            if (scaled !== afterRaw) afterRaw.recycle()
        }
    }
    return before.asImageBitmap() to after.asImageBitmap()
}

private fun decodeSampledBitmap(path: String, maxSide: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    val longest = maxOf(bounds.outWidth, bounds.outHeight)
    while (longest / sampleSize > maxSide) sampleSize *= 2

    return BitmapFactory.decodeFile(
        path,
        BitmapFactory.Options().apply { inSampleSize = sampleSize },
    )
}

@Composable
private fun PreviewThumbnailStrip(
    pageCount: Int,
    currentPage: Int,
    listState: LazyListState,
    thumbnailPath: (Int) -> String,
    onPageClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = List(pageCount) { it }, key = { it }) { index ->
            val selected = index == currentPage
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(thumbnailPath(index)))
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) AppMainColor
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onPageClick(index) },
            )
        }
    }
}

@Composable
private fun HighlightedSummary(
    text: String,
    highlights: List<String>,
    modifier: Modifier = Modifier,
) {
    Text(
        text = remember(text, highlights) {
            buildAnnotatedString {
                append(text)
                var searchFrom = 0
                highlights.forEach { highlight ->
                    if (highlight.isEmpty()) return@forEach
                    val start = text.indexOf(highlight, searchFrom)
                    if (start >= 0) {
                        val end = start + highlight.length
                        addStyle(
                            style = SpanStyle(
                                color = AppMainColor,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            start = start,
                            end = end,
                        )
                        searchFrom = end
                    }
                }
            }
        },
        style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
        ),
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@Composable
private fun PagerDotIndicator(
    pageCount: Int,
    currentPage: Int,
    onPageClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .size(if (selected) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) AppMainColor
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    )
                    .clickable { onPageClick(index) },
            )
        }
    }
}
