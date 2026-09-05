package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.local.AllDocumentsSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppInternalStorageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryOptimizeHelper
import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryUsageStatusSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.appUsage.AppUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.dataUsage.NetworkUsageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventDeleter
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.DisplaySpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.NetworkSpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.ProcessorDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.calendar.CalendarEventScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.notification.NotificationCountStore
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
import com.phone.cleaner.junk.remover.storage.boost.data.local.ProPlanConfig
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.upgrade.Constants
import com.pdfutility.billing.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val localModule = module {
    single { androidContext().contentResolver }
    // The pro-status store comes from appAdsModule; billing is the only thing that resolves it.
    single { ProPlanConfig() }
    single { BillingManager(androidContext()).setSubscriptions(Constants.skuList) }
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

    // Hardware reads for Fix My Phone, one subject per data source; the network one reuses
    // the same connectivity checker the speed test screens read from.
    single { ProcessorDataSource() }
    single { DisplaySpecsDataSource(androidContext()) }
    single { NetworkSpecsDataSource(androidContext(), get()) }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}