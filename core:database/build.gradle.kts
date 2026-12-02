plugins {
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinAndroid) apply false
  alias(libs.plugins.kotlinKsp) apply false
}

android {
  namespace = "app.cloudvault.android.core.database"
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
  api(project(":core:model"))
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
  api(libs.androidx.room.runtime)
  api(libs.androidx.room.ktx)
  api(libs.androidx.room.paging)
  api(libs.androidx.paging.runtime)

  ksp(libs.androidx.room.compiler)
  implementation(libs.androidx.sqlcipher)
}
