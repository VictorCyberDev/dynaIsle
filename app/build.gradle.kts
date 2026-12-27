plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.dynaisle.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dynaisle.app"
        // Android 12+ (API 31): display cutout / WindowInsets APIs this app depends on
        // are inconsistent or absent below this floor. See docs/DECISIONS.md.
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-dev"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Phase 8 "Release configuration" (directive §16/§19). Reads a real release keystore's
    // details from gradle.properties / environment variables — never hardcoded, and never
    // committed (see docs/engineering/release-signing-guide.md for why this project generates no
    // actual keystore itself and what Victor needs to do to create one). Falls back to the
    // debug keystore when those properties are absent (e.g. this CI pipeline, which never
    // provides them) so `:app:assembleRelease` doesn't require secrets just to exist structurally
    // — a release built with the debug key is still clearly identifiable as unsigned-for-
    // distribution and is never what gets uploaded to Play.
    val hasReleaseSigningConfig = project.hasProperty("DYNAISLE_RELEASE_STORE_FILE")
    signingConfigs {
        if (hasReleaseSigningConfig) {
            create("release") {
                storeFile = file(project.property("DYNAISLE_RELEASE_STORE_FILE") as String)
                storePassword = project.property("DYNAISLE_RELEASE_STORE_PASSWORD") as String
                keyAlias = project.property("DYNAISLE_RELEASE_KEY_ALIAS") as String
                keyPassword = project.property("DYNAISLE_RELEASE_KEY_PASSWORD") as String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false // enable once ProGuard/R8 rules are device-verified — see proguard-rules.pro
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasReleaseSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    // OverlayLifecycleOwner/IslandCoordinatorService need these for a raw WindowManager-hosted
    // ComposeView (no Activity/Fragment providing them, unlike MainActivity's own ComposeView).
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.savedstate:savedstate-ktx:1.2.1")
    implementation("androidx.compose.animation:animation")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    // Robolectric: lets adapters that touch real Android framework classes (BroadcastReceiver,
    // Context) be unit-tested on the JVM, without a device/emulator — directly addresses the
    // "runtime behavior is NOT verified" gap flagged in docs/IMPLEMENTATION_TRACKER.md P2-6.
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
