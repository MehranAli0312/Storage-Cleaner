package com.phone.cleaner.junk.remover.storage.boost.upgrade

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.common.showLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpgradeViewModel(
    private val purchaseHelper: PurchaseHelper,
) : ViewModel() {

    val proWeeklyPrice = purchaseHelper.proWeeklyPrice
    val proMonthlyPrice = purchaseHelper.proMonthlyPrice
    val proYearlyPrice = purchaseHelper.proYearlyPrice
    val buyEnabled = purchaseHelper.buyEnabled

    private val _billingSetupComplete = MutableStateFlow(false)
    val billingSetupComplete = _billingSetupComplete.asStateFlow()

    init {
        showLog("Pro: UpgradeViewModel")
        viewModelScope.launch {
            purchaseHelper.clearSubProductDetail()
            purchaseHelper.billingSetup()
            _billingSetupComplete.value = true
        }
    }

    fun makePurchase(
        proVersionTypeEnum: ProVersionTypeEnum,
        activity: Activity,
        preferFreeTrial: Boolean = true,
    ) {
        purchaseHelper.makePurchase(proVersionTypeEnum, activity, preferFreeTrial)
    }

    fun restorePurchase(callback: (Boolean) -> Unit) {
        purchaseHelper.restorePurchase(callback)
    }
}
