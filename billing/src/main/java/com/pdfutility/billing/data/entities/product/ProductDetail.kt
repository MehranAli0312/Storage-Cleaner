package com.pdfutility.billing.data.entities.product

import com.pdfutility.billing.presentation.enums.ProductType

data class ProductDetail(
    var productId: String,
    var planId: String,
    var productTitle: String,
    var productType: ProductType,
    var pricingDetails: List<PricingPhase>
) {
    constructor() : this(
        productId = "",
        planId = "",
        productTitle = "",
        productType = ProductType.subs,
        pricingDetails = emptyList()
    )
}
