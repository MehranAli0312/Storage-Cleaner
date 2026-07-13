package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.AllDocumentsSource
import com.example.alldoccompose.data.local.AppInternalStorageScanner
import com.example.alldoccompose.data.local.AudioDataSource
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.BatteryOptimizeHelper
import com.example.alldoccompose.data.local.CacheFilesScanner
import com.example.alldoccompose.data.local.CleanJunkFilesDeleter
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.InstalledAppsScanner
import com.example.alldoccompose.data.local.JunkResidualFilesScanner
import com.example.alldoccompose.data.local.LargeFilesDataSource
import com.example.alldoccompose.data.local.StorageApkFilesScanner
import com.example.alldoccompose.data.local.TempFilesScanner
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.example.alldoccompose.data.receiver.BatteryReceiverManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val localModule = module {
    single { androidContext().contentResolver }
    single { AllDocumentsSource() }

    single { AppDataStore(get()) }

    single { BatteryReceiverManager(get()) }
    single { BatteryOptimizeHelper(get()) }
    single { JunkResidualFilesScanner(get()) }
    single { TempFilesScanner(get()) }
    single { CacheFilesScanner(get()) }
    single { CleanJunkFilesDeleter() }
    single { AppInternalStorageScanner(get()) }
    single { StorageApkFilesScanner(get()) }
    single { InstalledAppsScanner(get()) }
    single { ImageDataSource() }
    single { VideoDataSource() }
    single { AudioDataSource() }
    single { LargeFilesDataSource() }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}