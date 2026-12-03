package com.pdfutility.billing.data.entities.product

import com.pdfutility.billing.presentation.enums.ProductType

data class ProductDetail(
    var productId: String,
    var planId: String,
    var productTitle: String,
    var productType: ProductType,
    var pricingDetails: List<PricingPhase>,
    var offerId: String? = null,
) {
    constructor() : this(
        productId = "",
        planId = "",
        productTitle = "",
        productType = ProductType.subs,
        pricingDetails = emptyList(),
        offerId = null,
    )
}
