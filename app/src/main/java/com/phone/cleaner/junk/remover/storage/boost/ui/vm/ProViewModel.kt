package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdfutility.billing.BillingManager
import com.pdfutility.billing.data.entities.product.PricingPhase
import com.pdfutility.billing.data.entities.product.ProductDetail
import com.pdfutility.billing.presentation.states.BillingState
import com.pdfutility.billing.presentation.states.PurchaseResult
import com.pdfutility.billing.presentation.states.QueryResponse
import com.pdfutility.billing.utilities.extensions.freeTrialPhase
import com.pdfutility.billing.utilities.extensions.freeTrialPrice
import com.pdfutility.billing.utilities.extensions.regularPrice
import com.phone.cleaner.junk.remover.storage.boost.ads.ProRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusRefresher
import com.phone.cleaner.junk.remover.storage.boost.data.local.ProPlanConfig
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlanType
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfigStore
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.PremiumCloseButtonPosition
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class ProUiState(
    val freeTrialEnabled: Boolean,
    val planType: ProPlanType,
    val defaultFreeTrialDays: Int,
    val openedAtMillis: Long,
    val isLoadingProducts: Boolean = true,
    val products: List<ProductDetail> = emptyList(),
    val isPurchasing: Boolean = false,
    val purchaseResult: PurchaseResult? = null,
    val isRestoring: Boolean = false,
    val restoreResult: ProRestoreResult? = null,
    val closeSecondsRemaining: Int = 0,
    val closePosition: PremiumCloseButtonPosition = PremiumCloseButtonPosition.Right,
) {
    val plan: ProPlan
        get() = when {
            freeTrialEnabled && freeTrialAvailable -> ProPlan.WEEKLY_TRIAL
            freeTrialEnabled -> ProPlan.WEEKLY
            else -> planType.plan
        }

    private val freeTrialPhase: PricingPhase?
        get() = productFor(ProPlan.WEEKLY_TRIAL)?.freeTrialPhase

    val freeTrialAvailable: Boolean
        get() = isLoadingProducts || freeTrialPhase != null

    val freeTrialDays: Int
        get() = freeTrialPhase?.freeTrialPeriod?.takeIf { it > 0 } ?: defaultFreeTrialDays

    val freeTrialEndMillis: Long
        get() = openedAtMillis + TimeUnit.DAYS.toMillis(freeTrialDays.toLong())

    val selectedProduct: ProductDetail?
        get() = productFor(plan)

    private fun productFor(plan: ProPlan): ProductDetail? =
        products.firstOrNull { product ->
            product.productId == plan.productId &&
                (plan.basePlanId == null || product.planId == plan.basePlanId) &&
                product.offerId == plan.offerId
        }

    val planPrice: String? get() = selectedProduct?.regularPrice
    val freeTrialPrice: String? get() = selectedProduct?.freeTrialPrice
    val isPlanUnavailable: Boolean get() = !isLoadingProducts && planPrice == null
    val canPurchase: Boolean get() = planPrice != null && !isPurchasing && !isRestoring
    val canRestore: Boolean get() = !isPurchasing && !isRestoring
    val canClose: Boolean get() = closeSecondsRemaining <= 0
}

class ProViewModel(
    private val proPlanConfig: ProPlanConfig,
    private val billingManager: BillingManager,
    private val remoteConfigStore: AdsRemoteConfigStore,
    private val proStatusRefresher: ProStatusRefresher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<ProUiState> = _uiState.asStateFlow()

    init {
        startCloseCountdown()
        observeBillingConnection()
        observePurchaseResults()
        billingManager.startConnection()
    }

    fun setFreeTrialEnabled(enabled: Boolean) {
        _uiState.update { it.copy(freeTrialEnabled = enabled) }
    }

    fun purchaseSelectedPlan(activity: Activity?) {
        val state = _uiState.value
        val product = state.selectedProduct ?: return
        if (!state.canPurchase) return
        val plan = state.plan
        _uiState.update { it.copy(isPurchasing = true) }
        billingManager.purchase(
            activity = activity,
            productId = plan.productId,
            planId = if (plan.isSubscription) plan.basePlanId ?: product.planId else null,
            offerId = plan.offerId,
        )
    }

    fun consumePurchaseResult() {
        _uiState.update { it.copy(purchaseResult = null) }
    }

    fun restorePurchases() {
        if (!_uiState.value.canRestore) return
        _uiState.update { it.copy(isRestoring = true) }
        viewModelScope.launch {
            val result = proStatusRefresher.refresh()
            _uiState.update { it.copy(isRestoring = false, restoreResult = result) }
        }
    }

    fun consumeRestoreResult() {
        _uiState.update { it.copy(restoreResult = null) }
    }

    private fun startCloseCountdown() {
        viewModelScope.launch {
            while (_uiState.value.closeSecondsRemaining > 0) {
                delay(CLOSE_COUNTDOWN_TICK_MILLIS)
                _uiState.update { it.copy(closeSecondsRemaining = it.closeSecondsRemaining - 1) }
            }
        }
    }

    private fun observeBillingConnection() {
        viewModelScope.launch {
            billingManager.connectionState.collect { state ->
                when (state) {
                    BillingState.CONNECTED -> loadProducts()
                    BillingState.CONNECT_FAILED,
                    BillingState.DISCONNECTED -> _uiState.update {
                        it.copy(isLoadingProducts = false, products = emptyList())
                    }

                    else -> Unit
                }
            }
        }
    }

    private fun observePurchaseResults() {
        viewModelScope.launch {
            billingManager.purchaseResults.collect { result ->
                _uiState.update { it.copy(isPurchasing = false, purchaseResult = result) }
            }
        }
    }

    private suspend fun loadProducts() {
        _uiState.update { it.copy(isLoadingProducts = true) }
        when (val response = billingManager.queryProducts()) {
            is QueryResponse.Loading -> Unit
            is QueryResponse.Success -> _uiState.update {
                it.copy(isLoadingProducts = false, products = response.data)
            }

            is QueryResponse.Error -> _uiState.update {
                it.copy(isLoadingProducts = false, products = emptyList())
            }
        }
    }

    private fun initialState() = ProUiState(
        freeTrialEnabled = true,
        planType = remoteConfigStore.current.premiumPlanType,
        defaultFreeTrialDays = proPlanConfig.freeTrialDays,
        openedAtMillis = System.currentTimeMillis(),
        closeSecondsRemaining = remoteConfigStore.current.premiumCloseDelay,
        closePosition = remoteConfigStore.current.premiumClosePosition,
    )

    private companion object {
        const val CLOSE_COUNTDOWN_TICK_MILLIS = 1_000L
    }
}
