package com.example.alldoccompose.domain.models

import androidx.annotation.Keep

@Keep
data class WhatsAppMediaFolder(
    val path: String,
    val isSent: Boolean
)