package com.pdfutility.billing.data.repository

import android.app.Activity
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.pdfutility.billing.data.dataSource.BillingService
import com.pdfutility.billing.presentation.states.BillingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class BillingRepository(private val billingService: BillingService) {

    val isBillingClientReady get() =  billingService.isBillingClientReady
    var currentState: BillingState get() = billingService.currentState
        internal set(value) {
            billingService.currentState = value
        }

    fun startConnection(onResult: (Boolean, String?) -> Unit) = billingService.startConnection(onResult)

    suspend fun queryInAppPurchases() = withContext(Dispatchers.IO) {
        billingService.queryInAppPurchases()
    }

    suspend fun querySubsPurchases() = withContext(Dispatchers.IO) {
        billingService.querySubsPurchases()
    }

    suspend fun queryInAppProductDetails(productIds: List<String>) = withContext(Dispatchers.IO) {
        billingService.queryInAppProductDetails(productIds)
    }

    suspend fun querySubsProductDetails(productIds: List<String>) = withContext(Dispatchers.IO) {
        billingService.querySubsProductDetails(productIds)
    }

    suspend fun purchaseFlow(activity: Activity, params: BillingFlowParams): BillingResult =
        withContext(Dispatchers.Main.immediate) {
            billingService.purchaseFlow(activity, params)
        }

    suspend fun consumePurchases(list: List<Purchase>) = withContext(Dispatchers.IO) {
        billingService.consumePurchases(list)
    }

    suspend fun acknowledgePurchases(list: List<Purchase>) = withContext(Dispatchers.IO) {
        billingService.acknowledgePurchases(list)
    }
}
