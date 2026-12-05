### Kotlin/Android compile failure
```
346:/home/runner/work/Axis/Axis/app/build/generated/hilt/component_sources/debug/app/cloudvault/android/app/CloudVaultApplication_HiltComponents.java:152: error: [Dagger/MissingBinding] app.cloudvault.android.core.settings.TelegramCredentialsStore cannot be provided without an @Inject constructor or an @Provides-annotated method.
365:FAILURE: Build failed with an exception.
367:* What went wrong:
368:Execution failed for task ':app:hiltJavaCompileDebug' (registered by plugin 'com.android.internal.application').
370:  /home/runner/work/Axis/Axis/app/build/generated/hilt/component_sources/debug/app/cloudvault/android/app/CloudVaultApplication_HiltComponents.java:152: error: [Dagger/MissingBinding] app.cloudvault.android.core.settings.TelegramCredentialsStore cannot be provided without an @Inject constructor or an @Provides-annotated method.
389:org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:hiltJavaCompileDebug' (registered by plugin 'com.android.internal.application').
423:Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
424:/home/runner/work/Axis/Axis/app/build/generated/hilt/component_sources/debug/app/cloudvault/android/app/CloudVaultApplication_HiltComponents.java:152: error: [Dagger/MissingBinding] app.cloudvault.android.core.settings.TelegramCredentialsStore cannot be provided without an @Inject constructor or an @Provides-annotated method.
```
