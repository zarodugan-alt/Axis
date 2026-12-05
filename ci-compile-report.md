### Kotlin/Android compile failure
```
333:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:17 No parameter with name 'title' found.
334:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No parameter with name 'onBack' found.
335:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No value passed for parameter 'syncLabel'.
336:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No value passed for parameter 'syncOnline'.
337:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No value passed for parameter 'onSearch'.
338:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No value passed for parameter 'onUpload'.
339:e: file:///home/runner/work/Axis/Axis/app/src/main/kotlin/app/cloudvault/android/app/navigation/AppNavigator.kt:220:32 No value passed for parameter 'onAvatar'.
342:FAILURE: Build failed with an exception.
344:* What went wrong:
345:Execution failed for task ':app:compileDebugKotlin' (registered by plugin 'com.android.internal.application').
355:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugKotlin' (registered by plugin 'com.android.internal.application').
420:Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
539:Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
```
