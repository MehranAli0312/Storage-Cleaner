package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.JunkTreeScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkTreeRepository
import java.util.concurrent.atomic.AtomicLong

class JunkTreeRepositoryImpl(
    private val junkTreeScanner: JunkTreeScanner,
) : JunkTreeRepository {

    private val version = AtomicLong(0L)

    private val scan = SnapshotCache<JunkTreeScan>(
        timeToLiveMs = SnapshotCache.FOLDER_SCAN_TTL_MS,
    )

    override suspend fun scanJunkTree(): JunkTreeScan =
        scan.get(version.get()) { junkTreeScanner.scan() }

    override fun invalidate() {
        version.incrementAndGet()
    }
}
