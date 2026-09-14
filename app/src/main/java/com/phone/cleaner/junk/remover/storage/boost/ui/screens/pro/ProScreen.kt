package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProBottomCta
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProIncludedFeatures
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProPlanCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProTopBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.proPurchaseMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProViewModel
import com.example.common.showToast
import com.pdfutility.billing.presentation.states.PurchaseResult
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProScreen(
    navController: NavHostController,
    viewModel: ProViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = getActivity()
    val purchaseMessage = state.purchaseResult?.let { proPurchaseMessage(it) }

    LaunchedEffect(state.purchaseResult) {
        val result = state.purchaseResult ?: return@LaunchedEffect
        purchaseMessage?.let(context::showToast)
        viewModel.consumePurchaseResult()
        if (result is PurchaseResult.Success) {
            navController.popBackStack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ProTopBar(
            onRestore = {
                viewModel.restorePurchase { restored ->
                    context.showToast(
                        context.getString(
                            if (restored) R.string.upgrade_restore_success
                            else R.string.upgrade_restore_empty
                        )
                    )
                }
            },
            onClose = { navController.popBackStackOnClick() },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(6.dp))

            ProHeader(state = state)

            Spacer(Modifier.height(16.dp))

            ProIncludedFeatures()

            Spacer(Modifier.height(24.dp))

            ProPlanCard(
                state = state,
                onFreeTrialEnabledChange = viewModel::setFreeTrialEnabled,
            )

            Spacer(Modifier.height(16.dp))
        }

        ProBottomCta(
            state = state,
            onContinue = { viewModel.purchaseSelectedPlan(activity) },
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
    }
}
