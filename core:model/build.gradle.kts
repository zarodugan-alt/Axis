plugins {
  alias(libs.plugins.androidLibrary)
  alias(libs.plugins.kotlinSerialization)
}

android {
  namespace = "app.cloudvault.android.core.model"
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
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.serialization.json)
  api(libs.kotlinx.datetime)
}
