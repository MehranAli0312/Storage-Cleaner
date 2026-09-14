package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSuccessContent
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.activeCompressedPhoto
import com.example.common.showToast
import java.io.File

@Composable
fun PhotoCompressSuccessScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val compressedPhoto = uiState.activeCompressedPhoto()
    val isSaving = uiState is PhotoCompressUiState.Saving

    val savedLabel = compressedPhoto
        ?.let { vm.savedBytes(it).formatStorageSize() }
        .orEmpty()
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
                vm.clearSelection()
            }

            else -> Unit
        }
    }

    BackHandler(enabled = !isSaving) {
        navigateToCompressDashboard()
        vm.clearSelection()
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
        savedLabel = savedLabel,
        isSaving = isSaving,
        deleteOriginalLabel = stringResource(R.string.delete_original_photo),
        preview = {
            if (previewPath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(previewPath))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(302.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer,
                            RoundedCornerShape(12.dp),
                        ),
                )
            }
        },
        onKeepBoth = { vm.saveCompressed(context, deleteOriginal = false) },
        onDeleteOriginal = { vm.saveCompressed(context, deleteOriginal = true) },
        back = {
            if (navController.acceptNavigationClick()) {
                navigateToCompressDashboard()
                vm.clearSelection()
            }
        }
    )
}
