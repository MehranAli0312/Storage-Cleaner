package com.example.alldoccompose.di

import com.example.alldoccompose.ui.vm.AllDocumentViewModel
import com.example.alldoccompose.ui.vm.AiCleanerViewModel
import com.example.alldoccompose.ui.vm.AppsViewModel
import com.example.alldoccompose.ui.vm.AppActivityViewModel
import com.example.alldoccompose.ui.vm.AppUsageDetailViewModel
import com.example.alldoccompose.ui.vm.AppUsageViewModel
import com.example.alldoccompose.ui.vm.DataUsageViewModel
import com.example.alldoccompose.ui.vm.DeviceInfoViewModel
import com.example.alldoccompose.ui.vm.BatteryUsageViewModel
import com.example.alldoccompose.ui.vm.CalendarCleanerViewModel
import com.example.alldoccompose.ui.vm.BatteryViewModel
import com.example.alldoccompose.ui.vm.DuplicateAudioViewModel
import com.example.alldoccompose.ui.vm.DuplicateFileViewModel
import com.example.alldoccompose.ui.vm.AllVideosViewModel
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.SortByAiViewModel
import com.example.alldoccompose.ui.vm.ScreenshotPhotosViewModel
import com.example.alldoccompose.ui.vm.SimilarPhotoViewModel
import com.example.alldoccompose.ui.vm.TrashPhotosViewModel
import com.example.alldoccompose.ui.vm.DuplicateVideoViewModel
import com.example.alldoccompose.ui.vm.FixMyPhoneViewModel
import com.example.alldoccompose.ui.vm.contact.ContactBackupDetailViewModel
import com.example.alldoccompose.ui.vm.contact.ContactBackupsViewModel
import com.example.alldoccompose.ui.vm.contact.AllContactsViewModel
import com.example.alldoccompose.ui.vm.contact.ContactsHubViewModel
import com.example.alldoccompose.ui.vm.contact.DuplicateContactEmailsViewModel
import com.example.alldoccompose.ui.vm.contact.DuplicateContactNamesViewModel
import com.example.alldoccompose.ui.vm.contact.DuplicateContactNumbersViewModel
import com.example.alldoccompose.ui.vm.contact.ContactsWithoutNameViewModel
import com.example.alldoccompose.ui.vm.contact.IncompleteContactNamesViewModel
import com.example.alldoccompose.ui.vm.contact.IncompleteContactNumbersViewModel
import com.example.alldoccompose.ui.vm.InternetSpeedTestViewModel
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.ui.vm.ProcessManagerViewModel
import com.example.alldoccompose.ui.vm.ProcessRunningAppsViewModel
import com.example.alldoccompose.ui.vm.VideoCompressViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.alldoccompose.ui.vm.WhatsAppMediaVM
import com.example.alldoccompose.upgrade.UpgradeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { AllDocumentViewModel(getAllDocumentsUseCase = get()) }
    viewModel { SplashViewModel(get()) }
    single { LanguageViewModel(get()) }
    single { ThemeViewModel(get()) }

    viewModel { WhatsAppMediaVM(whatsAppMediaUseCase = get()) }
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
        )
    }
    viewModel { SortByAiViewModel(sortByAiRepository = get()) }
    viewModel { SimilarPhotoViewModel(photoGroupScanRepository = get()) }
    viewModel { DuplicatePhotoViewModel(photoGroupScanRepository = get()) }
    viewModel { AllVideosViewModel(photoGroupScanRepository = get()) }
    viewModel { ScreenshotPhotosViewModel(photoGroupScanRepository = get()) }
    viewModel { TrashPhotosViewModel(photoGroupScanRepository = get()) }
    viewModel { DuplicateVideoViewModel(photoGroupScanRepository = get()) }
    viewModel { DuplicateAudioViewModel(getMediaFilesUseCase = get(), mediaLibraryVersionTracker = get()) }
    viewModel { DuplicateFileViewModel(getAllDocumentsUseCase = get(), mediaLibraryVersionTracker = get()) }
    viewModel { ContactsHubViewModel(getContactHubCountsUseCase = get()) }
    viewModel {
        DuplicateContactNamesViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        DuplicateContactNumbersViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        DuplicateContactEmailsViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        IncompleteContactNamesViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        IncompleteContactNumbersViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        ContactsWithoutNameViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
        )
    }
    viewModel {
        AllContactsViewModel(
            getContactFeatureUseCase = get(),
            deleteContactsUseCase = get(),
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
    viewModel { AppsViewModel(getAppsUseCase = get()) }
    viewModel { AppUsageViewModel(getAppUsageUseCase = get()) }
    viewModel { DataUsageViewModel(getDataUsageUseCase = get()) }
    viewModel { DeviceInfoViewModel(getDeviceInfoUseCase = get()) }
    viewModel { AppActivityViewModel(getAppUsageUseCase = get()) }
    viewModel { parameters ->
        AppUsageDetailViewModel(
            getAppUsageUseCase = get(),
            packageName = parameters.get(),
            metric = parameters.get(),
        )
    }
    viewModel { ProcessManagerViewModel(getAppsUseCase = get()) }
    viewModel { ProcessRunningAppsViewModel() }
    viewModel { FixMyPhoneViewModel(diagnoseFixMyPhoneUseCase = get()) }
    viewModel {
        AiCleanerViewModel(
            getMediaFilesUseCase = get(),
            storageApkFilesUseCase = get(),
            largeFilesUseCase = get(),
        )
    }
    viewModel {
        JunkCleanerViewModel(
            junkCleanerRepository = get(),
        )
    }

    viewModel { InternetSpeedTestViewModel(get(), get()) }
    viewModel { PhotoCompressViewModel(getMediaFilesUseCase = get()) }
    viewModel { VideoCompressViewModel(getMediaFilesUseCase = get()) }
    viewModel { UpgradeViewModel(purchaseHelper = get()) }

}
