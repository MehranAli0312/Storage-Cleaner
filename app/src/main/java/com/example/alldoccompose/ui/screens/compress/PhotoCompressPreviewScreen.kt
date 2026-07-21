package com.example.alldoccompose.ui.screens.compress

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.alldoccompose.ui.common.CustomCompressionSlider
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToMoreFeatureSuccess
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.PhotoCompressUiState
import com.example.common.showToast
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

    val totalBytes = selectedPhotos.sumOf { it.sizeInBytes }
    val totalSizeLabel = totalBytes.formatStorageSize()
    val isBusy = uiState is PhotoCompressUiState.Compressing ||
            uiState is PhotoCompressUiState.Saving
    val previewHeight = (LocalConfiguration.current.screenHeightDp * 0.35f).dp

    LaunchedEffect(uiState) {
        if (uiState is PhotoCompressUiState.Ready) {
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
                        PreviewImage(path = selectedPhotos.first().path)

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
                    CustomCompressionSlider(
                        value = compressionLevel,
                        onValueChange = { vm.setCompressionLevel(it) },
                        enabled = !isBusy,
                    )
                }
            }
        }

        AnimatedButton(
            cornerRadius = 12.dp,
            enabled = selectedPhotos.isNotEmpty() && !isBusy,
            onClick = {
                vm.compressSelected(context)
            },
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
