package com.example.alldoccompose.di

import com.example.alldoccompose.ui.vm.AllDocumentViewModel
import com.example.alldoccompose.ui.vm.AiCleanerViewModel
import com.example.alldoccompose.ui.vm.AppInternalStorageViewModel
import com.example.alldoccompose.ui.vm.AppsViewModel
import com.example.alldoccompose.ui.vm.BatteryViewModel
import com.example.alldoccompose.ui.vm.DuplicateAudioViewModel
import com.example.alldoccompose.ui.vm.DuplicateFileViewModel
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.DuplicateVideoViewModel
import com.example.alldoccompose.ui.vm.JunkResidualFilesViewModel
import com.example.alldoccompose.ui.vm.InternetSpeedGoViewModel
import com.example.alldoccompose.ui.vm.InternetSpeedTestViewModel
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.MediaFilesViewModel
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.StorageApkFilesViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.alldoccompose.ui.vm.WhatsAppMediaVM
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
    viewModel { MediaFilesViewModel(getMediaFilesUseCase = get()) }
    viewModel { DuplicatePhotoViewModel(getMediaFilesUseCase = get()) }
    viewModel { DuplicateVideoViewModel(getMediaFilesUseCase = get()) }
    viewModel { DuplicateAudioViewModel(getMediaFilesUseCase = get()) }
    viewModel { DuplicateFileViewModel(getAllDocumentsUseCase = get()) }
    viewModel { AppsViewModel(getAppsUseCase = get()) }
    viewModel { JunkResidualFilesViewModel(get()) }
    viewModel { AppInternalStorageViewModel(get()) }
    viewModel { StorageApkFilesViewModel(get()) }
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

    viewModel { InternetSpeedGoViewModel(get()) }
    viewModel { InternetSpeedTestViewModel(get(), get()) }

}
