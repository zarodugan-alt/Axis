import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.androidLibrary)
  alias(libs.plugins.kotlinSerialization)
  alias(libs.plugins.kotlinKsp)
  alias(libs.plugins.hilt)
}

android {
  namespace = "app.cloudvault.android.data"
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
  api(project(":domain"))
  api(project(":core:common"))
  api(project(":core:database"))
  api(project(":core:settings"))
  api(project(":core:telegram"))
  api(project(":tdlib-bindings"))

  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
  api(libs.kotlinx.coroutines.android)
  api(libs.kotlinx.serialization.json)
  api(libs.androidx.work.ktx)
  api(libs.androidx.lifecycle.runtimeCompose)

  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  ksp(libs.kotlin.metadata)

  testImplementation(libs.junit)
  testImplementation(libs.kotlin.test)
  testImplementation(libs.kotlinx.coroutines.test)
}
