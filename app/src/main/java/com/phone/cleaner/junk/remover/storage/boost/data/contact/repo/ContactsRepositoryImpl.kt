package com.phone.cleaner.junk.remover.storage.boost.data.contact.repo

import android.os.SystemClock
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactsLocalDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactDeleteResult
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.util.ContactHubStatsCalculator
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.util.IncrementalContactFeatureAccumulator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

class ContactsRepositoryImpl(
    private val localDataSource: ContactsLocalDataSource,
) : ContactsRepository {

    private companion object {
        const val MIN_EMIT_INTERVAL_MS = 150L
    }

    private val cacheLock = Mutex()

    private val version = AtomicLong(0L)

    override val dataVersion: Long get() = version.get()

    @Volatile
    private var cachedContacts: List<ContactRecord>? = null

    @Volatile
    private var ignoreNextProviderChange = false

    private fun ensureObserverRegistered() {
        localDataSource.registerContactChangeObserver {
            if (ignoreNextProviderChange) {
                ignoreNextProviderChange = false
            } else {
                cachedContacts = null
                version.incrementAndGet()
            }
        }
    }

    override suspend fun getContactHubCounts(forceRefresh: Boolean): ContactHubCounts {
        val contacts = loadContacts(forceRefresh)
        return withContext(Dispatchers.Default) { ContactHubStatsCalculator.calculate(contacts) }
    }

    override fun queryFeatureFlow(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean,
    ): Flow<ContactFeatureProgress> = flow {
        if (!localDataSource.hasReadPermission()) {
            val empty = IncrementalContactFeatureAccumulator(filter)
            emit(ContactFeatureProgress(result = empty.snapshot(), isScanning = false))
            return@flow
        }
        ensureObserverRegistered()

        cachedContacts.takeUnless { forceRefresh }?.let { contacts ->
            val accumulator = IncrementalContactFeatureAccumulator(filter)
            accumulator.addAll(contacts)
            emit(ContactFeatureProgress(result = accumulator.snapshot(), isScanning = false))
            return@flow
        }

        val accumulator = IncrementalContactFeatureAccumulator(filter)
        val scanned = mutableListOf<ContactRecord>()
        var lastEmitAt = 0L

        localDataSource.streamContactBatches().collect { batch ->
            accumulator.addAll(batch)
            scanned += batch

            val now = SystemClock.elapsedRealtime()
            if (now - lastEmitAt >= MIN_EMIT_INTERVAL_MS) {
                lastEmitAt = now
                emit(ContactFeatureProgress(result = accumulator.snapshot(), isScanning = true))
            }
        }

        cacheContacts(scanned)
        emit(ContactFeatureProgress(result = accumulator.snapshot(), isScanning = false))
    }.flowOn(Dispatchers.Default)

    override suspend fun deleteContacts(
        contactIds: Set<Long>,
        onProgress: (processed: Int) -> Unit,
    ): ContactDeleteResult {
        if (!localDataSource.hasWritePermission()) {
            return ContactDeleteResult(deletedIds = emptySet(), failedCount = contactIds.size)
        }
        ignoreNextProviderChange = true
        val deletedIds = localDataSource.deleteContacts(contactIds, onProgress)
        if (deletedIds.isNotEmpty()) {
            cacheLock.withLock {
                cachedContacts = cachedContacts?.filterNot { it.id in deletedIds }
            }
            version.incrementAndGet()
        }
        return ContactDeleteResult(
            deletedIds = deletedIds,
            failedCount = contactIds.size - deletedIds.size,
        )
    }

    override suspend fun invalidateCache() {
        cacheLock.withLock { cachedContacts = null }
        version.incrementAndGet()
    }

    private suspend fun loadContacts(forceRefresh: Boolean): List<ContactRecord> {
        if (!localDataSource.hasReadPermission()) return emptyList()
        ensureObserverRegistered()

        cachedContacts.takeUnless { forceRefresh }?.let { return it }

        return cacheLock.withLock {
            cachedContacts.takeUnless { forceRefresh }?.let { return@withLock it }

            val contacts = mutableListOf<ContactRecord>()
            localDataSource.streamContactBatches().collect { batch -> contacts += batch }
            contacts.toList().also { cachedContacts = it }
        }
    }

    private suspend fun cacheContacts(contacts: List<ContactRecord>) {
        cacheLock.withLock { cachedContacts = contacts.toList() }
    }
}
