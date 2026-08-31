package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessManagerViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Explains what the stop run is about to do, once. Proceed hands the whole selection over to the
 * accessibility service — which walks App Info for every app without coming back in between — and
 * steps out of the way: the list screen behind it waits for the run and opens the result.
 *
 * Users who tick "don't show this again" never reach this destination; the list screen starts the
 * run itself from then on.
 */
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = 16.dp)
                .size(24.dp)
                .bounceClick { navController.popBackStack() },
        )

        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.process_manager_feature),
                contentDescription = null,
                modifier = Modifier.size(140.dp),
            )

            Text(
                text = stringResource(R.string.automatic_mode),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 32.dp),
            )

            Text(
                text = stringResource(R.string.automatic_mode_message),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp),
            )

            Text(
                text = stringResource(R.string.automatic_mode_detail),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp, start = 8.dp, end = 8.dp),
            )

            ProcessManagerDontShowAgainRow(
                checked = dontShowAgain,
                onToggle = { dontShowAgain = !dontShowAgain },
                modifier = Modifier.padding(top = 28.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        AppButton(
            text = stringResource(R.string.proceed),
            onClick = {
                if (dontShowAgain) vm.setSkipStartIntro()
                ProcessManagerAppActions.startForceStopRun(context)
                // The run lives in Settings from here on; the list screen opens the result.
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 16.dp),
        )
    }
}

@Composable
private fun ProcessManagerDontShowAgainRow(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.bounceClick(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AppCheckbox(
            checked = checked,
            onCheckedChange = onToggle,
            enabled = false,
        )
        Text(
            text = stringResource(R.string.dont_show_this_again),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}
