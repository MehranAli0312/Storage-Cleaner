package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CleanerProcessingScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    LaunchedEffect(Unit) {
        val deletedCount = viewModel.uiState.value.categories.sumOf { it.selectedIds.size }
        val freedBytes = viewModel.cleanSelected()
        delay(2500.milliseconds)
        navController.navigateToDeletionSuccess(
            deletedCount = deletedCount,
            freedBytes = freedBytes,
            callerRoute = NavRoute.JunkCleanerScreenRoute.route,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LottieView(animationRes = R.raw.cleaner_processing, modifier = Modifier.size(200.dp))
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = stringResource(R.string.processing),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
