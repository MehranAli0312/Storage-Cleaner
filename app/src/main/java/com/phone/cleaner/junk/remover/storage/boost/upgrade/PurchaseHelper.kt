package com.phone.cleaner.junk.remover.storage.boost.upgrade

import com.phone.cleaner.junk.remover.storage.boost.R
import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusStore
import com.phone.cleaner.junk.remover.storage.boost.topLevel.MyApp
import com.phone.cleaner.junk.remover.storage.boost.upgrade.Constants.skuList
import com.example.common.Constants.isProVersion
import com.example.common.showLog
import com.example.common.showToast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.CopyOnWriteArrayList
import java.util.regex.Pattern

class PurchaseHelper(
    private val context: Context,
    private val proStatusStore: ProStatusStore,
) {

    private var billingClient: BillingClient? = null
    private val productDetailsList = CopyOnWriteArrayList<ProductDetails>()

    private val _proWeeklyPrice = MutableStateFlow(PlanPriceInfo())
    val proWeeklyPrice = _proWeeklyPrice.asStateFlow()

    private val _proMonthlyPrice = MutableStateFlow(PlanPriceInfo())
    val proMonthlyPrice = _proMonthlyPrice.asStateFlow()

    private val _proYearlyPrice = MutableStateFlow(PlanPriceInfo())
    val proYearlyPrice = _proYearlyPrice.asStateFlow()

    private val _buyEnabled = MutableStateFlow(false)
    val buyEnabled = _buyEnabled.asStateFlow()

    private val _statusText = MutableStateFlow("Initializing...")
    val statusText = _statusText.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { completePurchase(it) }
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _statusText.value = "Purchase Canceled"
            }

            else -> {
                _statusText.value = "Purchase Error"
                showLog("Billing purchase error: ${billingResult.debugMessage}")
            }
        }
    }

    fun clearSubProductDetail() {
        productDetailsList.clear()
    }

    fun billingSetup() {
        if (billingClient?.isReady == true) {
            queryAllProducts()
            checkPurchase()
            return
        }

        billingClient = BillingClient.newBuilder(context)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
            )
            .enableAutoServiceReconnection()
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _statusText.value = "Billing Client Connected"
                    queryAllProducts()
                    checkPurchase()
                } else {
                    _statusText.value = "Billing Client Connection Failure"
                    showLog("Billing setup failed: ${billingResult.debugMessage}")
                    // No answer is coming. Close the question rather than leaving pro status
                    // UNKNOWN, which would block every full-screen ad for the whole session.
                    proStatusStore.resolveUnknownAsFree()
                }
            }

            override fun onBillingServiceDisconnected() {
                _statusText.value = "Billing Client Connection Lost"
                // Deliberately does not resolve pro status. Auto-reconnection will re-run the
                // purchase check, and a drop between connecting and the query returning is
                // precisely the case where calling the user FREE would show a subscriber an ad.
                // Leaving it UNKNOWN costs at most one skipped ad.
            }
        }) ?: run {
            proStatusStore.resolveUnknownAsFree()
            context.showToast(context.getString(R.string.error_billing_issue))
        }
    }

    private fun queryAllProducts() {
        skuList.forEach { queryProduct(it) }
    }

    fun queryProduct(productId: String) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        billingClient?.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                _statusText.value = "Response issue"
                return@queryProductDetailsAsync
            }

            val details = result.productDetailsList
            if (details.isEmpty()) {
                _statusText.value = "No Matching Products Found"
                _buyEnabled.value = false
                return@queryProductDetailsAsync
            }

            val product = details.first()
            productDetailsList.removeAll { it.productId == product.productId }
            productDetailsList.add(product)
            _buyEnabled.value = true
            refreshPrice(product.productId)
        }
    }

    fun getPricesValue(productId: String) = refreshPrice(productId)

    private fun refreshPrice(productId: String) {
        val info = extractPlanPrice(productId)
        when (productId) {
            Constants.WEEKLY_BASE_PLAN -> _proWeeklyPrice.value = info
            Constants.MONTHLY_BASE_PLAN -> _proMonthlyPrice.value = info
            Constants.YEARLY_BASE_PLAN -> _proYearlyPrice.value = info
        }
    }

    private fun extractPlanPrice(productId: String): PlanPriceInfo {
        val product = productDetailsList.firstOrNull { it.productId == productId } ?: return PlanPriceInfo()
        val offer = selectOffer(product, preferTrial = true) ?: return PlanPriceInfo()
        val phases = offer.pricingPhases.pricingPhaseList
        if (phases.isEmpty()) return PlanPriceInfo()

        val trialPhase = phases.firstOrNull { it.priceAmountMicros == 0L }
        val paidPhase = phases.lastOrNull { it.priceAmountMicros > 0L } ?: phases.last()

        return PlanPriceInfo(
            amount = paidPhase.priceAmountMicros / 1_000_000.0,
            currencyCode = paidPhase.priceCurrencyCode.orEmpty(),
            formattedPrice = paidPhase.formattedPrice.orEmpty(),
            hasFreeTrial = trialPhase != null,
            trialPeriodDays = trialPhase?.billingPeriod?.let { parseBillingPeriodDays(it) } ?: 0,
        )
    }

    private fun selectOffer(
        product: ProductDetails,
        preferTrial: Boolean,
    ): ProductDetails.SubscriptionOfferDetails? {
        val offers = product.subscriptionOfferDetails.orEmpty()
        if (offers.isEmpty()) return null

        return if (preferTrial) {
            offers.firstOrNull { offer ->
                offer.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L }
            } ?: offers.first()
        } else {
            offers.firstOrNull { offer ->
                offer.pricingPhases.pricingPhaseList.none { it.priceAmountMicros == 0L }
            } ?: offers.first()
        }
    }

    private fun parseBillingPeriodDays(period: String): Int {
        // e.g. P3D, P1W, P1M
        val dayMatcher = Pattern.compile("(\\d+)D").matcher(period)
        if (dayMatcher.find()) return dayMatcher.group(1)?.toIntOrNull() ?: 0
        val weekMatcher = Pattern.compile("(\\d+)W").matcher(period)
        if (weekMatcher.find()) return (weekMatcher.group(1)?.toIntOrNull() ?: 0) * 7
        val monthMatcher = Pattern.compile("(\\d+)M").matcher(period)
        if (monthMatcher.find()) return (monthMatcher.group(1)?.toIntOrNull() ?: 0) * 30
        return 0
    }

    private fun completePurchase(item: Purchase) {
        if (item.purchaseState != Purchase.PurchaseState.PURCHASED) return

        MyApp.addPurchasedProduct(item)
        MyApp.setPurchased(true)
        isProVersion.postValue(true)
        proStatusStore.resolve(isPro = true)
        acknowledgePurchase(item)
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient?.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                showLog("Acknowledge failed: ${result.debugMessage}")
            }
        }
    }

    fun makePurchase(
        proType: ProVersionTypeEnum,
        activity: Activity,
        preferFreeTrial: Boolean = true,
    ) {
        val itemSku = skuList.getOrNull(proType.getIndex()) ?: run {
            context.showToast(context.getString(R.string.error_sku_not_valid))
            return
        }
        val product = productDetailsList.firstOrNull { it.productId == itemSku } ?: run {
            context.showToast(context.getString(R.string.error_sku_not_valid))
            return
        }

        if (MyApp.purchasedProducts.any { it.products.contains(itemSku) }) {
            context.showToast(context.getString(R.string.error_already_purchased))
            return
        }

        launchGoogleBillingFlow(activity, product, preferFreeTrial)
    }

    private fun launchGoogleBillingFlow(
        activity: Activity,
        productDetails: ProductDetails,
        preferFreeTrial: Boolean,
    ) {
        val offer = selectOffer(productDetails, preferFreeTrial)
        val productDetailsParamsList = if (
            productDetails.productType == BillingClient.ProductType.SUBS && offer != null
        ) {
            listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .setOfferToken(offer.offerToken)
                    .build()
            )
        } else {
            listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .build()
            )
        }

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val billingResult = billingClient?.launchBillingFlow(activity, billingFlowParams)
        if (billingResult?.responseCode != BillingClient.BillingResponseCode.OK) {
            activity.showToast(activity.getString(R.string.error_billing_launch_failed))
        }
    }

    fun restorePurchase(callback: (Boolean) -> Unit) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient?.queryPurchasesAsync(params) { _, purchases ->
            val active = purchases.filter {
                it.purchaseState == Purchase.PurchaseState.PURCHASED
            }
            if (active.isNotEmpty()) {
                active.forEach { purchase ->
                    MyApp.addPurchasedProduct(purchase)
                    acknowledgePurchase(purchase)
                }
                MyApp.setPurchased(true)
                isProVersion.postValue(true)
                proStatusStore.resolve(isPro = true)
                callback(true)
            } else {
                MyApp.setPurchased(false)
                isProVersion.postValue(false)
                proStatusStore.resolve(isPro = false)
                callback(false)
            }
        } ?: run {
            proStatusStore.resolveUnknownAsFree()
            callback(false)
        }
    }

    fun checkPurchase() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient?.queryPurchasesAsync(params) { _, purchases ->
            val active = purchases.filter {
                it.purchaseState == Purchase.PurchaseState.PURCHASED
            }
            if (active.isNotEmpty()) {
                active.forEach { purchase ->
                    MyApp.addPurchasedProduct(purchase)
                    acknowledgePurchase(purchase)
                }
                MyApp.setPurchased(true)
                isProVersion.postValue(true)
                proStatusStore.resolve(isPro = true)
            } else {
                MyApp.setPurchased(false)
                isProVersion.postValue(false)
                proStatusStore.resolve(isPro = false)
            }
        } ?: proStatusStore.resolveUnknownAsFree()
    }
}
