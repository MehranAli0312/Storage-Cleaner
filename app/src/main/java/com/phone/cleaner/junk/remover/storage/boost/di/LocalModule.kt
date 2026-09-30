package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.DeviceFilesDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.KeyValueTextStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.BlurImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarVideoScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.PhotoGroupSummaryStore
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
import com.phone.cleaner.junk.remover.storage.boost.data.local.JunkTreeScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppCacheScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.BrowserDataCleaner
import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanerAutomationRunner
import com.phone.cleaner.junk.remover.storage.boost.data.local.MlKitImageLabeler
import com.phone.cleaner.junk.remover.storage.boost.data.local.CleanJunkFilesDeleter
import com.phone.cleaner.junk.remover.storage.boost.data.local.ImageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.PackageChangeVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.TrashMediaScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.VideoDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.phone.cleaner.junk.remover.storage.boost.data.local.ProPlanConfig
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.AdsRemoteDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.pdfutility.billing.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localModule = module {
    single { androidContext().contentResolver }
    single { ProPlanConfig() }
    single { AdsRemoteDataStore(androidContext()) }
    single {
        BillingManager(androidContext())
            .setSubscriptions(ProPlan.subscriptionProductIds)
            .setNonConsumables(ProPlan.oneTimeProductIds)
    }
    single { DeviceFilesDataSource() }

    single { AppDataStore(get()) }
    single {
        SimilarImageScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.PERCEPTUAL_HASHES_FILE),
        )
    }
    single {
        SimilarVideoScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.VIDEO_FINGERPRINTS_FILE),
        )
    }
    single {
        BlurImageScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.SHARPNESS_SCORES_FILE),
        )
    }
    single { PhotoGroupSummaryStore(androidContext()) }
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
    single { JunkTreeScanner(get()) }
    single { AppCacheScanner(androidContext()) }
    single { CleanerAutomationRunner(androidContext()) }
    single { AppCacheCleaner(get(), get()) }
    single { BrowserAppsScanner(androidContext()) }
    single { BrowserDataCleaner(get(), get()) }
    single { MlKitImageLabeler(androidContext()) }
    single { CleanJunkFilesDeleter() }
    single { InstalledAppsScanner(get()) }
    single { PackageChangeVersionTracker(androidContext()) }
    single { ImageDataSource() }
    single { TrashMediaScanner(androidContext()) }
    single { VideoDataSource() }
    single { AudioDataSource() }

    single { NetworkConnectivityChecker(androidContext()) }

    single { ProcessorDataSource() }
    single { DisplaySpecsDataSource(androidContext()) }
    single { NetworkSpecsDataSource(androidContext(), get()) }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }

}
