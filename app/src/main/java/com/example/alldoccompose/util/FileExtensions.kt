package com.example.alldoccompose.util

import android.content.Context
import android.media.MediaScannerConnection
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

fun Long.toReadableDate(isInMilliseconds: Boolean = false): String {
    val date = if (isInMilliseconds) Date(this) else Date(this * 1000)
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return format.format(date)
}

fun Long.toReadableSize(): String {
    if (this <= 0) return "0B"

    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (log10(this.toDouble()) / log10(1024.0)).toInt()
    return String.format(
        Locale.getDefault(),
        "(%.0f %s)",
        this / 1024.0.pow(digitGroups.toDouble()),
        units[digitGroups]
    )
}

suspend fun refreshMediaStore(context: Context, file: String, callback: () -> Unit) =
    withContext(IO) {
        MediaScannerConnection.scanFile(
            context,
            arrayOf(file),
            null
        ) { _, _ ->
            showLog("refreshMediaStore: ")
            callback()
        }
    }