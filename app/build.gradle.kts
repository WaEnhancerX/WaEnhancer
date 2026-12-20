import java.util.Properties
import java.io.FileInputStream
import java.security.KeyStore
import java.security.MessageDigest

import com.android.build.gradle.api.ApkVariantOutput

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.dagger.hilt.android)
}

 // Modified for Yamikaze
android {
    val lastV1VersionCode = 17113

    namespace = "com.waenhancer.app"
    compileSdk = 36
    
    defaultConfig {
        val configuredVersionCode =
            project.findProperty("VERSION_CODE")?.toString()?.toInt() ?: 20100

        applicationId = "com.yamikaze"
        minSdk = 24
        targetSdk = 36
        versionCode = configuredVersionCode
        versionName = project.findProperty("VERSION_NAME")?.toString() ?: "1.0.0"

        require(configuredVersionCode > lastV1VersionCode) {
            "VERSION_CODE must be greater than the latest v1 version code ($lastV1VersionCode) to support upgrades."
        }

        val devGh = project.findProperty("DEV_GH")?.toString()?.trim() ?: "yadavnikhil03"
        val gitSha = (project.findProperty("GIT_SHA")?.toString()
            ?: System.getenv("GITHUB_SHA") ?: "unknown").take(12)
        buildConfigField("String", "DEV_GH", "\"$devGh\"")
        buildConfigField("String", "GH_DEV", "\"$devGh\"")
        buildConfigField("String", "GIT_SHA", "\"$gitSha\"")
        buildConfigField("String", "MAPPING_ID", "\"${configuredVersionCode}-$gitSha\"")

        // waexdiag (root-hiding-tool diagnostic path/command constants, see
        // NativeDiagPaths) is the only native code still built and bundled directly in the
        // APK. On-device transcription (whisper.cpp/ggml) used to build here too, but is no
        // longer bundled: it is downloaded on demand (NativeLibsProvisioner), built manually
        // with scripts/build-transcription-libs.sh against
        // app/src/main/cpp/transcription/CMakeLists.txt.
    }

    signingConfigs {
        create("releaseConfig") {
            val keystorePropertiesFile = rootProject.file("local.properties")
            val keystoreProperties = Properties()
            if (keystorePropertiesFile.exists()) {
                keystoreProperties.load(FileInputStream(keystorePropertiesFile))
            }
            val androidStoreFile = (project.findProperty("androidStoreFile") as? String)
                ?: keystoreProperties.getProperty("androidStoreFile")
            val keyFile = androidStoreFile?.takeIf { it.isNotBlank() }?.let { rootProject.file(it) }?.takeIf { it.isFile }
            if (keyFile != null) {
                storeFile = keyFile
                storePassword = (project.findProperty("androidStorePassword") as? String)
                    ?: keystoreProperties.getProperty("androidStorePassword") ?: ""
                keyAlias = (project.findProperty("androidKeyAlias") as? String)
                    ?: keystoreProperties.getProperty("androidKeyAlias") ?: ""
                keyPassword = (project.findProperty("androidKeyPassword") as? String)
                    ?: keystoreProperties.getProperty("androidKeyPassword") ?: ""
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            // Debug APKs are distributed to testers, so run the same whole-program
            // shrinking/obfuscation pass as release. The mapping file remains under
            // app/build/outputs/mapping/debug for local crash retracing.
            // R8 only renames (obfuscates) classes/members when the variant's merged
            // manifest is non-debuggable; with the default isDebuggable = true it
            // still shrinks with isMinifyEnabled = true but silently skips renaming,
            // which left :licensing fully readable in debug APKs. Forcing
            // isDebuggable = false makes R8 run its real release-equivalent pass here
            // too.
            // NOTE: AGP derives BuildConfig.DEBUG from isDebuggable, so flipping it
            // also flips BuildConfig.DEBUG to false. Code that needs "is this WAEX's
            // debug variant" (update-channel asset switching, the JDWP developer
            // option, ...) must use BuildConfig.IS_DEBUG_VARIANT below instead, which
            // tracks the buildType identity, not manifest debuggability.
            isDebuggable = true
            isMinifyEnabled = false
            isShrinkResources = false
            buildConfigField("boolean", "IS_DEBUG_VARIANT", "true")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("boolean", "IS_DEBUG_VARIANT", "false")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val releaseSigning = signingConfigs.getByName("releaseConfig")
            signingConfig = if (releaseSigning.storeFile != null) releaseSigning else signingConfigs.getByName("debug")
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    buildFeatures {
        compose = true
        buildConfig = true
    }

    // AndroidX/Compose/Material libraries bundle their own string translations for ~70+
    // locales (e.g. accessibility labels). shrinkResources can't drop the ones we never
    // show, because the resource IS referenced from code, just not in a locale we ship
    // our own translation for. Restrict packaging to the locales app/src/main/res
    // actually has a values-<locale> folder for; anything else silently falls back to
    // the default (English) strings, which is what already happens for those languages.
    androidResources {
        localeFilters += setOf(
            "ar", "b+es+419", "de", "es", "fr", "hi", "in", "pt", "ru", "sl", "tr", "ur", "zh-rCN"
        )
    }

    ndkVersion = "27.0.12077973"
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // Xposed injects WAEX code into WhatsApp's process. DexSearchEngine loads
            // libdexkit.so through WAEX's absolute nativeLibraryDir path, so the .so
            // must be extracted instead of being mmap'd directly from the APK.
            useLegacyPackaging = true
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    applicationVariants.all {
        val variant = this
        variant.outputs.forEach {
            val output = it as? ApkVariantOutput
            if (output != null) {
                val suffix = if (variant.buildType.name == "debug") "_debug" else "_release"
                output.outputFileName = "Yamikaze-v${variant.versionName.substringBefore('+')}${suffix}.apk"
            }
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // Android/Compose standard dependencies
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    // Material 3 Expressive wavy progress indicators compatible with AGP 9.0.x and compileSdk 36
    implementation("androidx.compose.material3:material3:1.5.0-alpha18")
    implementation(libs.androidx.compose.icons.core)
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation(libs.androidx.compose.ui.tooling)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Navigation
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    
    // Serialization
    implementation(libs.kotlinx.serialization.json)

    // DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    // External dependencies needed on app classpath for Hilt annotation processing
    implementation(libs.retrofit.core)
    implementation(libs.okhttp.core)
    implementation(libs.markwon.core)
    implementation(libs.markwon.html)
    implementation(libs.room.runtime)

    // Xposed Framework & DexKit Hooking Engine
    compileOnly(libs.libxposed.legacy)
    implementation(libs.dexkit)

    // Open-source build: proprietary licensing submodule removed


    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.libxposed.legacy)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("dagger.hilt.android.internal.disableAndroidSuperclassValidation", "true")
    }
}
