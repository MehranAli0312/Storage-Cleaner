package com.example.alldoccompose.di

import com.example.alldoccompose.domain.usecase.ApkDataScannerUseCase
import com.example.alldoccompose.domain.usecase.GetAppsUseCase
import com.example.alldoccompose.domain.usecase.GetBatteryInfoUseCase
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.domain.usecase.LanguageUseCase
import com.example.alldoccompose.domain.usecase.InternalAppDataScannerUseCase
import com.example.alldoccompose.domain.usecase.ResidualScannerUseCase
import com.example.alldoccompose.domain.usecase.SplashStatusUseCase
import com.example.alldoccompose.domain.usecase.ThemeUseCase
import org.koin.dsl.module


val useCaseModule = module {
    factory { SplashStatusUseCase(get()) }
    factory { LanguageUseCase(get()) }
    factory { ThemeUseCase(get()) }

    factory { GetBatteryInfoUseCase(get()) }

    factory { ResidualScannerUseCase(get()) }
    factory { InternalAppDataScannerUseCase(get()) }
    factory { ApkDataScannerUseCase(get()) }
    factory { GetMediaFilesUseCase(get()) }

    factory { GetAppsUseCase(repository = get()) }
}