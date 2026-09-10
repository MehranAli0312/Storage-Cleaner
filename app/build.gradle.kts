plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.gms.services)
    alias(libs.plugins.crashlytic)
}

android {
    namespace = "com.phone.cleaner.junk.remover.storage.boost"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.phone.cleaner.junk.remover.storage.boost.test"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            /*
             * The AdMob application id. `:ads` points its manifest meta-data at
             * @string/admob_app_id and AdsConfig reads the same resource, so this one value
             * configures both and they cannot drift apart.
             *
             * Debug is pinned to Google's official test app id.
             */
            resValue("string", "admob_app_id", "ca-app-pub-3940256099942544~3347511713")
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            /*
             * ============================ ACTION REQUIRED ============================
             * Replace this placeholder with the AdMob application id for this app from the
             * AdMob console. It is left obviously unfilled rather than defaulted to anything
             * that would work, because a real-looking id here would ship silently.
             *
             * Until it is replaced the SDK simply fails to initialise in release and no ad is
             * requested - which is also what the empty release ad units in ads/build.gradle.kts
             * already guarantee. Both must be filled before ads can serve in release.
             * =========================================================================
             */
            resValue("string", "admob_app_id", "ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        resValues = true
    }
    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    api(project(":common"))
    api(project(":ads"))
    api(project(":billing"))

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.material)


    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //  # koin di
    implementation(libs.koin)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    //    #compose navigation
    implementation(libs.androidx.navigation)

    //   # data store
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.core)

    //   #shimmer
    implementation(libs.shimmer.compose)
    implementation(libs.androidx.lottie)

    // # Glance App Widgets
    implementation(libs.glance.appwidget)
    implementation(libs.glance.material3)

    // # WorkManager — the daily notification planner reschedules itself through it
    implementation(libs.work.runtime.ktx)

    // # Coil image loading
    implementation(libs.coil.compose)
    implementation(libs.coil.video)

    implementation(libs.okhttp)

    //  # Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config)

    // # Remote Config carries its ad settings as one JSON string; this parses it.
    implementation(libs.gson)


    implementation(libs.compose.beforeafter)

    // Media3
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.transformer)
    implementation(libs.androidx.media3.effect)

    implementation(libs.play.services.mlkit.image.labeling)

}