package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.local.AllDocumentsSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppInternalStorageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryOptimizeHelper
import com.phone.cleaner.junk.remover.storage.boost.data.local.CacheFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.MlKitImageLabeler
import com.phone.cleaner.junk.remover.storage.boost.data.local.EmptyFoldersScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanJunkFilesDeleter
import com.phone.cleaner.junk.remover.storage.boost.data.local.ImageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.JunkResidualFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.LargeFilesDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.StorageApkFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.TempFilesScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.TrashMediaScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.VideoDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.upgrade.PurchaseHelper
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