plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.plugin)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.perf)
    alias(libs.plugins.crashlytics)
}

// AdMob and Play identifiers, all in one place. Debug builds always use Google's public test ads.
// The three release values come from the AdMob console; an empty one turns that ad off.
val admobAppId = "ca-app-pub-8148037787730261~9238040231"
val admobRewardedId = "ca-app-pub-8148037787730261/4742527809"
val admobInterstitialId = "ca-app-pub-8148037787730261/3780799929"
// Full-screen ads between lessons; AdPolicy limits how often one appears.
val interstitialAdsInRelease = true
// RevenueCat public SDK keys (subscriptions). The server holds the same key in functions/src/logic/revenuecat.ts.
// Debug uses the Test Store. Release needs the Google Play key (goog_...): the SDK crashes a release build
// that is configured with a test key, so while this is empty the release build offers no subscription.
val revenueCatTestKey = "test_bBstphlgAYSaqQWUKCoWATWsyhE"
val revenueCatPlayKey = ""

val testAdmobAppId = "ca-app-pub-3940256099942544~3347511713"
val testRewardedId = "ca-app-pub-3940256099942544/5224354917"
val testInterstitialId = "ca-app-pub-3940256099942544/1033173712"

android {
    // Lists the app's languages in the system's per-app language setting (Android 13+).
    androidResources {
        generateLocaleConfig = true
    }
    // Every language ships in every install, so the in-app choice works.
    bundle {
        language {
            enableSplit = false
        }
    }
    namespace = "com.mea.vocabquiz"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mea.vocabquiz"
        minSdk = 29
        targetSdk = 36
        versionCode = 5
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = testAdmobAppId
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$testRewardedId\"")
            buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatTestKey\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$testInterstitialId\"")
            buildConfigField("boolean", "INTERSTITIAL_ADS", "true")
        }
        release {
            // The ads SDK refuses to start without an app id, so an unset one falls back to the test id.
            manifestPlaceholders["admobAppId"] = admobAppId.ifEmpty { testAdmobAppId }
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
            buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatPlayKey\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobInterstitialId\"")
            buildConfigField("boolean", "INTERSTITIAL_ADS", "$interstitialAdsInRelease")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewModel)

    // Testing dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso)

    // Hilt for dependency injection
    implementation(libs.hilt.android)
    implementation(libs.androidx.datastore.core.android)
    implementation(libs.androidx.datastore.preferences)
    kapt(libs.hilt.compiler)

    implementation(libs.androidx.hilt.navigation.compose)

    // Money: ads with their consent form, and subscriptions
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)
    implementation(libs.revenuecat)
    implementation(libs.revenuecat.ui)

    implementation(project(":core-data"))
    implementation(project(":core-network"))
    implementation(project(":core-ui"))
    implementation(project(":feature-auth"))
    implementation(project(":feature-splash"))
    implementation(project(":feature-main"))
    implementation(project(":feature-quiz"))
    implementation(project(":feature-flashcards"))

}