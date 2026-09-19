package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupFileStore
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupRestoreDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactsLocalDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactBackupRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AllDocumentRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppInternalStorageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DataUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DeviceInfoRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BatteryRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BatteryUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.CalendarRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppCacheRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BrowserDataRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.CacheFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.CleanJunkFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.EmptyFoldersRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.JunkCleanerRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SortByAiRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.PhotoGroupScanRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ProcessManagerPreferencesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.JunkResidualFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.LargeFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.InternetSpeedRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.NetworkConnectivityRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.LanguageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.MediaFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SplashStatusRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.StorageApkFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.TempFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ThumbnailFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ThemeRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppCacheRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BrowserDataRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CacheFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.EmptyFoldersRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppInternalStorageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DataUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.WhatsAppMediaRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CalendarRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SortByAiRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ProcessManagerPreferencesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkResidualFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.InternetSpeedRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LargeFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.NetworkConnectivityRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LanguageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SplashStatusRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.StorageApkFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.TempFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThumbnailFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThemeRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.WhatsAppMediaRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val repositoryModule = module {

    single<AllDocumentRepository> { AllDocumentRepositoryImpl(get()) }

    single<SplashStatusRepository> { SplashStatusRepositoryImpl(get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }

    single<ThemeRepository> { ThemeRepositoryImpl(get()) }

    single<ProcessManagerPreferencesRepository> { ProcessManagerPreferencesRepositoryImpl(get()) }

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
            processorDataSource = get(),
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
            thumbnailFilesUseCase = get(),
            cacheFilesUseCase = get(),
            appCacheUseCase = get(),
            browserDataUseCase = get(),
            emptyFoldersUseCase = get(),
            cleanSelectedJunkUseCase = get(),
            appContext = androidContext(),
        )
    }

    single<TempFilesRepository> { TempFilesRepositoryImpl(get()) }

    single<ThumbnailFilesRepository> { ThumbnailFilesRepositoryImpl(get()) }

    single<CacheFilesRepository> { CacheFilesRepositoryImpl(get()) }

    single<AppCacheRepository> { AppCacheRepositoryImpl(get(), get()) }

    single<BrowserDataRepository> { BrowserDataRepositoryImpl(get(), get()) }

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

