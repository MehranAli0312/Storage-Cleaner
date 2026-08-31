package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import java.util.concurrent.atomic.AtomicLong

/**
 * Tracks how many times the device media library has changed.
 *
 * Duplicate scans are expensive, so their results are cached. Without a signal telling us the
 * library moved on, that cache would survive for the whole process and the user would keep seeing
 * the first scan's results even after adding or removing files. Every scan records the [version] it
 * ran against; when the recorded value no longer matches [version], the cache is stale and the
 * next request rescans.
 *
 * Observers are registered once for the app's lifetime, so changes are picked up even while the
 * user is on another screen or the app is in the background.
 */
class MediaLibraryVersionTracker(
    appContext: Context,
) {

    private val counter = AtomicLong(0L)

    /** Bumped every time the media library reports a change. */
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

    /** True when [scannedVersion] was captured before the latest library change. */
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
