# CloudVault ProGuard/R8 rules

# Keep Hilt
-keep class androidx.hilt.** { *; }
-keep class dagger.hilt.** { *; }

# Keep Room entities and DAOs
-keep class app.cloudvault.android.core.database.entity.** { *; }
-keep class app.cloudvault.android.core.database.dao.** { *; }

# Keep TDLib bindings
-keep class org.drinkless.tdlib.TdApi { *; }
-keep class org.drinkless.tdlib.Client { *; }
-keepclassmembers class org.drinkless.tdlib.Client {
  native <methods>;
}

# Keep model classes used by Room/Serialization
-keep class app.cloudvault.android.core.model.** { *; }

# Keep ViewModels
-keep class app.cloudvault.android.app.viewmodel.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-keep class androidx.material3.** { *; }

# Keep native methods
-keepclasseswithmembers class * {
  native <methods>;
}

# Don't obfuscate BuildConfig
-keep class app.cloudvault.android.BuildConfig { *; }
