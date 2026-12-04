plugins {
  alias(libs.plugins.androidLibrary)
}

android {
  namespace = "org.drinkless.tdlib"
  compileSdk = 34

  defaultConfig {
    minSdk = 24
    targetSdk = 34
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

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
  compilerOptions {
    jvmTarget.set("17")
  }
}

dependencies {
  api(libs.androidx.annotation)
}
