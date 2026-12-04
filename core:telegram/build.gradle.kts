plugins {
  alias(libs.plugins.androidLibrary)
}

android {
  namespace = "app.cloudvault.android.core.telegram"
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

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
  compilerOptions {
    jvmTarget.set("17")
  }
}

dependencies {
  api(project(":core:common"))
  api(project(":core:model"))
  api(project(":tdlib-bindings"))
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
}
