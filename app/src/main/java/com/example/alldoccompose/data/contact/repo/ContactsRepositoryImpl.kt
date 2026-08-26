package com.example.alldoccompose.data.contact.repo

import android.os.SystemClock
import com.example.alldoccompose.data.contact.local.ContactsLocalDataSource
import com.example.alldoccompose.domain.contact.model.ContactDeleteResult
import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactFeatureProgress
import com.example.alldoccompose.domain.contact.model.ContactHubCounts
import com.example.alldoccompose.domain.contact.model.ContactRecord
import com.example.alldoccompose.domain.contact.repo.ContactsRepository
import com.example.alldoccompose.domain.contact.util.ContactHubStatsCalculator
import com.example.alldoccompose.domain.contact.util.IncrementalContactFeatureAccumulator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ContactsRepositoryImpl(
    private val localDataSource: ContactsLocalDataSource,
) : ContactsRepository {

    private companion object {
        /**
         * Progressive results are pushed at most this often. Emitting per batch would make the
         * list re-diff dozens of times per second on a large address book, which is what makes
         * the screen feel stuck right after navigating into it.
         */
        const val MIN_EMIT_INTERVAL_MS = 150L
    }

    private val cacheLock = Mutex()

    @Volatile
    private var cachedContacts: List<ContactRecord>? = null

    /** Our own deletes patch the cache in place; anything else drops it. */
    @Volatile
    private var ignoreNextProviderChange = false

    init {
        localDataSource.registerContactChangeObserver {
            if (ignoreNextProviderChange) {
                ignoreNextProviderChange = false
            } else {
                cachedContacts = null
            }
        }
    }

    override suspend fun getContactHubCounts(forceRefresh: Boolean): ContactHubCounts {
        val contacts = loadContacts(forceRefresh)
        return withContext(Dispatchers.Default) { ContactHubStatsCalculator.calculate(contacts) }
    }

    /**
     * Streams progressive results on a background dispatcher. Grouping and sorting used to run
     * in the collector's context (the main thread), so every partial result blocked the frame
     * that was drawing the screen transition.
     */
    override fun queryFeatureFlow(
        filter: ContactFeatureFilter,
        forceRefresh: Boolean,
    ): Flow<ContactFeatureProgress> = flow {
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

    override suspend fun deleteContacts(contactIds: Set<Long>): ContactDeleteResult {
        ignoreNextProviderChange = true
        val deletedCount = localDataSource.deleteContacts(contactIds)
        if (deletedCount > 0) {
            cacheLock.withLock {
                cachedContacts = cachedContacts?.filterNot { it.id in contactIds }
            }
        }
        return ContactDeleteResult(
            deletedCount = deletedCount,
            failedCount = contactIds.size - deletedCount,
        )
    }

    override suspend fun invalidateCache() {
        cacheLock.withLock { cachedContacts = null }
    }

    private suspend fun loadContacts(forceRefresh: Boolean): List<ContactRecord> {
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
