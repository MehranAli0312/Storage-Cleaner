package com.example.alldoccompose.di

import com.example.alldoccompose.ui.vm.AppsViewModel
import com.example.alldoccompose.ui.vm.BatteryVM
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.ui.vm.MediaFilesVM
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SplashViewModel(get()) }
    single { LanguageViewModel(get()) }

    viewModel { BatteryVM(getBatteryInfoUseCase = get()) }
    viewModel { MediaFilesVM(getMediaFilesUseCase = get()) }
    viewModel { AppsViewModel(getAppsUseCase = get()) }
}
