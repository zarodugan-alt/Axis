plugins {
  alias(libs.plugins.androidApplication) apply false
  alias(libs.plugins.kotlinAndroid) apply false
  alias(libs.plugins.kotlinKsp) apply false
  alias(libs.plugins.hilt) apply false
  alias(libs.plugins.kotlinSerialization) apply false
}

android {
  namespace = "app.cloudvault.android"
  compileSdk = libs.versions.compileSdk.toInt()

  defaultConfig {
    applicationId = "app.cloudvault.android"
    minSdk = libs.versions.minSdk.toInt()
    targetSdk = libs.versions.targetSdk.toInt()
    versionCode = 1
    versionName = "1.0.0"
    vectorDrawables {
      useSupportLibrary = true
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        file("proguard-rules.pro")
      )
      signingConfig = signingConfigs.getByName("debug")
    }
    debug {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }
  kotlinOptions {
    jvmTarget = "17"
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = libs.versions.kotlin
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1,LGPL3.0,LGPL3.0,libc,yaml}.txt"
    }
    libs {
      excludes += "/META-INF/{AL2.0,LGPL2.1,LGPL3.0,LGPL3.0,libc,yaml}.txt"
    }
  }
}

dependencies {
  implementation(project(":data"))
  implementation(project(":core:designsystem"))
  implementation(project(":core:settings"))
  implementation(project(":core:telegram"))
  implementation(project(":tdlib-bindings"))

  implementation(libs.kotlin.stdlib)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.serialization.json)

  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.core.splashscreen)
  implementation(libs.androidx.compose.bom)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.foundation)
  implementation(libs.androidx.compose.foundation.layout)
  implementation(libs.androidx.compose.runtime)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.ui.util)
  implementation(libs.androidx.lifecycle.runtimeCompose)
  implementation(libs.androidx.lifecycle.viewModelCompose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.savedstate.compose)
  implementation(libs.androidx.window.core)

  implementation(libs.hilt.android)
  implementation(libs.hilt.ext.lifecycle.viewModelCompose)
  ksp(libs.hilt.compiler)

  implementation(libs.coil.kt)
  implementation(libs.coil.kt.compose)

  // Media3 playback
  implementation(libs.media3.exoplayer)
  implementation(libs.media3.common)
  implementation(libs.media3.datasource)

  // Biometric app lock
  implementation(libs.androidx.biometric)

  // Test fixtures (debug only)
  debugImplementation(libs.androidx.test.core)
  debugImplementation(libs.androidx.test.runner)
  debugImplementation(libs.androidx.test.rules)
  debugImplementation(libs.androidx.test.ext)
  debugImplementation(libs.androidx.compose.ui.test)
  debugImplementation(libs.androidx.lifecycle.runtimeTesting)
  debugImplementation(libs.turbine)
  debugImplementation(libs.robolectric)
  debugImplementation(libs.truth)
}
