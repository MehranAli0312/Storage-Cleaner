package com.example.alldoccompose.domain.models

import android.graphics.drawable.Drawable

data class PhoneApps(
    val appName: String,
    val packageName: String,
    val icon: Drawable,
    val sizeKb: Int
)
