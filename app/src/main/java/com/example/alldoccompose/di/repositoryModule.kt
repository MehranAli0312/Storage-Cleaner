package com.example.alldoccompose.di

import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.repoImpl.AppsRepositoryImpl
import com.example.alldoccompose.data.repoImpl.BatteryRepositoryImpl
import com.example.alldoccompose.data.repoImpl.LanguageRepositoryImpl
import com.example.alldoccompose.data.repoImpl.SplashStatusRepoImpl
import com.example.alldoccompose.data.repoImpl.VideoMediaRepositoryImpl
import com.example.alldoccompose.domain.repo.AppsRepository
import com.example.alldoccompose.domain.repo.BatteryRepository
import com.example.alldoccompose.domain.repo.LanguageRepository
import com.example.alldoccompose.domain.repo.SplashStatusRepository
import com.example.alldoccompose.domain.repo.VideoMediaRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


private fun provideGetOnBoardRepository(
    appDataStore: AppDataStore
): SplashStatusRepository {
    return SplashStatusRepoImpl(appDataStore)
}

private fun provideLanguageRepository(
    appDataStore: AppDataStore
): LanguageRepository {
    return LanguageRepositoryImpl(appDataStore)
}


val repositoryModule = module {
    single { provideGetOnBoardRepository(get()) }
    single { provideLanguageRepository(get()) }

    single<BatteryRepository> {
        BatteryRepositoryImpl(
            context = androidContext(),
            receiverManager = get()
        )
    }

    single<VideoMediaRepository> {
        VideoMediaRepositoryImpl(
            context = androidContext()
        )
    }

    single<AppsRepository> {
        AppsRepositoryImpl(
            appsDataSource = get()
        )
    }
}

