package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import java.util.concurrent.atomic.AtomicLong

class MediaLibraryVersionTracker(
    appContext: Context,
) {

    private val handler = Handler(Looper.getMainLooper())

    private val counters = MediaLibraryKind.entries.associateWith { AtomicLong(0L) }

    private val pendingBumps = MediaLibraryKind.entries.associateWith { kind ->
        Runnable { counters.getValue(kind).incrementAndGet() }
    }

    val version: Long get() = counters.values.sumOf { it.get() }

    fun version(kind: MediaLibraryKind): Long = counters.getValue(kind).get()

    init {
        val observer = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                scheduleBump(null)
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
                scheduleBump(uri)
            }
        }

        val resolver = appContext.contentResolver
        OBSERVED_URIS.forEach { uri ->
            runCatching { resolver.registerContentObserver(uri, true, observer) }
        }
    }

    private fun scheduleBump(uri: Uri?) {
        val changed = uri?.let(::kindOf)
        val kinds = if (changed == null) {
            MediaLibraryKind.entries
        } else {
            listOf(changed, MediaLibraryKind.FILES)
        }

        kinds.forEach { kind ->
            val bump = pendingBumps.getValue(kind)
            handler.removeCallbacks(bump)
            handler.postDelayed(bump, DEBOUNCE_MS)
        }
    }

    private fun kindOf(uri: Uri): MediaLibraryKind? {
        val path = uri.toString()
        return when {
            "/images/" in path -> MediaLibraryKind.IMAGES
            "/video/" in path -> MediaLibraryKind.VIDEOS
            "/audio/" in path -> MediaLibraryKind.AUDIOS
            else -> null
        }
    }

    private companion object {

        const val DEBOUNCE_MS = 700L

        val OBSERVED_URIS = listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Files.getContentUri("external"),
        )
    }
}
