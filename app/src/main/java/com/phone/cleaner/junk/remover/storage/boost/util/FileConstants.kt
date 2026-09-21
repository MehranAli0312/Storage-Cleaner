package com.phone.cleaner.junk.remover.storage.boost.util

const val WHATSAPP_MEDIA_PATH_LEGACY = "WhatsApp/Media"
const val WHATSAPP_MEDIA_PATH_SCOPED = "Android/media/com.whatsapp/WhatsApp/Media"

const val COMPRESSED_PHOTOS_FOLDER = "CompressedPhotos"
const val COMPRESSED_VIDEOS_FOLDER = "CompressedVideos"

val appOwnedFolderNames = setOf(
    COMPRESSED_PHOTOS_FOLDER.lowercase(),
    COMPRESSED_VIDEOS_FOLDER.lowercase(),
)

enum class WhatsAppMediaType {
    IMAGE,
    AUDIO,
    VIDEO,
    DOCUMENT
}