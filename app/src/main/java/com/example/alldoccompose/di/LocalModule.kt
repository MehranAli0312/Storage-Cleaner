package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.ApkDataScanner
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.InternalAppDataScanner
import com.example.alldoccompose.data.local.ResidualScanner
import com.example.alldoccompose.data.receiver.BatteryReceiverManager
import org.koin.dsl.module


val localModule = module {
    single { AppDataStore(get()) }

    single { BatteryReceiverManager(get()) }
    single { ResidualScanner(get()) }
    single { InternalAppDataScanner(get()) }
    single { ApkDataScanner(get()) }

}