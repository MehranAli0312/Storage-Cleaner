package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkCleaningOrb
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkCleaningStepsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkHandsOffBanner
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkStepStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.cleaningPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.progress
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.statusOf
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

private const val FINISH_REVEAL_MS = 1100

@Composable
fun CleanerProcessingScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val plan = remember { viewModel.uiState.value.cleaningPlan() }
    var isFinished by remember { mutableStateOf(false) }
    val stage = uiState.cleaningStage
    val steps = plan.steps.map { it to plan.statusOf(it, stage, isFinished) }
    val isAutomating = steps.any { (step, status) -> step.isAutomated && status is JunkStepStatus.Running }
    val colors = AppTheme.extendedColors

    BackHandler {}

    LaunchedEffect(Unit) {
        val freedBytes = viewModel.cleanSelected()
        isFinished = true
        delay(FINISH_REVEAL_MS.milliseconds)
        navController.navigateToSuccess(
            deletedCount = plan.selectedCount,
            freedBytes = freedBytes,
            callerRoute = NavRoute.HomeScreenRoute.route,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.softAccent, MaterialTheme.colorScheme.background)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.junk_clean_caption).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        JunkCleaningOrb(
            progress = plan.progress(stage, isFinished),
            bytes = plan.selectedBytes,
            isFinished = isFinished,
        )
        AnimatedContent(
            targetState = isFinished,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "processingTitle",
        ) { finished ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(if (finished) R.string.junk_clean_done_title else R.string.junk_clean_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    ),
                )
                Text(
                    text = stringResource(if (finished) R.string.junk_clean_done_subtitle else R.string.junk_clean_subtitle),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
        if (steps.isNotEmpty()) {
            JunkCleaningStepsCard(steps = steps, modifier = Modifier.fillMaxWidth())
        }
        AnimatedVisibility(
            visible = isAutomating,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            JunkHandsOffBanner()
        }
    }
}
