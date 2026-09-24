package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind

@get:StringRes
val CleanerOperationKind.processingTitleRes: Int
    get() = when (this) {
        CleanerOperationKind.JUNK -> R.string.junk_clean_title
        CleanerOperationKind.PHOTOS -> R.string.processing_title_photos
        CleanerOperationKind.VIDEOS -> R.string.processing_title_videos
        CleanerOperationKind.AUDIOS -> R.string.processing_title_audios
        CleanerOperationKind.FILES -> R.string.processing_title_files
        CleanerOperationKind.WHATSAPP_MEDIA -> R.string.processing_title_whatsapp
        CleanerOperationKind.CONTACTS -> R.string.processing_title_contacts
        CleanerOperationKind.CALENDAR_EVENTS -> R.string.processing_title_calendar
    }
