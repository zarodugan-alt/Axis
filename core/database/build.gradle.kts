import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.androidLibrary)
  alias(libs.plugins.kotlinKsp)
  alias(libs.plugins.hilt)
}

android {
  namespace = "app.cloudvault.android.core.database"
  compileSdk = 36

  defaultConfig {
    minSdk = 24
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

ksp {
  arg("room.generateKotlin", "true")
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  api(project(":core:model"))
  implementation(project(":core:settings"))
  api(libs.kotlin.stdlib)
  api(libs.kotlinx.coroutines.core)
  api(libs.androidx.room.runtime)
  api(libs.androidx.room.ktx)
  api(libs.androidx.room.paging)
  api(libs.androidx.paging.runtime)
  api(libs.androidx.sqlite)
  api(libs.androidx.sqlite.ktx)
  implementation(libs.sqlcipher.android)

  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  ksp(libs.kotlin.metadata)
  ksp(libs.androidx.room.compiler)

  testImplementation(libs.junit)
  testImplementation(libs.kotlin.test)
  testImplementation(libs.androidx.room.testing)
}
