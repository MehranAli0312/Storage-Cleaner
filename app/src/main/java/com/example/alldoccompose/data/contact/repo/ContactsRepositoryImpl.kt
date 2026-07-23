package com.example.alldoccompose.data.contact.repo

import com.example.alldoccompose.data.contact.local.ContactsLocalDataSource
import com.example.alldoccompose.domain.contact.model.ContactDeleteResult
import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactFeatureProgress
import com.example.alldoccompose.domain.contact.model.ContactHubCounts
import com.example.alldoccompose.domain.contact.repo.ContactsRepository
import com.example.alldoccompose.domain.contact.util.ContactHubStatsCalculator
import com.example.alldoccompose.domain.contact.util.IncrementalContactFeatureAccumulator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList

class ContactsRepositoryImpl(
    private val localDataSource: ContactsLocalDataSource,
) : ContactsRepository {

    companion object {
        private const val EMIT_EVERY_N_CONTACTS = 8
    }

    override suspend fun getContactHubCounts(): ContactHubCounts {
        val contacts = localDataSource.streamAllContacts().toList()
        return ContactHubStatsCalculator.calculate(contacts)
    }

    override fun queryFeatureFlow(filter: ContactFeatureFilter): Flow<ContactFeatureProgress> = flow {
        val accumulator = IncrementalContactFeatureAccumulator(filter)
        var processed = 0

        localDataSource.streamAllContacts().collect { contact ->
            accumulator.add(contact)
            processed++
            if (processed == 1 || processed % EMIT_EVERY_N_CONTACTS == 0) {
                emit(
                    ContactFeatureProgress(
                        result = accumulator.snapshot(),
                        isScanning = true,
                    ),
                )
            }
        }

        emit(
            ContactFeatureProgress(
                result = accumulator.snapshot(),
                isScanning = false,
            ),
        )
    }

    override suspend fun deleteContacts(contactIds: Set<Long>): ContactDeleteResult {
        val deletedCount = localDataSource.deleteContacts(contactIds)
        val failedCount = contactIds.size - deletedCount
        return ContactDeleteResult(
            deletedCount = deletedCount,
            failedCount = failedCount,
        )
    }
}
