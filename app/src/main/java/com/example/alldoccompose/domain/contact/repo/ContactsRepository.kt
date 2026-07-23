package com.example.alldoccompose.domain.contact.repo

import com.example.alldoccompose.domain.contact.model.ContactDeleteResult
import com.example.alldoccompose.domain.contact.model.ContactFeatureFilter
import com.example.alldoccompose.domain.contact.model.ContactFeatureProgress
import com.example.alldoccompose.domain.contact.model.ContactHubCounts
import kotlinx.coroutines.flow.Flow

interface ContactsRepository {
    suspend fun getContactHubCounts(): ContactHubCounts
    fun queryFeatureFlow(filter: ContactFeatureFilter): Flow<ContactFeatureProgress>
    suspend fun deleteContacts(contactIds: Set<Long>): ContactDeleteResult
}
