package com.example.alldoccompose.di

import com.example.alldoccompose.domain.contact.usecase.CreateContactBackupUseCase
import com.example.alldoccompose.domain.contact.usecase.DeleteContactBackupUseCase
import com.example.alldoccompose.domain.contact.usecase.DeleteContactsUseCase
import com.example.alldoccompose.domain.contact.usecase.GetContactBackupDetailUseCase
import com.example.alldoccompose.domain.contact.usecase.GetContactFeatureUseCase
import com.example.alldoccompose.domain.contact.usecase.GetContactHubCountsUseCase
import com.example.alldoccompose.domain.contact.usecase.ListContactBackupsUseCase
import com.example.alldoccompose.domain.contact.usecase.RestoreContactBackupUseCase
import com.example.alldoccompose.domain.usecase.AllDocumentsUseCase
import com.example.alldoccompose.domain.usecase.AppInternalStorageUseCase
import com.example.alldoccompose.domain.usecase.GetAppsUseCase
import com.example.alldoccompose.domain.usecase.GetAppUsageUseCase
import com.example.alldoccompose.domain.usecase.GetDataUsageUseCase
import com.example.alldoccompose.domain.usecase.GetDeviceInfoUseCase
import com.example.alldoccompose.domain.usecase.GetBatteryInfoUseCase
import com.example.alldoccompose.domain.usecase.DeleteCalendarEventsUseCase
import com.example.alldoccompose.domain.usecase.GetCalendarEventsUseCase
import com.example.alldoccompose.domain.usecase.GetDailyUsageUseCase
import com.example.alldoccompose.domain.usecase.OptimizeBatteryStepsUseCase
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.domain.usecase.CacheFilesUseCase
import com.example.alldoccompose.domain.usecase.CheckInternetConnectivityUseCase
import com.example.alldoccompose.domain.usecase.DiagnoseFixMyPhoneUseCase
import com.example.alldoccompose.domain.usecase.RunSpeedTestUseCase
import com.example.alldoccompose.domain.usecase.EmptyFoldersUseCase
import com.example.alldoccompose.domain.usecase.CleanSelectedJunkUseCase
import com.example.alldoccompose.domain.usecase.JunkResidualFilesUseCase
import com.example.alldoccompose.domain.usecase.LargeFilesUseCase
import com.example.alldoccompose.domain.usecase.LanguageUseCase
import com.example.alldoccompose.domain.usecase.SplashStatusUseCase
import com.example.alldoccompose.domain.usecase.StorageApkFilesUseCase
import com.example.alldoccompose.domain.usecase.TempFilesUseCase
import com.example.alldoccompose.domain.usecase.ThemeUseCase
import com.example.alldoccompose.domain.usecase.WhatsAppMediaUseCase
import org.koin.dsl.module


val useCaseModule = module {
    factory { AllDocumentsUseCase(get()) }
    factory { SplashStatusUseCase(get()) }
    factory { LanguageUseCase(get()) }
    factory { ThemeUseCase(get()) }

    factory { GetBatteryInfoUseCase(get()) }
    factory { GetDailyUsageUseCase(get()) }
    factory { GetCalendarEventsUseCase(get()) }
    factory { DeleteCalendarEventsUseCase(get()) }
    factory { OptimizeBatteryStepsUseCase(get()) }

    factory { JunkResidualFilesUseCase(get()) }
    factory { TempFilesUseCase(get()) }
    factory { CacheFilesUseCase(get()) }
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

    // Fix My Phone owns no scanner of its own: it composes the readings these already expose.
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