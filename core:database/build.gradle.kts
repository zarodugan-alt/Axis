plugins {
  alias(libs.plugins.androidLibrary)
  alias(libs.plugins.kotlinKsp)
}

android {
  namespace = "app.cloudvault.android.core.database"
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
