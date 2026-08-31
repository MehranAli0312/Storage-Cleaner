package com.example.alldoccompose.di

import com.example.alldoccompose.data.contact.local.ContactBackupFileStore
import com.example.alldoccompose.data.contact.local.ContactBackupRestoreDataSource
import com.example.alldoccompose.data.contact.local.ContactsLocalDataSource
import com.example.alldoccompose.data.contact.repo.ContactBackupRepositoryImpl
import com.example.alldoccompose.data.contact.repo.ContactsRepositoryImpl
import com.example.alldoccompose.data.repoImpl.AllDocumentRepositoryImpl
import com.example.alldoccompose.data.repoImpl.AppInternalStorageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.AppsRepositoryImpl
import com.example.alldoccompose.data.repoImpl.AppUsageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.DataUsageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.DeviceInfoRepositoryImpl
import com.example.alldoccompose.data.repoImpl.BatteryRepositoryImpl
import com.example.alldoccompose.data.repoImpl.BatteryUsageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.CalendarRepositoryImpl
import com.example.alldoccompose.data.repoImpl.CacheFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.CleanJunkFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.EmptyFoldersRepositoryImpl
import com.example.alldoccompose.data.repoImpl.JunkCleanerRepositoryImpl
import com.example.alldoccompose.data.repoImpl.SortByAiRepositoryImpl
import com.example.alldoccompose.data.local.MediaLibraryVersionTracker
import com.example.alldoccompose.data.repoImpl.PhotoGroupScanRepositoryImpl
import com.example.alldoccompose.data.repoImpl.JunkResidualFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.LargeFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.InternetSpeedRepositoryImpl
import com.example.alldoccompose.data.repoImpl.NetworkConnectivityRepositoryImpl
import com.example.alldoccompose.data.repoImpl.LanguageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.MediaFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.SplashStatusRepositoryImpl
import com.example.alldoccompose.data.repoImpl.StorageApkFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.TempFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.ThemeRepositoryImpl
import com.example.alldoccompose.domain.contact.repo.ContactBackupRepository
import com.example.alldoccompose.domain.contact.repo.ContactsRepository
import com.example.alldoccompose.domain.repo.AllDocumentRepository
import com.example.alldoccompose.domain.repo.CacheFilesRepository
import com.example.alldoccompose.domain.repo.CleanJunkFilesRepository
import com.example.alldoccompose.domain.repo.EmptyFoldersRepository
import com.example.alldoccompose.domain.repo.AppInternalStorageRepository
import com.example.alldoccompose.domain.repo.AppsRepository
import com.example.alldoccompose.domain.repo.AppUsageRepository
import com.example.alldoccompose.domain.repo.DataUsageRepository
import com.example.alldoccompose.domain.repo.DeviceInfoRepository
import com.example.alldoccompose.data.repoImpl.WhatsAppMediaRepositoryImpl
import com.example.alldoccompose.domain.repo.BatteryRepository
import com.example.alldoccompose.domain.repo.BatteryUsageRepository
import com.example.alldoccompose.domain.repo.CalendarRepository
import com.example.alldoccompose.domain.repo.JunkCleanerRepository
import com.example.alldoccompose.domain.repo.SortByAiRepository
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository
import com.example.alldoccompose.domain.repo.JunkResidualFilesRepository
import com.example.alldoccompose.domain.repo.InternetSpeedRepository
import com.example.alldoccompose.domain.repo.LargeFilesRepository
import com.example.alldoccompose.domain.repo.NetworkConnectivityRepository
import com.example.alldoccompose.domain.repo.LanguageRepository
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import com.example.alldoccompose.domain.repo.SplashStatusRepository
import com.example.alldoccompose.domain.repo.StorageApkFilesRepository
import com.example.alldoccompose.domain.repo.TempFilesRepository
import com.example.alldoccompose.domain.repo.ThemeRepository
import com.example.alldoccompose.domain.repo.WhatsAppMediaRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val repositoryModule = module {

    single<AllDocumentRepository> { AllDocumentRepositoryImpl(get()) }

    single<SplashStatusRepository> { SplashStatusRepositoryImpl(get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }

    single<ThemeRepository> { ThemeRepositoryImpl(get()) }

    single<BatteryRepository> { BatteryRepositoryImpl(get(), get()) }

    single<BatteryUsageRepository> { BatteryUsageRepositoryImpl(get(), get()) }

    single<CalendarRepository> { CalendarRepositoryImpl(get(), get()) }

    single<AppUsageRepository> {
        AppUsageRepositoryImpl(
            context = androidContext(),
            appUsageDataSource = get(),
        )
    }

    single<DataUsageRepository> {
        DataUsageRepositoryImpl(
            context = androidContext(),
            networkUsageDataSource = get(),
            installedAppsScanner = get(),
        )
    }

    single<DeviceInfoRepository> {
        DeviceInfoRepositoryImpl(
            deviceSpecsDataSource = get(),
            processorDataSource = get(),
            cameraSpecsDataSource = get(),
            displaySpecsDataSource = get(),
            networkSpecsDataSource = get(),
            batteryReceiverManager = get(),
        )
    }

    single<JunkResidualFilesRepository> { JunkResidualFilesRepositoryImpl(get()) }

    single<JunkCleanerRepository> {
        JunkCleanerRepositoryImpl(
            storageApkFilesUseCase = get(),
            junkResidualFilesUseCase = get(),
            appInternalStorageUseCase = get(),
            tempFilesUseCase = get(),
            cacheFilesUseCase = get(),
            emptyFoldersUseCase = get(),
            cleanSelectedJunkUseCase = get(),
            appContext = androidContext(),
        )
    }

    single<TempFilesRepository> { TempFilesRepositoryImpl(get()) }

    single<CacheFilesRepository> { CacheFilesRepositoryImpl(get()) }

    single<EmptyFoldersRepository> { EmptyFoldersRepositoryImpl(get()) }

    single<CleanJunkFilesRepository> { CleanJunkFilesRepositoryImpl(get()) }

    single<AppInternalStorageRepository> { AppInternalStorageRepositoryImpl(get()) }

    single<StorageApkFilesRepository> { StorageApkFilesRepositoryImpl(get()) }

    single<MediaFilesRepository> { MediaFilesRepositoryImpl(get(), get(), get(), get(), get()) }

    single { MediaLibraryVersionTracker(androidContext()) }
    single<PhotoGroupScanRepository> { PhotoGroupScanRepositoryImpl(get(), get(), get()) }

    single<SortByAiRepository> {
        SortByAiRepositoryImpl(
            getMediaFilesUseCase = get(),
            mlKitImageLabeler = get(),
        )
    }

    single<AppsRepository> { AppsRepositoryImpl(get()) }

    single<WhatsAppMediaRepository> { WhatsAppMediaRepositoryImpl(get()) }

    single<LargeFilesRepository> { LargeFilesRepositoryImpl(get(), get()) }

    single<NetworkConnectivityRepository> { NetworkConnectivityRepositoryImpl(get()) }
    single<InternetSpeedRepository> { InternetSpeedRepositoryImpl() }

    single { ContactsLocalDataSource(androidContext()) }
    single { ContactBackupFileStore(androidContext()) }
    single { ContactBackupRestoreDataSource(androidContext()) }
    single<ContactsRepository> { ContactsRepositoryImpl(get()) }
    single<ContactBackupRepository> {
        ContactBackupRepositoryImpl(
            contactsLocalDataSource = get(),
            backupFileStore = get(),
            backupRestoreDataSource = get(),
        )
    }
}

