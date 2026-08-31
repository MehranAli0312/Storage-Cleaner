package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.AllDocumentsSource
import com.example.alldoccompose.data.local.AppInternalStorageScanner
import com.example.alldoccompose.data.local.AudioDataSource
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.BatteryOptimizeHelper
import com.example.alldoccompose.data.local.BatteryUsageDataSource
import com.example.alldoccompose.data.local.BatteryUsageStatusSource
import com.example.alldoccompose.data.local.appUsage.AppUsageDataSource
import com.example.alldoccompose.data.local.dataUsage.NetworkUsageDataSource
import com.example.alldoccompose.data.local.calendar.CalendarEventDeleter
import com.example.alldoccompose.data.local.deviceInfo.CameraSpecsDataSource
import com.example.alldoccompose.data.local.deviceInfo.DeviceSpecsDataSource
import com.example.alldoccompose.data.local.deviceInfo.DisplaySpecsDataSource
import com.example.alldoccompose.data.local.deviceInfo.NetworkSpecsDataSource
import com.example.alldoccompose.data.local.deviceInfo.ProcessorDataSource
import com.example.alldoccompose.data.local.calendar.CalendarEventScanner
import com.example.alldoccompose.data.local.notification.NotificationCountStore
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
    single { BatteryUsageDataSource(androidContext()) }
    single { BatteryUsageStatusSource(androidContext()) }
    single { CalendarEventScanner(androidContext()) }
    single { CalendarEventDeleter(androidContext()) }
    single { NotificationCountStore(androidContext()) }
    single { AppUsageDataSource(androidContext(), get()) }
    single { NetworkUsageDataSource(androidContext()) }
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

    // Device Info reads one subject per data source; the network one reuses the same
    // connectivity checker the speed test screens read from.
    single { DeviceSpecsDataSource(androidContext(), get()) }
    single { ProcessorDataSource() }
    single { CameraSpecsDataSource(androidContext()) }
    single { DisplaySpecsDataSource(androidContext()) }
    single { NetworkSpecsDataSource(androidContext(), get()) }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}