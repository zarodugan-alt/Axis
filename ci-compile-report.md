### Kotlin/Android compile failure
```
331:e: file:///home/runner/work/Axis/Axis/data/src/test/kotlin/app/cloudvault/android/data/SourceIdentifierTest.kt:16:17 Unresolved reference 'DummyStorageSourceDao'.
332:e: file:///home/runner/work/Axis/Axis/data/src/test/kotlin/app/cloudvault/android/data/SourceIdentifierTest.kt:17:21 Unresolved reference 'DummyCursorDao'.
333:e: file:///home/runner/work/Axis/Axis/data/src/test/kotlin/app/cloudvault/android/data/SourceIdentifierTest.kt:18:20 Unresolved reference 'DummyWorkspaceDao'.
334:e: file:///home/runner/work/Axis/Axis/data/src/test/kotlin/app/cloudvault/android/data/SourceIdentifierTest.kt:19:18 Unresolved reference 'DummySyncEngine'.
335:e: file:///home/runner/work/Axis/Axis/data/src/test/kotlin/app/cloudvault/android/data/SourceIdentifierTest.kt:20:10 Unresolved reference 'DummyDatabase'.
340:FAILURE: Build failed with an exception.
342:* What went wrong:
343:Execution failed for task ':data:compileDebugUnitTestKotlin' (registered by plugin 'com.android.internal.library').
353:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':data:compileDebugUnitTestKotlin' (registered by plugin 'com.android.internal.library').
387:Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
506:Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
```
