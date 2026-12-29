plugins {
  alias(libs.plugins.androidApplication) apply false
  alias(libs.plugins.androidLibrary) apply false
  alias(libs.plugins.kotlinComposeCompiler) apply false
  alias(libs.plugins.kotlinSerialization) apply false
  alias(libs.plugins.kotlinKsp) apply false
  alias(libs.plugins.hilt) apply false
  alias(libs.plugins.room) apply false
}

tasks.register("clean", Delete::class) {
  delete(rootProject.layout.buildDirectory)
}
