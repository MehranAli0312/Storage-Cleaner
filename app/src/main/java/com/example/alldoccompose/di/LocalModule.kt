package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.AllDocumentsSource
import com.example.alldoccompose.data.local.AppInternalStorageScanner
import com.example.alldoccompose.data.local.AudioDataSource
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.BatteryOptimizeHelper
import com.example.alldoccompose.data.local.CacheFilesScanner
import com.example.alldoccompose.data.local.MlKitImageLabeler
import com.example.alldoccompose.data.local.EmptyFoldersScanner
import com.example.alldoccompose.data.local.CleanJunkFilesDeleter
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.InstalledAppsScanner
import com.example.alldoccompose.data.local.JunkResidualFilesScanner
import com.example.alldoccompose.data.local.LargeFilesDataSource
import com.example.alldoccompose.data.local.StorageApkFilesScanner
import com.example.alldoccompose.data.local.TempFilesScanner
import com.example.alldoccompose.data.local.TrashMediaScanner
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.data.local.NetworkConnectivityChecker
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.example.alldoccompose.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.example.alldoccompose.data.receiver.BatteryReceiverManager
import com.example.alldoccompose.permission.AppPermissionManager
import com.example.alldoccompose.upgrade.PurchaseHelper
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val localModule = module {
    single { androidContext().contentResolver }
    single { PurchaseHelper(androidContext()) }
    single { AllDocumentsSource() }

    single { AppDataStore(get()) }
    single { AppPermissionManager(androidContext()) }

    single { BatteryReceiverManager(get()) }
    single { BatteryOptimizeHelper(get()) }
    single { JunkResidualFilesScanner(get()) }
    single { TempFilesScanner(get()) }
    single { CacheFilesScanner(get()) }
    single { MlKitImageLabeler(androidContext()) }
    single { EmptyFoldersScanner(get()) }
    single { CleanJunkFilesDeleter() }
    single { AppInternalStorageScanner(get()) }
    single { StorageApkFilesScanner(get()) }
    single { InstalledAppsScanner(get()) }
    single { ImageDataSource() }
    single { TrashMediaScanner(androidContext()) }
    single { VideoDataSource() }
    single { AudioDataSource() }
    single { LargeFilesDataSource() }

    single { NetworkConnectivityChecker(androidContext()) }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}