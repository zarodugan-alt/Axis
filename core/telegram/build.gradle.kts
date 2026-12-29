import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.androidLibrary)
}

android {
  namespace = "app.cloudvault.android.core.telegram"
  compileSdk = 36

  defaultConfig {
    minSdk = 24
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  api(project(":core:common"))
  api(project(":core:model"))
  api(project(":tdlib-bindings"))
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)

  testImplementation(libs.junit)
}
