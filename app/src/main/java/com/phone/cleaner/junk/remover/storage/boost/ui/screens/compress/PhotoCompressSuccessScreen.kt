package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.common.showToast
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSuccessContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.activeCompressedPhoto
import java.io.File

@Composable
fun PhotoCompressSuccessScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
    val compressedPhoto = uiState.activeCompressedPhoto()
    val isSaving = uiState is PhotoCompressUiState.Saving

    val previewPath = compressedPhoto?.compressedPath

    fun navigateToCompressDashboard() {
        navController.navigate(NavRoute.CompressDashboardScreenRoute.route) {
            popUpTo(NavRoute.CompressDashboardScreenRoute.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(uiState) {
        when (uiState) {
            is PhotoCompressUiState.Saved -> {
                navigateToCompressDashboard()
                vm.clearCompressSelection()
            }

            else -> Unit
        }
    }

    BackHandler(enabled = !isSaving) {
        navigateToCompressDashboard()
        vm.clearCompressSelection()
    }

    LaunchedEffect(compressedPhoto, uiState) {
        if (
            compressedPhoto == null &&
            uiState !is PhotoCompressUiState.Saving &&
            uiState !is PhotoCompressUiState.Saved &&
            uiState !is PhotoCompressUiState.Idle
        ) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(Unit) {
        vm.errors.collect {
            context.showToast(context.getString(R.string.save_photos_failed))
        }
    }

    if (compressedPhoto == null && !isSaving) {
        return
    }

    CompressSuccessContent(
        originalBytes = compressedPhoto?.original?.sizeInBytes ?: 0L,
        compressedBytes = compressedPhoto?.compressedSizeBytes ?: 0L,
        isSaving = isSaving,
        deleteOriginalLabel = stringResource(R.string.delete_original_photo),
        thumbnail = {
            if (previewPath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(previewPath))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
        onKeepBoth = { vm.saveCompressed(context, deleteOriginal = false) },
        onDeleteOriginal = { vm.saveCompressed(context, deleteOriginal = true) },
        onClose = {
            if (navController.acceptNavigationClick()) {
                navigateToCompressDashboard()
                vm.clearCompressSelection()
            }
        },
    )
}
