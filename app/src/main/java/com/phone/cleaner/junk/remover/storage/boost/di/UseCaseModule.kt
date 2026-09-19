package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.CreateContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactBackupDetailUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactFeatureUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactHubCountsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.ListContactBackupsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.RestoreContactBackupUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AllDocumentsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppInternalStorageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDataUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetBatteryInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteCalendarEventsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetCalendarEventsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDailyUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.OptimizeBatteryStepsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ProcessManagerPreferencesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppCacheUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.BrowserDataUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CacheFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CheckInternetConnectivityUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DiagnoseFixMyPhoneUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.RunSpeedTestUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.EmptyFoldersUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CleanSelectedJunkUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkResidualFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.LargeFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.LanguageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.SplashStatusUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.StorageApkFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.TempFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ThumbnailFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ThemeUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.WhatsAppMediaUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { AllDocumentsUseCase(get()) }
    factory { SplashStatusUseCase(get()) }
    factory { LanguageUseCase(get()) }
    factory { ThemeUseCase(get()) }
    factory { ProcessManagerPreferencesUseCase(get()) }

    factory { GetBatteryInfoUseCase(get()) }
    factory { GetDailyUsageUseCase(get()) }
    factory { GetCalendarEventsUseCase(get()) }
    factory { DeleteCalendarEventsUseCase(get()) }
    factory { OptimizeBatteryStepsUseCase(get()) }

    factory { JunkResidualFilesUseCase(get()) }
    factory { TempFilesUseCase(get()) }
    factory { ThumbnailFilesUseCase(get()) }
    factory { CacheFilesUseCase(get()) }
    factory { AppCacheUseCase(get()) }
    factory { BrowserDataUseCase(get()) }
    factory { EmptyFoldersUseCase(get()) }
    factory { CleanSelectedJunkUseCase(get()) }
    factory { AppInternalStorageUseCase(get()) }
    factory { StorageApkFilesUseCase(get()) }
    factory { GetMediaFilesUseCase(get()) }
    factory { LargeFilesUseCase(get()) }
    factory { WhatsAppMediaUseCase(get()) }

    factory { GetAppsUseCase(repository = get()) }
    factory { GetAppUsageUseCase(get()) }
    factory { GetDataUsageUseCase(get()) }
    factory { GetDeviceInfoUseCase(get()) }

    factory { CheckInternetConnectivityUseCase(get()) }

    factory {
        DiagnoseFixMyPhoneUseCase(
            getDeviceInfoUseCase = get(),
            getAppUsageUseCase = get(),
            getDataUsageUseCase = get(),
            getAppsUseCase = get(),
            checkInternetConnectivityUseCase = get(),
        )
    }
    factory { RunSpeedTestUseCase(get()) }

    factory { GetContactFeatureUseCase(get()) }
    factory { DeleteContactsUseCase(get()) }
    factory { GetContactHubCountsUseCase(get(), get()) }
    factory { ListContactBackupsUseCase(get()) }
    factory { GetContactBackupDetailUseCase(get()) }
    factory { CreateContactBackupUseCase(get()) }
    factory { RestoreContactBackupUseCase(get()) }
    factory { DeleteContactBackupUseCase(get()) }
}
