import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.kotlinComposeCompiler)
  alias(libs.plugins.kotlinSerialization)
  alias(libs.plugins.kotlinKsp)
  alias(libs.plugins.hilt)
}

val releaseSigningStoreFile = providers.environmentVariable("CLOUDVAULT_SIGNING_STORE_FILE").orNull
val releaseSigningStorePassword = providers.environmentVariable("CLOUDVAULT_SIGNING_STORE_PASSWORD").orNull
val releaseSigningKeyAlias = providers.environmentVariable("CLOUDVAULT_SIGNING_KEY_ALIAS").orNull
val releaseSigningKeyPassword = providers.environmentVariable("CLOUDVAULT_SIGNING_KEY_PASSWORD").orNull
val hasStableReleaseSigning = listOf(
  releaseSigningStoreFile,
  releaseSigningStorePassword,
  releaseSigningKeyAlias,
  releaseSigningKeyPassword,
).all { !it.isNullOrBlank() }

android {
  namespace = "app.cloudvault.android"
  compileSdk = 36

  defaultConfig {
    applicationId = "app.cloudvault.android"
    minSdk = 24
    targetSdk = 35
    versionCode = 1
    versionName = "1.0.0"
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables {
      useSupportLibrary = true
    }
  }

  signingConfigs {
    if (hasStableReleaseSigning) {
      create("cloudVaultRelease") {
        storeFile = file(releaseSigningStoreFile!!)
        storePassword = releaseSigningStorePassword!!
        keyAlias = releaseSigningKeyAlias!!
        keyPassword = releaseSigningKeyPassword!!
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      signingConfig = if (hasStableReleaseSigning) {
        signingConfigs.getByName("cloudVaultRelease")
      } else {
        signingConfigs.getByName("debug")
      }
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        file("proguard-rules.pro"),
      )
    }
    debug {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  /**
   * Per-ABI APKs. TDLib's native library is ~17-24 MB per architecture, so a
   * single fat APK carries all three. Splitting keeps each APK small enough to
   * sideload comfortably and to install on devices with limited storage.
   */
  splits {
    abi {
      isEnable = true
      reset()
      include("armeabi-v7a", "arm64-v8a", "x86_64")
      isUniversalApk = true
    }
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
      excludes += "/META-INF/*.txt"
      excludes += "/META-INF/*.version"
      excludes += "/META-INF/DEPENDENCIES"
      excludes += "/META-INF/{NOTICE,LICENSE,LICENSE.txt,NOTICE.txt}"
      excludes += "DebugProbesKt.bin"
      excludes += "kotlin-tooling-metadata.json"
      excludes += "/kotlin/**"
    }
    jniLibs {
      // Store native libraries uncompressed and mmapped straight from the APK.
      // The TDLib .so files are 16 KB-page aligned, so this works on API 24+ and
      // avoids extracting a second copy duplicating ~20 MB on install.
      useLegacyPackaging = false
    }
  }

  testOptions {
    unitTests.isIncludeAndroidResources = true
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(":domain"))
  implementation(project(":data"))
  implementation(project(":core:model"))
  implementation(project(":core:common"))
  implementation(project(":core:designsystem"))
  implementation(project(":core:database"))
  implementation(project(":core:settings"))
  implementation(project(":core:telegram"))
  implementation(project(":tdlib-bindings"))

  implementation(libs.kotlin.stdlib)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.serialization.json)

  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.core.splashscreen)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.foundation)
  implementation(libs.androidx.compose.foundation.layout)
  implementation(libs.androidx.compose.runtime)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.ui.util)
  debugImplementation(libs.androidx.compose.ui.tooling)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  implementation(libs.androidx.lifecycle.runtimeCompose)
  implementation(libs.androidx.lifecycle.viewModel)
  implementation(libs.androidx.lifecycle.viewModelCompose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.savedstate.compose)
  implementation(libs.androidx.window)

  implementation(libs.coil.kt)
  implementation(libs.coil.kt.compose)
  implementation(libs.zxing.core)

  // Media3 playback
  implementation(libs.media3.exoplayer)
  implementation(libs.media3.common)
  implementation(libs.media3.datasource)
  implementation(libs.media3.ui)

  // Biometric app lock
  implementation(libs.androidx.biometric)

  // Hilt DI
  implementation(libs.hilt.android)
  implementation(libs.hilt.navigation.compose)
  ksp(libs.hilt.compiler)
  ksp(libs.kotlin.metadata)

  // Unit tests
  testImplementation(libs.junit)
  testImplementation(libs.kotlin.test)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.androidx.test.core)
  testImplementation(libs.androidx.lifecycle.runtimeTesting)
  testImplementation(libs.turbine)
  testImplementation(libs.robolectric)
  testImplementation(libs.truth)

  // Instrumented tests
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.junit)
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.rules)
  androidTestImplementation(libs.androidx.test.ext)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
