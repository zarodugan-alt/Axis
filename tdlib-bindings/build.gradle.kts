plugins {
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinAndroid) apply false
}

android {
  namespace = "org.drinkless.tdlib"
  compileSdk = libs.versions.compileSdk.toInt()

  defaultConfig {
    minSdk = libs.versions.minSdk.toInt()
    targetSdk = libs.versions.targetSdk.toInt()
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        file("proguard-rules.pro")
      )
    }
    debug {
      isMinifyEnabled = false
    }
  }

  sourceSets {
    main {
      java {
        srcDirs("src/main/java")
      }
      jniLibs {
        srcDirs("src/main/jniLibs")
      }
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }
}

dependencies {
  // The generated TDLib Java bindings reference androidx.annotation.Nullable.
  // Add `api(libs.androidx.annotation)` here once the catalog entry is added
  // and the module is compiled on a machine with the Android SDK.
}
