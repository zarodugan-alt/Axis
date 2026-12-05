### Kotlin/Android compile failure
```
288:e: file:///home/runner/work/Axis/Axis/core/designsystem/src/main/kotlin/app/cloudvault/android/core/designsystem/component/VaultComponents.kt:697:15 Argument type mismatch: actual type is 'ComposableFunction1<BoxScope, Unit>', but 'ComposableFunction0<Unit>' was expected.
296:FAILURE: Build failed with an exception.
298:* What went wrong:
299:Execution failed for task ':core:designsystem:compileDebugKotlin' (registered by plugin 'com.android.internal.library').
309:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':core:designsystem:compileDebugKotlin' (registered by plugin 'com.android.internal.library').
374:Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
493:Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
```
