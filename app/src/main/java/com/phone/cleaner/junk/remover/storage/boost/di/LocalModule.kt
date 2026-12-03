package com.phone.cleaner.junk.remover.storage.boost.di

import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.KeyValueTextStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.BlurImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarVideoScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.PhotoGroupSummaryStore
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.ProcessorDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.MlKitImageLabeler
import com.phone.cleaner.junk.remover.storage.boost.data.local.ImageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.InstalledAppsScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.PackageChangeVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.TrashMediaScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.VideoDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia.WhatsAppMediaDataSourceImpl
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppRemoteDataStore
import com.phone.cleaner.junk.remover.storage.boost.premium.ProStatusStore
import com.phone.cleaner.junk.remover.storage.boost.premium.ProStatusRefresher
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppRemoteConfigStore
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.pdfutility.billing.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localModule = module {
    single { androidContext().contentResolver }
    single { AppRemoteDataStore(androidContext()) }
    single { AppRemoteConfigStore(get()) }
    single { AppFirebaseRemote(get()) }
    single { ProStatusStore() }
    single { ProStatusRefresher(get(), get(), get()) }
    single {
        BillingManager(androidContext())
            .setSubscriptions(ProPlan.subscriptionProductIds)
    }

    single { AppDataStore(get()) }
    single {
        SimilarImageScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.PERCEPTUAL_HASHES_FILE),
        )
    }
    single {
        SimilarVideoScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.VIDEO_FINGERPRINTS_FILE),
        )
    }
    single {
        BlurImageScanner(
            KeyValueTextStore(androidContext(), KeyValueTextStore.SHARPNESS_SCORES_FILE),
        )
    }
    single { PhotoGroupSummaryStore(androidContext()) }
    single { AppPermissionManager(androidContext()) }

    single { MlKitImageLabeler(androidContext()) }
    single { InstalledAppsScanner(get()) }
    single { PackageChangeVersionTracker(androidContext()) }
    single { ImageDataSource() }
    single { TrashMediaScanner(androidContext()) }
    single { VideoDataSource() }
    single { AudioDataSource() }

    single { NetworkConnectivityChecker(androidContext()) }

    single { ProcessorDataSource() }

    single<WhatsAppMediaDataSource> { WhatsAppMediaDataSourceImpl(get()) }
}
