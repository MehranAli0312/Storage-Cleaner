package com.pdfutility.billing.data.entities.purchase

import com.pdfutility.billing.presentation.enums.ProductType

data class PurchaseDetail(
    val productId: String,
    val productType: ProductType,
    val purchaseToken: String,

    var productTitle: String?,
    var planTitle: String?,
    var planId: String?,

    val purchaseTime: String,
    val purchaseTimeMillis: Long,
    val isAutoRenewing: Boolean,
    val isAcknowledged: Boolean,
    val isPurchased: Boolean = true,
)
