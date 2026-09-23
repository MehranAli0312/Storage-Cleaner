package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneProblemPicker
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneResultContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components.FixMyPhoneScanContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.runFixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.FixMyPhoneViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun FixMyPhoneScreen(
    navController: NavHostController,
    viewModel: FixMyPhoneViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnResumeEffect { viewModel.verifyAfterReturn() }

    val hasDiagnosis = uiState !is FixMyPhoneUiState.SelectingProblem

    BackHandler(enabled = hasDiagnosis) { viewModel.backToProblems() }

    val onAction: (FixMyPhoneAction) -> Unit = { action ->
        if (navController.acceptNavigationClick()) {
            runFixMyPhoneAction(
                action = action,
                context = context,
                navController = navController,
                permissionManager = permissionManager,
                onOpened = viewModel::onActionOpened,
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.fix_my_phone),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (navController.acceptNavigationClick()) {
                            if (hasDiagnosis) {
                                viewModel.backToProblems()
                            } else {
                                navController.popBackStack()
                            }
                        }
                    },
                )
            },
            menuItems = {},
        )

        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "fixMyPhoneStep",
        ) { state ->
            when (state) {
                is FixMyPhoneUiState.SelectingProblem -> FixMyPhoneProblemPicker(
                    onSelect = viewModel::selectProblem,
                    modifier = Modifier.fillMaxSize(),
                )

                is FixMyPhoneUiState.Diagnosing -> FixMyPhoneScanContent(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                )

                is FixMyPhoneUiState.Ready -> FixMyPhoneResultContent(
                    state = state,
                    onAction = onAction,
                    onChangeProblem = viewModel::backToProblems,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
