### Android Lint failure
```
480:Lint found 2 errors, 71 warnings and 1 hint. First failure:
481:/home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:499: Error: This declaration is opt-in and its usage should be marked with @androidx.media3.common.util.UnstableApi or @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class) [UnsafeOptInUsageError from androidx.annotation.experimental]
488:Lint found 2 errors, 71 warnings, 1 hint. First failure:
490:/home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:499: Error: This declaration is opt-in and its usage should be marked with @androidx.media3.common.util.UnstableApi or @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class) [UnsafeOptInUsageError from androidx.annotation.experimental]
498:FAILURE: Build failed with an exception.
500:* What went wrong:
501:Execution failed for task ':app:lintDebug' (registered by plugin 'com.android.internal.application').
502:> Lint found errors in the project; aborting build.
515:  Lint found 2 errors, 71 warnings, 1 hint. First failure:
517:  /home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:499: Error: This declaration is opt-in and its usage should be marked with @androidx.media3.common.util.UnstableApi or @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class) [UnsafeOptInUsageError from androidx.annotation.experimental]
530:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:lintDebug' (registered by plugin 'com.android.internal.application').
564:Caused by: java.lang.RuntimeException: Lint found errors in the project; aborting build.
577:Lint found 2 errors, 71 warnings, 1 hint. First failure:
579:/home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:499: Error: This declaration is opt-in and its usage should be marked with @androidx.media3.common.util.UnstableApi or @OptIn(markerClass = androidx.media3.common.util.UnstableApi.class) [UnsafeOptInUsageError from androidx.annotation.experimental]
--- lint-results-debug.txt ---
/home/runner/work/Axis/Axis/app/build.gradle.kts:18: Warning: Not targeting the latest versions of Android; compatibility modes apply. Consider testing and updating this version. Consult the android.os.Build.VERSION_CODES javadoc for details. [OldTargetApi]
    targetSdk = 35
    ~~~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:73: Warning: Not targeting the latest versions of Android; compatibility modes apply. Consider testing and updating this version. Consult the android.os.Build.VERSION_CODES javadoc for details. [OldTargetApi]
targetSdk = "35"
            ~~~~

   Explanation for issues of type "OldTargetApi":
   When your application or sdk runs on a version of Android that is more
   recent than your targetSdk specifies that it has been tested with, various
   compatibility modes kick in. This ensures that your application continues
   to work, but it may look out of place. For example, if the targetSdk is
   less than 14, your app may get an option button in the UI.

   To fix this issue, set the targetSdk to the highest available value. Then
   test your app to make sure everything works correctly. You may want to
   consult the compatibility notes to see what changes apply to each version
   you are adding support for:
   https://developer.android.com/reference/android/os/Build.VERSION_CODES.html
   as well as follow this guide:
   https://developer.android.com/distribute/best-practices/develop/target-sdk.
   html

   https://developer.android.com/distribute/best-practices/develop/target-sdk.html

/home/runner/work/Axis/Axis/gradle/wrapper/gradle-wrapper.properties:3: Warning: A newer version of Gradle than 9.7.1 is available: 9.9.3 [AndroidGradlePluginVersion]
distributionUrl=https\://services.gradle.org/distributions/gradle-9.7.1-bin.zip
                ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:3: Warning: A newer version of com.android.application than 9.3.2 is available: 9.5.3. (There is also a newer version of 9.3.𝑥 available, if upgrading to 9.5.3 is difficult: 9.3.3) [AndroidGradlePluginVersion]
agp = "9.3.2"
      ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:3: Warning: A newer version of com.android.library than 9.3.2 is available: 9.5.3. (There is also a newer version of 9.3.𝑥 available, if upgrading to 9.5.3 is difficult: 9.3.3) [AndroidGradlePluginVersion]
agp = "9.3.2"
      ~~~~~~~

   Explanation for issues of type "AndroidGradlePluginVersion":
   This detector looks for usage of the Android Gradle Plugin where the
   version you are using is not the current stable release. Using older
   versions is fine, and there are cases where you deliberately want to stick
   with an older version. However, you may simply not be aware that a more
   recent version is available, and that is what this lint check helps find.

/home/runner/work/Axis/Axis/app/build.gradle.kts:13: Warning: A newer version of compileSdk than 36 is available: 37 [GradleDependency]
  compileSdk = 36
  ~~~~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:7: Warning: A newer version of com.android.tools:desugar_jdk_libs than 2.1.4 is available: 2.1.5 [GradleDependency]
androidDesugarJdkLibs = "2.1.4"
                        ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:11: Warning: A newer version of androidx.activity:activity-compose than 1.9.3 is available: 1.13.0 [GradleDependency]
androidxActivity = "1.9.3"
                   ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:12: Warning: A newer version of androidx.appcompat:appcompat than 1.7.0 is available: 1.8.0 [GradleDependency]
androidxAppCompat = "1.7.0"
                    ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:13: Warning: A newer version of androidx.browser:browser than 1.8.0 is available: 1.10.0 [GradleDependency]
androidxBrowser = "1.8.0"
                  ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:14: Warning: A newer version of androidx.compose:compose-bom than 2026.02.01 is available: 2026.12.00 [GradleDependency]
androidxComposeBom = "2026.02.01"
                     ~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:15: Warning: A newer version of androidx.core:core-ktx than 1.15.0 is available: 1.19.1 [GradleDependency]
androidxCore = "1.15.0"
               ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:16: Warning: A newer version of androidx.core:core-splashscreen than 1.0.1 is available: 1.2.0 [GradleDependency]
androidxCoreSplashscreen = "1.0.1"
                           ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:17: Warning: A newer version of androidx.datastore:datastore than 1.2.0 is available: 1.3.0 [GradleDependency]
androidxDataStore = "1.2.0"
                    ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:17: Warning: A newer version of androidx.datastore:datastore-core than 1.2.0 is available: 1.3.0 [GradleDependency]
androidxDataStore = "1.2.0"
                    ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:17: Warning: A newer version of androidx.datastore:datastore-preferences than 1.2.0 is available: 1.3.0 [GradleDependency]
androidxDataStore = "1.2.0"
                    ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:19: Warning: A newer version of androidx.lifecycle:lifecycle-runtime-compose than 2.10.0 is available: 2.11.1 [GradleDependency]
androidxLifecycle = "2.10.0"
                    ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:19: Warning: A newer version of androidx.lifecycle:lifecycle-runtime-testing than 2.10.0 is available: 2.11.1 [GradleDependency]
androidxLifecycle = "2.10.0"
                    ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:19: Warning: A newer version of androidx.lifecycle:lifecycle-viewmodel-compose than 2.10.0 is available: 2.11.1 [GradleDependency]
androidxLifecycle = "2.10.0"
                    ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:19: Warning: A newer version of androidx.lifecycle:lifecycle-viewmodel-ktx than 2.10.0 is available: 2.11.1 [GradleDependency]
androidxLifecycle = "2.10.0"
                    ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:19: Warning: A newer version of androidx.lifecycle:lifecycle-viewmodel-testing than 2.10.0 is available: 2.11.1 [GradleDependency]
androidxLifecycle = "2.10.0"
                    ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:20: Warning: A newer version of androidx.navigation:navigation-compose than 2.8.5 is available: 2.10.2 [GradleDependency]
androidxNavigation = "2.8.5"
                     ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:20: Warning: A newer version of androidx.navigation:navigation-runtime-ktx than 2.8.5 is available: 2.10.2 [GradleDependency]
androidxNavigation = "2.8.5"
                     ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:20: Warning: A newer version of androidx.navigation:navigation-testing than 2.8.5 is available: 2.10.2 [GradleDependency]
androidxNavigation = "2.8.5"
                     ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:22: Warning: A newer version of androidx.savedstate:savedstate-compose than 1.3.1 is available: 1.5.0 [GradleDependency]
androidxSavedStateCompose = "1.3.1"
                            ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:23: Warning: A newer version of androidx.test:core than 1.7.0-rc01 is available: 1.7.0 [GradleDependency]
androidxTestCore = "1.7.0-rc01"
                   ~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:24: Warning: A newer version of androidx.test.ext:junit-ktx than 1.3.0-rc01 is available: 1.3.0 [GradleDependency]
androidxTestExt = "1.3.0-rc01"
                  ~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:25: Warning: A newer version of androidx.test:rules than 1.7.0-rc01 is available: 1.7.0 [GradleDependency]
androidxTestRules = "1.7.0-rc01"
                    ~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:26: Warning: A newer version of androidx.test:runner than 1.7.0-rc01 is available: 1.7.0 [GradleDependency]
androidxTestRunner = "1.7.0-rc01"
                     ~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:27: Warning: A newer version of androidx.tracing:tracing-ktx than 1.3.0-alpha02 is available: 2.0.5 [GradleDependency]
androidxTracing = "1.3.0-alpha02"
                  ~~~~~~~~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:28: Warning: A newer version of androidx.test.uiautomator:uiautomator than 2.3.0 is available: 2.4.1 [GradleDependency]
androidxUiAutomator = "2.3.0"
                      ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:29: Warning: A newer version of androidx.window:window than 1.3.0 is available: 1.5.1 [GradleDependency]
androidxWindowManager = "1.3.0"
                        ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:30: Warning: A newer version of androidx.work:work-runtime-ktx than 2.10.0 is available: 2.12.0 [GradleDependency]
androidxWork = "2.10.0"
               ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:30: Warning: A newer version of androidx.work:work-testing than 2.10.0 is available: 2.12.0 [GradleDependency]
androidxWork = "2.10.0"
               ~~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:31: Warning: A newer version of androidx.sqlite:sqlite than 2.4.0 is available: 2.7.1 [GradleDependency]
androidxSqlite = "2.4.0"
                 ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:31: Warning: A newer version of androidx.sqlite:sqlite-ktx than 2.4.0 is available: 2.7.1 [GradleDependency]
androidxSqlite = "2.4.0"
                 ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:38: Warning: A newer version of androidx.hilt:hilt-compiler than 1.2.0 is available: 1.4.0 [GradleDependency]
hiltExt = "1.2.0"
          ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:38: Warning: A newer version of androidx.hilt:hilt-navigation-compose than 1.2.0 is available: 1.4.0 [GradleDependency]
hiltExt = "1.2.0"
          ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:38: Warning: A newer version of androidx.hilt:hilt-work than 1.2.0 is available: 1.4.0 [GradleDependency]
hiltExt = "1.2.0"
          ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room:room-compiler than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room:room-ktx than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room:room-paging than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room:room-runtime than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:44: Warning: A newer version of androidx.room:room-testing than 2.8.3 is available: 2.8.5 [GradleDependency]
room = "2.8.3"
       ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:49: Warning: A newer version of androidx.media3:media3-common than 1.6.1 is available: 1.11.1 [GradleDependency]
media3 = "1.6.1"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:49: Warning: A newer version of androidx.media3:media3-datasource than 1.6.1 is available: 1.11.1 [GradleDependency]
media3 = "1.6.1"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:49: Warning: A newer version of androidx.media3:media3-exoplayer than 1.6.1 is available: 1.11.1 [GradleDependency]
media3 = "1.6.1"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:49: Warning: A newer version of androidx.media3:media3-ui than 1.6.1 is available: 1.11.1 [GradleDependency]
media3 = "1.6.1"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:55: Warning: A newer version of androidx.biometric:biometric than 1.1.0 is available: 1.4.0 [GradleDependency]
biometric = "1.1.0"
            ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:58: Warning: A newer version of androidx.paging:paging-compose than 3.3.6 is available: 3.5.3 [GradleDependency]
paging = "3.3.6"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:58: Warning: A newer version of androidx.paging:paging-runtime-ktx than 3.3.6 is available: 3.5.3 [GradleDependency]
paging = "3.3.6"
         ~~~~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:71: Warning: A newer version of compileSdk than 36 is available: 37 [GradleDependency]
compileSdk = "36"
             ~~~~
/home/runner/work/Axis/Axis/gradle/libs.versions.toml:82: Warning: A newer version of androidx.annotation:annotation than 1.8.0 is available: 1.11.0 [GradleDependency]
androidx-annotation = { group = "androidx.annotation", name = "annotation", version = "1.8.0" }
                                                                                      ~~~~~~~

   Explanation for issues of type "GradleDependency":
   This detector looks for usages of libraries where the version you are using
   is not the current stable release. Using older versions is fine, and there
   are cases where you deliberately want to stick with an older version.
   However, you may simply not be aware that a more recent version is
   available, and that is what this lint check helps find.

/home/runner/work/Axis/Axis/gradle/libs.versions.toml:5: Warning: A newer version of org.jetbrains.kotlin.plugin.compose than 2.3.0 is available: 2.5.0 [NewerVersionAvailable]
kotlin = "2.3.0"
         ~~~~~~~
```
