package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessDontShowAgainRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessHandsOffTip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessStartHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessStartStepsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessManagerViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProcessManagerStartScreen(
    navController: NavHostController,
    vm: ProcessManagerViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val state by ProcessManagerSession.state.collectAsStateWithLifecycle()
    var dontShowAgain by remember { mutableStateOf(false) }

    LaunchedEffect(state.apps.isEmpty()) {
        if (state.apps.isEmpty()) navController.popBackStack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.process_manager),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.close),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProcessStartHero(apps = state.apps)
            SectionTitle(
                title = stringResource(R.string.compress_how_it_works),
                modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
            )
            ProcessStartStepsCard()
            ProcessHandsOffTip(modifier = Modifier.padding(top = 16.dp))
            ProcessDontShowAgainRow(
                checked = dontShowAgain,
                onToggle = { dontShowAgain = !dontShowAgain },
                modifier = Modifier.padding(top = 18.dp),
            )
        }

        AppButton(
            text = stringResource(R.string.proceed),
            iconRes = R.drawable.ic_battery_bolt_small,
            onClick = {
                if (navController.acceptNavigationClick()) {
                    if (dontShowAgain) vm.setSkipStartIntro()
                    ProcessManagerAppActions.startForceStopRun(context)
                    navController.popBackStack()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
        )
    }
}
