package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.notification.daily.CheapSignalCollector
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.CleanerNotificationPoster
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.HeavySignalCollector
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPlanner
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationScheduler
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationSlotCalculator
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val notificationModule = module {

    single { NotificationStateStore(androidContext()) }
    single { NotificationSlotCalculator(androidContext()) }
    single { CleanerNotificationPoster(androidContext(), get()) }

    single {
        CheapSignalCollector(
            context = androidContext(),
            getDeviceInfoUseCase = get(),
            getDataUsageUseCase = get(),
            getAppsUseCase = get(),
            notificationCountStore = get(),
        )
    }

    single {
        HeavySignalCollector(
            context = androidContext(),
            storageApkFilesUseCase = get(),
            junkResidualFilesUseCase = get(),
            appInternalStorageUseCase = get(),
            tempFilesUseCase = get(),
            thumbnailFilesUseCase = get(),
            cacheFilesUseCase = get(),
            emptyFoldersUseCase = get(),
            getMediaFilesUseCase = get(),
            whatsAppMediaUseCase = get(),
        )
    }

    single {
        NotificationPlanner(
            context = androidContext(),
            stateStore = get(),
            cheapSignalCollector = get(),
            slotCalculator = get(),
        )
    }

    single {
        NotificationScheduler(
            context = androidContext(),
            appDataStore = get(),
            stateStore = get(),
            slotCalculator = get(),
            poster = get(),
        )
    }
}
