package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import java.util.concurrent.atomic.AtomicLong

class MediaLibraryVersionTracker(
    appContext: Context,
) {

    private val counter = AtomicLong(0L)

    val version: Long get() = counter.get()

    init {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                counter.incrementAndGet()
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
                counter.incrementAndGet()
            }
        }

        val resolver = appContext.contentResolver
        OBSERVED_URIS.forEach { uri ->
            runCatching { resolver.registerContentObserver(uri, true, observer) }
        }
    }

    fun isStale(scannedVersion: Long?): Boolean = scannedVersion != version

    private companion object {
        val OBSERVED_URIS = listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Files.getContentUri("external"),
        )
    }
}
