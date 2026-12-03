buildscript {
  dependencies {
    classpath(libs.android.gradle.plugin)
    classpath(libs.kotlin.gradle.plugin)
    classpath(libs.android.desugarJdkLibs)
    classpath(libs.androidx.lint.gradle)
    classpath(libs.dependency.guard)
    classpath(libs.spotless.plugin)
    classpath(libs.detekt.plugin)
    classpath(libs.detekt.formatting)
    classpath(libs.ktlint.plugin)
    classpath(libs.roborazzi.plugin)
    classpath(libs.google.oss.plugin)
  }
}

plugins {
  alias(libs.plugins.androidApplication) apply false
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinAndroid) apply false
  alias(libs.plugins.kotlinKsp) apply false
  alias(libs.plugins.hilt) apply false
  alias(libs.plugins.kotlinSerialization) apply false
}

allprojects {
  group = "app.cloudvault.android"
  version = "1.0.0"
}

tasks.register("clean") {
  delete(rootProject.buildDir)
}
