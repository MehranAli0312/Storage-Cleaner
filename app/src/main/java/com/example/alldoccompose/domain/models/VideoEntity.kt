package com.example.alldoccompose.domain.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class VideoEntity(
    val path: String,
    val name: String,
    val readableSize: String,
    val readableDate: String,
    val sizeInBytes: Long,
) : Parcelable
