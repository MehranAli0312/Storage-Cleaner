package com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestPhase
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.NoInternetBottomSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.components.SpeedGauge
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.components.SpeedMetricCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.components.TryAgainButton
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.InternetSpeedUiEvent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.InternetSpeedTestViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.speedMetricDisplay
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
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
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

            BoxCard(
                showProg = false,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .clip(commonShape())
            ) {
                SpeedGauge(
                    speedMbps = state.gaugeSpeedMbps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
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
