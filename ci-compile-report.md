### Kotlin/Android compile failure
```
354:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:54:34 Unresolved reference 'matches'.
355:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:54:66 Unresolved reference 'isTrue'.
356:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:55:34 Unresolved reference 'matches'.
357:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:55:66 Unresolved reference 'isFalse'.
358:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:56:34 Unresolved reference 'matches'.
359:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:56:66 Unresolved reference 'isTrue'.
360:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:57:37 Unresolved reference 'matches'.
361:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:57:72 Unresolved reference 'isTrue'.
362:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:58:33 Unresolved reference 'matches'.
363:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:58:65 Unresolved reference 'isTrue'.
364:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:59:36 Unresolved reference 'matches'.
365:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:59:70 Unresolved reference 'isTrue'.
366:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:60:31 Unresolved reference 'matches'.
367:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:60:63 Unresolved reference 'isTrue'.
368:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:65:38 Unresolved reference 'matches'.
369:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:65:88 Unresolved reference 'isFalse'.
370:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:66:38 Unresolved reference 'matches'.
371:e: file:///home/runner/work/Axis/Axis/app/src/test/kotlin/app/cloudvault/android/app/VaultFormattingTest.kt:66:96 Unresolved reference 'isTrue'.
376:FAILURE: Build failed with an exception.
378:* What went wrong:
379:Execution failed for task ':app:compileDebugUnitTestKotlin' (registered by plugin 'com.android.internal.application').
389:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugUnitTestKotlin' (registered by plugin 'com.android.internal.application').
423:Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
542:Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
```
