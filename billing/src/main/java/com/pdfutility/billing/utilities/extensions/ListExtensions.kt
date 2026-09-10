package com.pdfutility.billing.utilities.extensions

internal fun <T> MutableList<T>.setAll(newItems: List<T>) {
    clear(); addAll(newItems)
}
