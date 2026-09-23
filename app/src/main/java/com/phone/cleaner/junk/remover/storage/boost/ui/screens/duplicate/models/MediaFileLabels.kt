package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import android.text.format.DateUtils
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

private const val MILLIS_PER_SECOND = 1_000L

internal val MediaFile.shortDate: String
    get() = readableDate.substringBefore(' ').ifBlank { readableDate }

internal val MediaFile.durationLabel: String?
    get() = durationMs.takeIf { it > 0L }?.let { DateUtils.formatElapsedTime(it / MILLIS_PER_SECOND) }
