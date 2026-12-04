plugins {
  alias(libs.plugins.androidLibrary)
  alias(libs.plugins.kotlinAndroid)
  alias(libs.plugins.kotlinKsp)
  alias(libs.plugins.hilt)
}

android {
  namespace = "app.cloudvault.android.data"
  compileSdk = 34

  defaultConfig {
    minSdk = 24
    targetSdk = 34
  }

  buildTypes {
    release {
      isMinifyEnabled = false
    }
    debug {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }
}


dependencies {
  api(project(":domain"))
  api(project(":core:common"))
  api(project(":core:database"))
  api(project(":core:settings"))
  api(project(":core:telegram"))
  api(project(":tdlib-bindings"))

  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
  api(libs.kotlinx.coroutines.android)
  api(libs.androidx.workKtx)
  api(libs.androidx.lifecycle.runtimeCompose)

  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  ksp(libs.androidx.room.compiler)
}
