# CloudVault ProGuard/R8 rules

# Keep Hilt
-keep class androidx.hilt.** { *; }
-keep class dagger.hilt.** { *; }

# Keep Room entities and DAOs
-keep class app.cloudvault.android.core.database.entity.** { *; }
-keep class app.cloudvault.android.core.database.dao.** { *; }

# Keep SQLCipher JNI classes
-keep class net.zetetic.database.sqlcipher.** { *; }
-keep class net.zetetic.database.** { *; }

# Keep TDLib bindings and all inner classes
-keep class org.drinkless.tdlib.TdApi { *; }
-keep class org.drinkless.tdlib.TdApi$* { *; }
-keep class org.drinkless.tdlib.Client { *; }
-keep class org.drinkless.tdlib.Client$* { *; }
-keepclassmembers class org.drinkless.tdlib.Client {
  native <methods>;
}

# Keep model and backup classes used by Room/Serialization
-keep class app.cloudvault.android.core.model.** { *; }
-keep class app.cloudvault.android.data.backup.** { *; }

# Keep ViewModels
-keep class app.cloudvault.android.app.viewmodel.** { *; }

# Keep native methods
-keepclasseswithmembers class * {
  native <methods>;
}

# Don't obfuscate BuildConfig
-keep class app.cloudvault.android.BuildConfig { *; }
