package com.example.alldoccompose.di

import com.example.alldoccompose.data.repoImpl.ApkDataScannerRepoImpl
import com.example.alldoccompose.data.repoImpl.AppsRepositoryImpl
import com.example.alldoccompose.data.repoImpl.BatteryRepoImpl
import com.example.alldoccompose.data.repoImpl.InternalAppDataScannerRepoImpl
import com.example.alldoccompose.data.repoImpl.LanguageRepoImpl
import com.example.alldoccompose.data.repoImpl.MediaFilesRepositoryImpl
import com.example.alldoccompose.data.repoImpl.ResidualScannerRepoImpl
import com.example.alldoccompose.data.repoImpl.SplashStatusRepoImpl
import com.example.alldoccompose.data.repoImpl.ThemeRepoImpl
import com.example.alldoccompose.data.repoImpl.WhatsAppMediaRepositoryImpl
import com.example.alldoccompose.domain.repo.ApkDataScannerRepository
import com.example.alldoccompose.domain.repo.AppsRepository
import com.example.alldoccompose.domain.repo.BatteryRepository
import com.example.alldoccompose.domain.repo.InternalAppDataScannerRepository
import com.example.alldoccompose.domain.repo.LanguageRepository
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import com.example.alldoccompose.domain.repo.ResidualScannerRepository
import com.example.alldoccompose.domain.repo.SplashStatusRepository
import com.example.alldoccompose.domain.repo.ThemeRepository
import com.example.alldoccompose.domain.repo.WhatsAppMediaRepository
import org.koin.dsl.module


val repositoryModule = module {

    single<SplashStatusRepository> { SplashStatusRepoImpl(get()) }

    single<LanguageRepository> { LanguageRepoImpl(get()) }

    single<ThemeRepository> { ThemeRepoImpl(get()) }

    single<BatteryRepository> { BatteryRepoImpl(get(), get()) }

    single<ResidualScannerRepository> { ResidualScannerRepoImpl(get()) }

    single<InternalAppDataScannerRepository> { InternalAppDataScannerRepoImpl(get()) }

    single<ApkDataScannerRepository> { ApkDataScannerRepoImpl(get()) }

    single<MediaFilesRepository> { MediaFilesRepositoryImpl(get(), get(), get()) }

    single<AppsRepository> { AppsRepositoryImpl(get()) }

    single<WhatsAppMediaRepository> { WhatsAppMediaRepositoryImpl(get()) }
}

