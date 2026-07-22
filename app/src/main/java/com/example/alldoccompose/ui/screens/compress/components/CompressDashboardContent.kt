package com.example.alldoccompose.ui.screens.compress.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.screens.compress.CompressDashboardKind
import com.example.alldoccompose.ui.screens.compress.ContentModel
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.ui.vm.VideoCompressViewModel
import com.example.alldoccompose.util.estimatedAfterCompression
import com.example.alldoccompose.util.estimatedCompressionSavings
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.mediaItems
import com.example.alldoccompose.util.totalSizeInBytes
import java.io.File

@Composable
fun CompressDashboardContent(
    contentModel: ContentModel,
    photoVm: PhotoCompressViewModel? = null,
    videoVm: VideoCompressViewModel? = null,
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current

    when (contentModel.kind) {
        CompressDashboardKind.Photos -> {
            val vm = photoVm ?: return
            LaunchedEffect(vm) {
                vm.loadImages(context)
            }
            val state by vm.imagesState.collectAsStateWithLifecycle()
            CompressDashboardContentBody(
                contentModel = contentModel,
                items = state.mediaItems(),
                onClick = onClick,
            )
        }

        CompressDashboardKind.Videos -> {
            val vm = videoVm ?: return
            LaunchedEffect(vm) {
                vm.loadVideos(context)
            }
            val state by vm.videosState.collectAsStateWithLifecycle()
            CompressDashboardContentBody(
                contentModel = contentModel,
                items = state.mediaItems(),
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun CompressDashboardContentBody(
    contentModel: ContentModel,
    items: List<MediaFile>,
    onClick: () -> Unit,
) {
    val totalBytes = items.totalSizeInBytes()
    val originalLabel = totalBytes.formatStorageSize()
    val afterLabel = totalBytes.estimatedAfterCompression().formatStorageSize()
    val savingsLabel = totalBytes.estimatedCompressionSavings().formatStorageSize()
    val previewPath = items.firstOrNull()?.path

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
    ) {
        Text(
            modifier = Modifier.padding(vertical = 16.dp),
            text = contentModel.title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Start,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp),
                ) {
                    CompressDashboardPreviewImage(path = previewPath)

                    Box(
                        modifier = Modifier
                            .padding(5.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .align(Alignment.TopStart)
                            .background(Color.Red.copy(alpha = 0.5f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.before),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                            ),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp),
                    ) {
                        Text(
                            text = originalLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.9f,
                                ),
                            ),
                        )
                        Text(
                            text = stringResource(R.string.original),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.9f,
                                ),
                            ),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp),
                ) {
                    CompressDashboardPreviewImage(path = previewPath)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                    )

                    Box(
                        modifier = Modifier
                            .padding(5.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .align(Alignment.TopStart)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.after),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                            ),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp),
                    ) {
                        Text(
                            text = afterLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.pixel_perfect),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                            ),
                        )
                    }
                }
            }
        }

        AnimatedButton(
            cornerRadius = 12.dp,
            horizontal = 0.dp,
            vertical = 10.dp,
            onClick = onClick,
        ) {
            Text(
                text = stringResource(R.string.compress_save, savingsLabel),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun CompressDashboardPreviewImage(path: String?) {
    if (path != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(path))
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    } else {
        Image(
            painter = painterResource(R.drawable.test),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
