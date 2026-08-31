package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessRunningAppIconStack
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessRunningCurrentAppRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessRunningAppsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ProcessRunningAppsScreen(
    navController: NavHostController,
    vm: ProcessRunningAppsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var resumeGeneration by remember { mutableIntStateOf(0) }

    BackHandler { vm.onBackPressed() }

    LaunchedEffect(Unit) {
        if (ProcessManagerSession.selectedApps.isEmpty()) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.isAborted) {
        if (uiState.isAborted) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            navController.navigate(NavRoute.ProcessManagerSuccessScreenRoute.route) {
                popUpTo(NavRoute.ProcessRunningAppsScreenRoute.route) { inclusive = true }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && vm.shouldHandleResume()) {
                resumeGeneration++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // The stopped flag can lag the return from App Info by a frame or two, so re-check it.
    LaunchedEffect(resumeGeneration) {
        if (resumeGeneration == 0 || !vm.shouldHandleResume()) return@LaunchedEffect
        val packageName = vm.uiState.value.awaitingPackage ?: return@LaunchedEffect
        repeat(STOP_CHECK_ATTEMPTS) { attempt ->
            if (ProcessManagerAppActions.isForceStopped(context, packageName)) {
                vm.onSettingsResult(true)
                return@LaunchedEffect
            }
            if (attempt < STOP_CHECK_ATTEMPTS - 1) delay(150.milliseconds)
        }
        vm.onSettingsResult(false)
    }

    val currentPackage = uiState.currentApp?.packageName
    val processedCount = uiState.processedCount
    LaunchedEffect(currentPackage, uiState.isCompleted, uiState.isAborted) {
        if (currentPackage.isNullOrBlank() || uiState.isCompleted || uiState.isAborted) {
            return@LaunchedEffect
        }
        // Let the progress for the previous app land before the next App Info takes over.
        delay((if (processedCount == 0) 700 else 800).milliseconds)
        if (!isActive || vm.uiState.value.isAborted || vm.uiState.value.isCompleted) {
            return@LaunchedEffect
        }

        val stoppedBefore = ProcessManagerAppActions.isForceStopped(context, currentPackage)
        vm.onOpeningSettings(currentPackage, stoppedBefore)
        runCatching {
            ProcessManagerAppActions.openSettings(
                context = context,
                packageName = currentPackage,
                finishWhenLeft = true,
            )
        }.onFailure {
            vm.onSettingsResult(false)
        }
    }

    // Manual mode: as soon as the user taps Force stop, pull them back to this screen.
    val awaitingPackage = uiState.awaitingPackage
    LaunchedEffect(awaitingPackage) {
        val packageName = awaitingPackage ?: return@LaunchedEffect
        val stoppedBefore = ProcessManagerSession.wasStoppedBeforeOpen
        while (isActive && vm.uiState.value.awaitingPackage == packageName) {
            delay(400.milliseconds)
            val stoppedNow = ProcessManagerAppActions.isForceStopped(context, packageName)
            if (stoppedNow && !stoppedBefore) {
                ProcessManagerAppActions.bringAppToFront(context)
                break
            }
        }
    }

    val currentApp = uiState.currentApp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.running_apps),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 28.dp),
        )

        ProcessRunningAppIconStack(
            apps = uiState.remainingApps,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
        )

        if (currentApp != null) {
            ProcessRunningCurrentAppRow(
                app = currentApp,
                currentIndex = uiState.currentIndex,
                totalCount = uiState.totalCount,
                progress = uiState.progress,
                modifier = Modifier.padding(top = 28.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = stringResource(R.string.do_not_close_app),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        AppButton(
            text = stringResource(R.string.cancel),
            onClick = { vm.abort() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, bottom = 16.dp),
        )
    }
}

private const val STOP_CHECK_ATTEMPTS = 3
