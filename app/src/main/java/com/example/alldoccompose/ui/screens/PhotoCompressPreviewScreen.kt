package com.example.alldoccompose.ui.screens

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
import com.example.alldoccompose.ui.graph.navigateToMoreFeatureSuccess
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.PhotoCompressEvent
import com.example.alldoccompose.ui.vm.PhotoCompressResult
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.ui.vm.PhotoCompressWorkState
import com.example.alldoccompose.util.formatStorageSize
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
    val workState by vm.workState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val results = when (val state = workState) {
        is PhotoCompressWorkState.Success -> state.results
        is PhotoCompressWorkState.Saving -> state.results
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
    val savedBytes = (totalBytes - compressedBytes).coerceAtLeast(0L)
    val savedSizeLabel = savedBytes.formatStorageSize()
    val isCompressing = workState is PhotoCompressWorkState.Compressing
    val isSaving = workState is PhotoCompressWorkState.Saving
    var compareProgress by remember { mutableFloatStateOf(50f) }
    val previewHeight = (LocalConfiguration.current.screenHeightDp * 0.35f).dp

    LaunchedEffect(pagerState.currentPage, pageCount) {
        if (pageCount > 1) {
            thumbnailListState.animateScrollToItem(
                index = pagerState.currentPage.coerceIn(0, pageCount - 1),
            )
        }
    }

    LaunchedEffect(pagerState.currentPage, hasResults) {
        if (hasResults) compareProgress = 50f
    }

    LaunchedEffect(workState) {
        if (workState is PhotoCompressWorkState.Saved) {
            navController.navigateToMoreFeatureSuccess()
            vm.onSavedNavigated()
        }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                PhotoCompressEvent.SaveFailed -> {
                    context.showToast(context.getString(R.string.save_photos_failed))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_photo_compressor),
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

        Text(
            text = rememberHighlightedSummary(
                text = stringResource(
                    R.string.photo_compress_selected_summary,
                    selectedPhotos.size,
                    totalSizeLabel,
                ),
                highlights = listOf(
                    selectedPhotos.size.toString(),
                    totalSizeLabel,
                ),
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        if (hasResults) {
            Text(
                text = rememberHighlightedSummary(
                    text = stringResource(
                        R.string.photo_compress_result_summary,
                        compressedSizeLabel,
                        savedSizeLabel,
                    ),
                    highlights = listOf(compressedSizeLabel, savedSizeLabel),
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                textAlign = TextAlign.Center,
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
                                    result = results[page],
                                    progress = compareProgress,
                                    onProgressChange = { compareProgress = it },
                                )
                            } else {
                                OriginalPage(path = selectedPhotos[page].path)
                            }
                        }

                        if (isCompressing || isSaving) {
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
                        Slider(
                            value = compareProgress,
                            onValueChange = { compareProgress = it },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = AppMainColor,
                                activeTrackColor = AppMainColor,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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
                        Slider(
                            value = compressionLevel.toFloat(),
                            onValueChange = { vm.setCompressionLevel(it.toInt()) },
                            valueRange = 0f..100f,
                            enabled = !isCompressing,
                            colors = SliderDefaults.colors(
                                thumbColor = AppMainColor,
                                activeTrackColor = AppMainColor,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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

        if (hasResults) {
            AnimatedButton(
                cornerRadius = 12.dp,
                enabled = !isSaving,
                onClick = { vm.saveCompressed(context) },
            ) {
                Text(
                    text = stringResource(
                        if (isSaving) R.string.saving else R.string.save,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        } else {
            AnimatedButton(
                cornerRadius = 12.dp,
                enabled = selectedPhotos.isNotEmpty() && !isCompressing,
                onClick = { vm.compressSelected(context) },
            ) {
                Text(
                    text = stringResource(
                        R.string.compress_with_size,
                        selectedPhotos.size,
                        totalSizeLabel,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun OriginalPage(path: String) {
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
    result: PhotoCompressResult,
    progress: Float,
    onProgressChange: (Float) -> Unit,
) {
    val matchedBitmaps by rememberMatchedImageBitmaps(
        beforePath = result.original.path,
        afterPath = result.compressedPath,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center,
    ) {
        val bitmaps = matchedBitmaps
        if (bitmaps != null) {
            val before = bitmaps.first
            // Match container aspect to the bitmap so FillBounds won't stretch.
            val imageAspect = before.width.toFloat() / before.height.toFloat().coerceAtLeast(1f)
            val maxW = maxWidth
            val maxH = maxHeight
            val boxAspect = maxW / maxH.coerceAtLeast(1.dp)
            val (drawWidth, drawHeight) = if (imageAspect >= boxAspect) {
                maxW to (maxW / imageAspect)
            } else {
                (maxH * imageAspect) to maxH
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
        } else {
            CircularProgressIndicator(color = AppMainColor)
        }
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

/**
 * Decodes before/after into the same pixel size so BeforeAfterImage overlays align,
 * even when the compressed file was downsampled.
 */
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
    while (longest / sampleSize > maxSide) {
        sampleSize *= 2
    }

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
    val indices = List(pageCount) { it }
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = indices,
            key = { it },
        ) { index ->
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
private fun rememberHighlightedSummary(
    text: String,
    highlights: List<String>,
) = remember(text, highlights) {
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
