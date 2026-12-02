plugins {
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinAndroid) apply false
}

android {
  namespace = "app.cloudvault.android.core.settings"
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
  api(project(":core:common"))
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
  api(libs.androidx.datastore)
  api(libs.androidx.datastore.core)
}
