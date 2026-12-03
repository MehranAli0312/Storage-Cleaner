package com.phone.cleaner.junk.remover.storage.boost.ui.common

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder

fun List<MediaFile>.sortedFor(order: WaSortOrder): List<MediaFile> = when (order) {
    WaSortOrder.LARGEST -> sortedByDescending { it.sizeInBytes }
    WaSortOrder.NEWEST -> sortedByDescending { it.dateModified }
    WaSortOrder.OLDEST -> sortedBy { it.dateModified }
}
