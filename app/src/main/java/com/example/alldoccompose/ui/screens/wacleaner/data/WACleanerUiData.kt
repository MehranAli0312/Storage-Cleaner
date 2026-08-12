package com.example.alldoccompose.ui.screens.wacleaner.data

import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.util.states.WhatsAppMediaLoadingState

internal fun docIconRes(ext: String): Int = when (ext) {
    "pdf" -> R.drawable.ic_pdf
    "ppt", "pptx" -> R.drawable.ic_ppt
    "xls", "xlsx" -> R.drawable.ic_xl
    "doc", "docx" -> R.drawable.ic_doc
    "txt" -> R.drawable.ic_text
    else -> R.drawable.ic_files_sample
}

internal fun WhatsAppMediaLoadingState.allItems(): List<WhatsAppMediaEntity> = when (this) {
    is WhatsAppMediaLoadingState.Success -> received + sent
    is WhatsAppMediaLoadingState.Complete -> received + sent
    else -> emptyList()
}

internal fun WhatsAppMediaLoadingState.isLoading(): Boolean =
    this is WhatsAppMediaLoadingState.Loading || this is WhatsAppMediaLoadingState.Idle

internal fun List<WhatsAppMediaEntity>.totalBytes(): Long = sumOf { it.sizeInBytes }

internal fun WhatsAppMediaLoadingState.tabItems(isSent: Boolean): List<WhatsAppMediaEntity> =
    when (this) {
        is WhatsAppMediaLoadingState.Success -> if (isSent) sent else received
        is WhatsAppMediaLoadingState.Complete -> if (isSent) sent else received
        else -> emptyList()
    }

internal fun WhatsAppMediaLoadingState.audioTabItems(isSent: Boolean): List<WhatsAppMediaEntity> =
    tabItems(isSent)

internal fun WhatsAppMediaLoadingState.docAllItems(): List<WhatsAppMediaEntity> = when (this) {
    is WhatsAppMediaLoadingState.Success -> received + sent
    is WhatsAppMediaLoadingState.Complete -> received + sent
    else -> emptyList()
}
