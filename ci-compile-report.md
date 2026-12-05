### Kotlin/Android compile failure
```
333:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:113:60 Unresolved reference 'Upload'.
334:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:260:7 Unresolved reference 'VaultTopBar'.
335:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/common/FileIntents.kt:22:79 2 type arguments expected for class ManagedActivityResultLauncher<I, O> : ActivityResultLauncher<I>.
336:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/common/FileIntents.kt:32:33 2 type arguments expected for class ManagedActivityResultLauncher<I, O> : ActivityResultLauncher<I>.
337:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/FeedScreen.kt:255:33 Unresolved reference 'label'.
338:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:221:29 Unresolved reference 'label'.
339:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:276:38 Unresolved reference 'launch'.
340:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/ItemDetailScreen.kt:374:47 Unresolved reference 'label'.
341:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/SettingsScreen.kt:168:38 Unresolved reference 'launch'.
342:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/screen/UploadScreen.kt:152:36 Unresolved reference 'launch'.
343:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/ui/shell/MainShell.kt:394:54 Unresolved reference 'Close'.
346:FAILURE: Build failed with an exception.
348:* What went wrong:
349:Execution failed for task ':app:compileDebugKotlin' (registered by plugin 'com.android.internal.application').
359:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugKotlin' (registered by plugin 'com.android.internal.application').
424:Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
543:Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
```
