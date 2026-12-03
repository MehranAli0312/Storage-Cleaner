package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupFileStore
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactBackupRestoreDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.local.ContactsLocalDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactBackupRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.contact.repo.ContactsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.local.KeyValueTextStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.AppsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.DeviceInfoRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.InternetSpeedRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.LanguageRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.MediaFilesRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.NetworkConnectivityRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.PhotoGroupScanRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.RateUsRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SortByAiRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.SplashStatusRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.ThemeRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.data.repoImpl.WhatsAppMediaRepositoryImpl
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactBackupRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.repo.ContactsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppsRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.InternetSpeedRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.LanguageRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.NetworkConnectivityRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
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

    single<SplashStatusRepository> { SplashStatusRepositoryImpl(get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }

    single<ThemeRepository> { ThemeRepositoryImpl(get()) }

    single<RateUsRepository> { RateUsRepositoryImpl(get()) }

    single<DeviceInfoRepository> {
        DeviceInfoRepositoryImpl(
            context = androidContext(),
            processorDataSource = get(),
        )
    }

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
