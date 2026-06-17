package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.PhoneApps

interface AppsRepository {

    suspend fun getPhoneSystemApps(): List<PhoneApps>

    suspend fun getInstalledApps(): List<PhoneApps>
}
