package com.example.alldoccompose.di

import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.SplashViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SplashViewModel(get()) }
    single { LanguageViewModel(get()) }
}
