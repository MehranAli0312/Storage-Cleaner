package com.example.alldoccompose.di

import com.example.alldoccompose.domain.repo.LanguageRepository
import com.example.alldoccompose.domain.repo.SplashStatusRepository
import com.example.alldoccompose.domain.usecase.GetAppsUseCase
import com.example.alldoccompose.domain.usecase.GetBatteryInfoUseCase
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.domain.usecase.LanguageUseCase
import com.example.alldoccompose.domain.usecase.SplashStatusUseCase
import org.koin.dsl.module


private fun provideGetOnBoardUseCase(splashStatusRepository: SplashStatusRepository): SplashStatusUseCase {
    return SplashStatusUseCase(splashStatusRepository)
}

private fun provideLanguageUseCase(languageRepository: LanguageRepository): LanguageUseCase {
    return LanguageUseCase(languageRepository)
}

val useCaseModule = module {
    factory { provideGetOnBoardUseCase(get()) }
    factory { provideLanguageUseCase(get()) }

    factory {
        GetBatteryInfoUseCase(
            get()
        )
    }

    factory {
        GetMediaFilesUseCase(
            get()
        )
    }

    factory {
        GetAppsUseCase(
            repository = get()
        )
    }
}