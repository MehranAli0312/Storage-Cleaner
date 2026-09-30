package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllDocumentViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppActivityViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppUsageDetailViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CalendarCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CleanerProcessingViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateAudioViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateFileViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllVideosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.FixMyPhoneViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessManagerViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SortByAiViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BlurPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenRecordingsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenshotPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.TrashPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactBackupDetailViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactBackupsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.AllContactsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactsHubViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactEmailsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactNamesViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactNumbersViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactsWithoutNameViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.IncompleteContactNamesViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.IncompleteContactNumbersViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.InternetSpeedTestViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.LanguageViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SplashViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.NotificationConsentViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.RateUsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ThemeViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.WhatsAppMediaVM
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel {
        AllDocumentViewModel(
            getAllDocumentsUseCase = get(),
            mediaLibraryVersionTracker = get(),
            deleteFilesUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel { SplashViewModel(get()) }
    single { LanguageViewModel(get()) }
    single { ThemeViewModel(get()) }
    single { RateUsViewModel(get()) }
    single { NotificationConsentViewModel(appDataStore = get(), scheduler = get(), poster = get()) }

    viewModel {
        WhatsAppMediaVM(
            whatsAppMediaUseCase = get(),
            deleteFilesUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        BatteryViewModel(
            getBatteryInfoUseCase = get(),
            optimizeBatteryStepsUseCase = get(),
        )
    }
    viewModel { BatteryUsageViewModel(getDailyUsageUseCase = get()) }
    viewModel {
        CalendarCleanerViewModel(
            getCalendarEventsUseCase = get(),
            deleteCalendarEventsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel { SortByAiViewModel(sortByAiRepository = get(), cleanerSession = get()) }
    viewModel { SimilarPhotoViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { BlurPhotoViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { DuplicatePhotoViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { AllVideosViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { ScreenshotPhotosViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { ScreenRecordingsViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { TrashPhotosViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { DuplicateVideoViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { SimilarVideoViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel {
        DuplicateAudioViewModel(
            getMediaFilesUseCase = get(),
            mediaLibraryVersionTracker = get(),
            deleteFilesUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        DuplicateFileViewModel(
            getAllDocumentsUseCase = get(),
            mediaLibraryVersionTracker = get(),
            deleteFilesUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel { ContactsHubViewModel(getContactHubCountsUseCase = get()) }
    viewModel {
        DuplicateContactNamesViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        DuplicateContactNumbersViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        DuplicateContactEmailsViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        IncompleteContactNamesViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        IncompleteContactNumbersViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        ContactsWithoutNameViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        AllContactsViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel {
        ContactBackupsViewModel(
            listContactBackupsUseCase = get(),
            createContactBackupUseCase = get(),
            deleteContactBackupUseCase = get(),
        )
    }
    viewModel {
        ContactBackupDetailViewModel(
            getContactBackupDetailUseCase = get(),
            restoreContactBackupUseCase = get(),
        )
    }
    viewModel {
        AppsViewModel(
            getAppsUseCase = get(),
            packageChangeVersionTracker = get(),
        )
    }
    viewModel { DataUsageViewModel(getDataUsageUseCase = get()) }
    viewModel { parameters ->
        AppActivityViewModel(
            getAppUsageUseCase = get(),
            metric = parameters.get(),
        )
    }
    viewModel { parameters ->
        AppUsageDetailViewModel(
            getAppUsageUseCase = get(),
            packageName = parameters.get(),
            metric = parameters.get(),
        )
    }
    viewModel {
        ProcessManagerViewModel(
            getAppsUseCase = get(),
            preferencesUseCase = get(),
        )
    }
    viewModel { FixMyPhoneViewModel(diagnoseFixMyPhoneUseCase = get()) }
    viewModel {
        JunkCleanerViewModel(
            junkCleanerRepository = get(),
            getDeviceInfoUseCase = get(),
            cleanerSession = get(),
        )
    }
    viewModel { CleanerProcessingViewModel(cleanerSession = get()) }

    viewModel { InternetSpeedTestViewModel(get(), get()) }
    viewModel { PhotoCompressViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel { VideoCompressViewModel(photoGroupScanRepository = get(), cleanerSession = get()) }
    viewModel {
        ProViewModel(
            proPlanConfig = get(),
            billingManager = get(),
            remoteConfigStore = get(),
            proStatusRefresher = get(),
        )
    }

}
