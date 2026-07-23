package com.example.alldoccompose.domain.contact.model

data class ContactDeleteResult(
    val deletedCount: Int,
    val failedCount: Int,
) {
    val isSuccess: Boolean get() = deletedCount > 0 && failedCount == 0
}
