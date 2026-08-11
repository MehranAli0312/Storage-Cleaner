package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.SpeedTestPhase
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.bottomSheet.NoInternetBottomSheet
import com.example.alldoccompose.ui.screens.components.SpeedDisplayText
import com.example.alldoccompose.ui.screens.components.SpeedGauge
import com.example.alldoccompose.ui.screens.states.InternetSpeedUiEvent
import com.example.alldoccompose.ui.theme.brandGradientBackground
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.InternetSpeedTestViewModel
import com.example.alldoccompose.util.SpeedDisplay
import com.example.alldoccompose.util.speedMetricDisplay
import com.example.common.showToast
import org.koin.compose.viewmodel.koinViewModel

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun InternetSpeedTestScreen(
    navController: NavHostController,
    viewModel: InternetSpeedTestViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingNavigateBack by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is InternetSpeedUiEvent.ShowToast -> {
                    context.showToast(context.getString(event.messageRes))
                }
            }
        }
    }

    // Pop only after ModalBottomSheet is removed from composition.
    // Popping while the sheet Dialog is tearing down leaves ToolsScreen blank.
    LaunchedEffect(state.showNoInternetSheet, pendingNavigateBack) {
        if (!state.showNoInternetSheet && pendingNavigateBack) {
            pendingNavigateBack = false
            navController.popBackStack()
        }
    }

    if (state.showNoInternetSheet) {
        NoInternetBottomSheet(
            onDismissRequest = viewModel::dismissNoInternetSheet,
            onLaterClick = {
                pendingNavigateBack = true
                viewModel.dismissNoInternetSheet()
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.tool_internet_speed),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SpeedGauge(
                speedMbps = state.gaugeSpeedMbps,
                modifier = Modifier.fillMaxWidth(),
            )

            state.statusMessageRes?.let { messageRes ->
                Text(
                    text = stringResource(messageRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp, bottom = 20.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SpeedMetricCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.speed_test_download),
                    display = speedMetricDisplay(
                        speedMbps = state.downloadMbps,
                        liveSpeedMbps = if (state.phase == SpeedTestPhase.TESTING_DOWNLOAD) {
                            state.gaugeSpeedMbps
                        } else {
                            null
                        },
                        isWaitingForPhase = false,
                    ),
                    iconRes = R.drawable.ic_speed_download,
                )
                SpeedMetricCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.speed_test_upload),
                    display = speedMetricDisplay(
                        speedMbps = state.uploadMbps,
                        liveSpeedMbps = if (state.phase == SpeedTestPhase.TESTING_UPLOAD) {
                            state.gaugeSpeedMbps
                        } else {
                            null
                        },
                        isWaitingForPhase = state.phase == SpeedTestPhase.TESTING_DOWNLOAD ||
                                state.phase == SpeedTestPhase.CONNECTING,
                    ),
                    iconRes = R.drawable.ic_speed_upload,
                )
            }
        }

        AnimatedVisibility(
            visible = state.showTryAgain,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            TryAgainButton(onClick = viewModel::onTryAgainClicked)
        }
    }
}

@Composable
private fun SpeedMetricCard(
    label: String,
    display: SpeedDisplay,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.softAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                SpeedDisplayText(
                    display = display,
                    valueStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.extendedColors.onSoftAccent,
                    ),
                    unitStyle = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
            }
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun TryAgainButton(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .brandGradientBackground(RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
            Icon(
                painter = painterResource(R.drawable.ic_try_again),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.speed_test_try_again),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            }
        }
    }
}

