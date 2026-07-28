package com.example.alldoccompose.ui.screens.compress

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppSecondaryColor
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.PhotoCompressUiState
import com.example.alldoccompose.util.states.activeCompressedPhoto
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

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
                    .height(320.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.extendedColors.mediaPlaceholder, RoundedCornerShape(12.dp))
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.compression_complete),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            contentAlignment = Alignment.Center,
        ) {
            LottieView(
                animationRes = R.raw.cleaner_success,
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.Center),
            )
            Text(
                text = stringResource(R.string.save_now, savedLabel),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            AppMainColor,
                            AppSecondaryColor,
                        ),
                    ),
                ),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.compress_success_hint),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        if (isSaving) {
            CircularProgressIndicator(
                color = AppMainColor,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 10.dp)
                    .bounceClick { vm.saveCompressed(context, deleteOriginal = false) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.5.dp, AppMainColor),
                elevation = CardDefaults.cardElevation(0.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.keep_both),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = AppMainColor,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 10.dp)
                    .bounceClick { vm.saveCompressed(context, deleteOriginal = true) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(0.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(AppMainColor, AppSecondaryColor),
                            ),
                            shape = RoundedCornerShape(14.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.delete_original_photo),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
