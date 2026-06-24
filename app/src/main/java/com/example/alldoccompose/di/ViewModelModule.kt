package com.example.alldoccompose.di

import com.example.alldoccompose.ui.vm.ApkDataScannerVM
import com.example.alldoccompose.ui.vm.AppsViewModel
import com.example.alldoccompose.ui.vm.BatteryVM
import com.example.alldoccompose.ui.vm.InternalAppDataScannerVM
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.MediaFilesVM
import com.example.alldoccompose.ui.vm.ResidualScannerVM
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.alldoccompose.ui.vm.WhatsAppMediaVM
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SplashViewModel(get()) }
    single { LanguageViewModel(get()) }
    single { ThemeViewModel(get()) }

    viewModel { BatteryVM(getBatteryInfoUseCase = get()) }
    viewModel { MediaFilesVM(getMediaFilesUseCase = get()) }
    viewModel { WhatsAppMediaVM(whatsAppMediaUseCase = get()) }
    viewModel { AppsViewModel(getAppsUseCase = get()) }
    viewModel { ResidualScannerVM(get()) }
    viewModel { InternalAppDataScannerVM(get()) }
    viewModel { ApkDataScannerVM(get()) }

}
