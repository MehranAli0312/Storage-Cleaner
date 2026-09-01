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

/**
 * The daily notification system's own graph.
 *
 * It is a separate module because the workers resolve from it directly rather than through
 * a screen: WorkManager builds them, not Compose, and keeping the wiring in one place makes
 * it obvious what a background run is allowed to reach for.
 *
 * Note what is *not* here: `JunkCleanerRepository` and `PhotoGroupScanRepository`. Both
 * start a scan the moment Koin builds them and hold UI state, so a worker resolving one
 * would kick off a screen's worth of work in the background. The heavy collector takes the
 * underlying use cases instead and runs them on its own terms.
 */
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
