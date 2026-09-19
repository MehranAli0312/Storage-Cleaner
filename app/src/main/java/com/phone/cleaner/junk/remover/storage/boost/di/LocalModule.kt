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
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserDataCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanerAutomationRunner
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
import com.phone.cleaner.junk.remover.storage.boost.data.local.ThumbnailFilesScanner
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
    single { ThumbnailFilesScanner(get()) }
    single { CacheFilesScanner(get()) }
    single { AppCacheScanner(androidContext()) }
    single { CleanerAutomationRunner(androidContext()) }
    single { AppCacheCleaner(get(), get()) }
    single { BrowserAppsScanner(androidContext()) }
    single { BrowserDataCleaner(get(), get()) }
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

    single { ProcessorDataSource() }
    single { DisplaySpecsDataSource(androidContext()) }
    single { NetworkSpecsDataSource(androidContext(), get()) }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}
