package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.ProPlanConfig
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.topLevel.MyApp
import com.pdfutility.billing.BillingManager
import com.pdfutility.billing.data.entities.product.ProductDetail
import com.pdfutility.billing.presentation.states.BillingState
import com.pdfutility.billing.presentation.states.PurchaseResult
import com.pdfutility.billing.presentation.states.QueryResponse
import com.pdfutility.billing.utilities.extensions.freeTrialPhase
import com.pdfutility.billing.utilities.extensions.freeTrialPrice
import com.pdfutility.billing.utilities.extensions.regularPrice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class ProUiState(
    val freeTrialAvailable: Boolean,
    val freeTrialEnabled: Boolean,
    val planType: ProPlan,
    val freeTrialDays: Int,
    val freeTrialEndMillis: Long,
    val isLoadingProducts: Boolean = true,
    val products: List<ProductDetail> = emptyList(),
    val isPurchasing: Boolean = false,
    val purchaseResult: PurchaseResult? = null,
) {
    val plan: ProPlan
        get() = when {
            freeTrialEnabled && freeTrialAvailable -> ProPlan.WEEKLY_TRIAL
            freeTrialEnabled -> ProPlan.WEEKLY
            else -> planType
        }

    val selectedProduct: ProductDetail?
        get() {
            val candidates = products.filter { it.productId == plan.productId }
            val wantsTrial = plan == ProPlan.WEEKLY_TRIAL
            return candidates.firstOrNull { (it.freeTrialPhase != null) == wantsTrial }
                ?: candidates.firstOrNull()
        }

    val planPrice: String? get() = selectedProduct?.regularPrice
    val freeTrialPrice: String? get() = selectedProduct?.freeTrialPrice
    val isPlanUnavailable: Boolean get() = !isLoadingProducts && planPrice == null
    val canPurchase: Boolean get() = planPrice != null && !isPurchasing
}

class ProViewModel(
    private val proPlanConfig: ProPlanConfig,
    private val billingManager: BillingManager,
    private val proStatusStore: ProStatusStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<ProUiState> = _uiState.asStateFlow()

    init {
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
            planId = product.planId,
        )
    }

    fun restorePurchase(callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            when (val response = billingManager.queryPurchases()) {
                is QueryResponse.Success -> {
                    val restored = response.data.isNotEmpty()
                    MyApp.setPurchased(restored)
                    proStatusStore.resolve(isPro = restored)
                    callback(restored)
                }

                is QueryResponse.Error -> callback(false)
                QueryResponse.Loading -> callback(false)
            }
        }
    }

    fun consumePurchaseResult() {
        _uiState.update { it.copy(purchaseResult = null) }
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
                if (result is PurchaseResult.Success || result is PurchaseResult.AlreadyOwned) {
                    MyApp.setPurchased(true)
                    proStatusStore.resolve(isPro = true)
                }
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
        freeTrialAvailable = proPlanConfig.freeTrialAvailable,
        freeTrialEnabled = true,
        planType = proPlanConfig.planType,
        freeTrialDays = proPlanConfig.freeTrialDays,
        freeTrialEndMillis = System.currentTimeMillis() +
            TimeUnit.DAYS.toMillis(proPlanConfig.freeTrialDays.toLong()),
    )
}
