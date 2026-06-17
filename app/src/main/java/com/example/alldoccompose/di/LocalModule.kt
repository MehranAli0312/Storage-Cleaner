package com.example.alldoccompose.di

import android.content.Context
import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.data.local.AppsDataSource
import com.example.alldoccompose.data.receiver.BatteryReceiverManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


private fun provideDataStore(context: Context): AppDataStore {
    return AppDataStore(context)
}


val localModule = module {
    single { provideDataStore(get()) }

    single { AppsDataSource(androidContext()) }

    single {
        BatteryReceiverManager(
            androidContext()
        )
    }

}