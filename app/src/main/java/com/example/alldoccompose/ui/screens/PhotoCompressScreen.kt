package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.MediaGrid
import com.example.alldoccompose.ui.common.MediaGridShimmer
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.util.states.MediaLoadingState
import com.example.common.showToast

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun PhotoCompressScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadImages(context)
    }

    val state by vm.imagesState.collectAsStateWithLifecycle()
    val selectedPaths by vm.selectedPaths.collectAsStateWithLifecycle()
    val allItems = state.mediaItems()
    val isLoading = state is MediaLoadingState.Loading || state is MediaLoadingState.Idle
    val selectedCount = selectedPaths.size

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

        when {
            isLoading -> MediaGridShimmer(modifier = Modifier.weight(1f))
            allItems.isEmpty() -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> MediaGrid(
                modifier = Modifier.weight(1f),
                items = allItems,
                isVideo = false,
                selectedPaths = selectedPaths,
                onToggle = { path ->
                    val photo = allItems.firstOrNull { it.path == path }
                    if (photo != null && !vm.toggleSelection(photo)) {
                        context.showToast(context.getString(R.string.max_photos_selected))
                    }
                },
                onPlay = { }
            )
        }

        AnimatedVisibility(
            visible = selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                cornerRadius = 12.dp,
                onClick = {
                    vm.resetCompressState()
                    navController.navigate(NavRoute.PhotoCompressPreviewScreenRoute.route)
                },
            ) {
                Text(
                    text = stringResource(R.string.compress),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

private fun MediaLoadingState.mediaItems(): List<MediaFile> = when (this) {
    is MediaLoadingState.Success -> mediaFiles
    is MediaLoadingState.Complete -> mediaFiles
    else -> emptyList()
}
