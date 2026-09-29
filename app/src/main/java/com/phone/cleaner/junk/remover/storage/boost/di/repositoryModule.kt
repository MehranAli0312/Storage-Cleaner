package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupFileStore
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupRestoreDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactsLocalDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactBackupRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.local.KeyValueTextStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AllDocumentRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppCacheRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BatteryRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BatteryUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.BrowserDataRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.CalendarRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.CleanJunkFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DataUsageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DeviceFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DeviceInfoRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.InternetSpeedRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.JunkCleanerRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.JunkTreeRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.LanguageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.MediaFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.NetworkConnectivityRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.PhotoGroupScanRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ProcessManagerPreferencesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.RateUsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SortByAiRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SplashStatusRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ThemeRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.WhatsAppMediaRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppCacheRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BrowserDataRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CalendarRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.CleanJunkFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DataUsageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.InternetSpeedRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkTreeRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LanguageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.NetworkConnectivityRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ProcessManagerPreferencesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.RateUsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SortByAiRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SplashStatusRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThemeRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.WhatsAppMediaRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val repositoryModule = module {

    single { CleanerSession() }

    single<DeviceFilesRepository> {
        DeviceFilesRepositoryImpl(
            contentResolver = get(),
            deviceFilesDataSource = get(),
            mediaLibraryVersionTracker = get(),
        )
    }

    single<AllDocumentRepository> { AllDocumentRepositoryImpl(get()) }

    single<SplashStatusRepository> { SplashStatusRepositoryImpl(get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }

    single<ThemeRepository> { ThemeRepositoryImpl(get()) }

    single<RateUsRepository> { RateUsRepositoryImpl(get()) }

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
            appsRepository = get(),
        )
    }

    single<DeviceInfoRepository> {
        DeviceInfoRepositoryImpl(
            context = androidContext(),
            processorDataSource = get(),
            displaySpecsDataSource = get(),
            networkSpecsDataSource = get(),
            batteryReceiverManager = get(),
        )
    }

    single<JunkCleanerRepository> {
        JunkCleanerRepositoryImpl(
            junkTreeScanUseCase = get(),
            appCacheUseCase = get(),
            browserDataUseCase = get(),
            cleanSelectedJunkUseCase = get(),
            appContext = androidContext(),
        )
    }

    single<AppCacheRepository> { AppCacheRepositoryImpl(get(), get()) }

    single<BrowserDataRepository> { BrowserDataRepositoryImpl(get(), get()) }

    single<CleanJunkFilesRepository> { CleanJunkFilesRepositoryImpl(get()) }

    single<JunkTreeRepository> { JunkTreeRepositoryImpl(get()) }

    single<MediaFilesRepository> {
        MediaFilesRepositoryImpl(get(), get(), get(), get(), get(), get(), get(), get(), get())
    }

    single { MediaLibraryVersionTracker(androidContext()) }
    single<PhotoGroupScanRepository> { PhotoGroupScanRepositoryImpl(get(), get(), get(), get()) }

    single<SortByAiRepository> {
        SortByAiRepositoryImpl(
            getMediaFilesUseCase = get(),
            mlKitImageLabeler = get(),
            imageLabelStore = KeyValueTextStore(
                androidContext(),
                KeyValueTextStore.IMAGE_LABELS_FILE,
            ),
            mediaLibraryVersionTracker = get(),
            deleteFilesUseCase = get(),
        )
    }

    single<AppsRepository> {
        AppsRepositoryImpl(
            installedAppsScanner = get(),
            packageChangeVersionTracker = get(),
        )
    }

    single<WhatsAppMediaRepository> {
        WhatsAppMediaRepositoryImpl(
            whatsAppMediaDataSource = get(),
            mediaLibraryVersionTracker = get(),
        )
    }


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

