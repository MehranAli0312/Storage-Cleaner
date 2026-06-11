package com.example.alldoccompose.di

import android.content.Context
import com.example.alldoccompose.data.local.AppDataStore
import org.koin.dsl.module


private fun provideDataStore(context: Context): AppDataStore {
    return AppDataStore(context)
}


val localModule = module {
    single { provideDataStore(get()) }
}