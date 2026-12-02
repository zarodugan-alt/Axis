plugins {
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinAndroid) apply false
  alias(libs.plugins.kotlinKsp) apply false
  alias(libs.plugins.hilt) apply false
}

android {
  namespace = "app.cloudvault.android.data"
  compileSdk = libs.versions.compileSdk.toInt()

  defaultConfig {
    minSdk = libs.versions.minSdk.toInt()
    targetSdk = libs.versions.targetSdk.toInt()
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
  kotlinOptions {
    jvmTarget = "17"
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
  api(libs.androidx.work.runtimeKtx)
  api(libs.androidx.lifecycle.runtimeCompose)

  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  ksp(libs.androidx.room.compiler)
}
