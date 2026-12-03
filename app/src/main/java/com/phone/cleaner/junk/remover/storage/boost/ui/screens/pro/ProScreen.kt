package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.common.showToast
import com.pdfutility.billing.presentation.states.PurchaseResult
import com.phone.cleaner.junk.remover.storage.boost.premium.ProRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProBottomCta
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProPlanSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProStorageShowcase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.ProTopBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.proAmbientGlow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.proPurchaseMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components.proRestoreMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.PRIVACY_POLICY
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private const val GOOGLE_PLAY_TERMS_URL = "https://play.google.com/about/play-terms/"

@Composable
fun ProScreen(
    navController: NavHostController,
    viewModel: ProViewModel = koinViewModel(),
    onClose: () -> Unit = { navController.popBackStackOnClick() },
    onPurchased: () -> Unit = onClose,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val activity = getActivity()
    val purchaseMessage = state.purchaseResult?.let { proPurchaseMessage(it) }
    val restoreMessage = state.restoreResult?.let { proRestoreMessage(it) }
    val getDeviceInfo: GetDeviceInfoUseCase = koinInject()
    val storageScope = rememberCoroutineScope()
    var storageSpecs by remember { mutableStateOf<StorageSpecs?>(null) }

    OnResumeEffect {
        storageScope.launch { storageSpecs = getDeviceInfo.storageSpecs() }
    }

    LaunchedEffect(state.purchaseResult) {
        val result = state.purchaseResult ?: return@LaunchedEffect
        purchaseMessage?.let(context::showToast)
        viewModel.consumePurchaseResult()
        if (result is PurchaseResult.Success || result is PurchaseResult.Pending) {
            onPurchased()
        }
    }

    LaunchedEffect(state.restoreResult) {
        val result = state.restoreResult ?: return@LaunchedEffect
        restoreMessage?.let(context::showToast)
        viewModel.consumeRestoreResult()
        if (result == ProRestoreResult.Restored) {
            onPurchased()
        }
    }

    BackHandler {
        if (state.canClose) onClose()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .proAmbientGlow()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ProTopBar(
            closeSecondsRemaining = state.closeSecondsRemaining,
            closePosition = state.closePosition,
            onClose = onClose,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProStorageShowcase(storageSpecs = storageSpecs)

            Spacer(Modifier.height(16.dp))

            ProPlanSelector(
                state = state,
                onSelectPlan = viewModel::selectPlan,
            )

            Spacer(Modifier.height(16.dp))
        }

        ProBottomCta(
            state = state,
            onContinue = { viewModel.purchaseSelectedPlan(activity) },
            onRetry = viewModel::retryLoadProducts,
            onPrivacyPolicy = { uriHandler.openUri(PRIVACY_POLICY) },
            onTermsAndConditions = { uriHandler.openUri(GOOGLE_PLAY_TERMS_URL) },
            onRestore = viewModel::restorePurchases,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        )
    }
}
