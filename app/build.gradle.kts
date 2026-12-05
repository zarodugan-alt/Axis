plugins {
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.kotlinSerialization)
}

android {
  namespace = "app.cloudvault.android"
  compileSdk = 34

  defaultConfig {
    applicationId = "app.cloudvault.android"
    minSdk = 24
    versionCode = 1
    versionName = "1.0.0"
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

  buildFeatures {
    buildConfig = true
  }
}

dependencies {
  implementation(project(":data"))
  implementation(libs.kotlin.stdlib)
  implementation(libs.kotlinx.coroutines.android)
}
