package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleaningStage
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CleanerProcessingScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stage = uiState.cleaningStage

    LaunchedEffect(Unit) {
        val deletedCount = viewModel.uiState.value.categories.sumOf { it.selectedIds.size }
        val freedBytes = viewModel.cleanSelected()
        delay(2500.milliseconds)
        navController.navigateToSuccess(
            deletedCount = deletedCount,
            freedBytes = freedBytes,
            callerRoute = NavRoute.JunkCleanerScreenRoute.route,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LottieView(animationRes = R.raw.cleaner_processing, modifier = Modifier.size(200.dp))
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = cleaningStageText(stage),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        if (stage is JunkCleaningStage.ClearingAppCache || stage is JunkCleaningStage.ClearingBrowserData) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.automation_keep_hands_off),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun cleaningStageText(stage: JunkCleaningStage?): String = when (stage) {
    null -> stringResource(R.string.processing)
    JunkCleaningStage.DeletingFiles -> stringResource(R.string.cleaning_junk_files)
    is JunkCleaningStage.ClearingAppCache ->
        stringResource(R.string.cleaning_app_cache_progress, stage.current, stage.total)
    is JunkCleaningStage.ClearingBrowserData ->
        stringResource(R.string.cleaning_browser_data_progress, stage.current, stage.total)
}
