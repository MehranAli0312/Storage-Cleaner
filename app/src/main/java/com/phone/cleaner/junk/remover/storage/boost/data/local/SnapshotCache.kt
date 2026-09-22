package com.phone.cleaner.junk.remover.storage.boost.data.local

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.lang.ref.SoftReference

class SnapshotCache<T : Any>(
    private val timeToLiveMs: Long = NO_EXPIRY,
    private val isCacheable: (T) -> Boolean = { true },
    private val nowMs: () -> Long = System::currentTimeMillis,
) {

    private val mutex = Mutex()

    private var version: Long? = null

    private var loadedAtMs = 0L

    private var value: SoftReference<T>? = null

    suspend fun get(requestedVersion: Long, load: suspend () -> T): T {
        cached(requestedVersion)?.let { return it }

        return mutex.withLock {
            cached(requestedVersion)?.let { return@withLock it }

            val loaded = load()
            if (isCacheable(loaded)) {
                value = SoftReference(loaded)
                version = requestedVersion
                loadedAtMs = nowMs()
            }
            loaded
        }
    }

    private fun cached(requestedVersion: Long): T? {
        if (version != requestedVersion) return null
        if (timeToLiveMs != NO_EXPIRY && nowMs() - loadedAtMs > timeToLiveMs) return null
        return value?.get()
    }

    companion object {

        const val NO_EXPIRY = 0L

        const val FOLDER_SCAN_TTL_MS = 5L * 60L * 1000L
    }
}
