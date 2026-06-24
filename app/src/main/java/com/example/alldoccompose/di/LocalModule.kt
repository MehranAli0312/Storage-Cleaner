package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.ApkDataScanner
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.InternalAppDataScanner
import com.example.alldoccompose.data.local.ResidualScanner
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.example.alldoccompose.data.receiver.BatteryReceiverManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val localModule = module {
    single { androidContext().contentResolver }

    single { AppDataStore(get()) }

    single { BatteryReceiverManager(get()) }
    single { ResidualScanner(get()) }
    single { InternalAppDataScanner(get()) }
    single { ApkDataScanner(get()) }

    single { ImageDataSource() }
    single { VideoDataSource() }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}