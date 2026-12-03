# CloudVault TDLib JNI bindings ProGuard/R8 rules.
#
# The TDLib Java bindings (org.drinkless.tdlib.TdApi, Client) interact with
# native code via JNI. Keep all classes and members that are referenced from
# native code or used reflectively.

# Keep the TDLib API package and the Client entry point.
-keep class org.drinkless.tdlib.TdApi { *; }
-keep class org.drinkless.tdlib.Client { *; }
-keep class org.drinkless.tdlib.Client$* { *; }

# Keep TdApi.Object and Function hierarchies used for JNI marshalling.
-keep class org.drinkless.tdlib.TdApi$Object { *; }
-keep class org.drinkless.tdlib.TdApi$Function { *; }

# Keep all authorization states and updates (matched via instanceof).
-keep class org.drinkless.tdlib.TdApi$AuthorizationState* { *; }
-keep class org.drinkless.tdlib.TdApi$Update* { *; }

# Keep request classes (serialized to native via JNI).
-keep class org.drinkless.tdlib.TdApi$SetTdlibParameters { *; }
-keep class org.drinkless.tdlib.TdApi$SetAuthenticationPhoneNumber { *; }
-keep class org.drinkless.tdlib.TdApi$CheckAuthenticationCode { *; }
-keep class org.drinkless.tdlib.TdApi$CheckAuthenticationPassword { *; }
-keep class org.drinkless.tdlib.TdApi$RegisterUser { *; }
-keep class org.drinkless.tdlib.TdApi$LogOut { *; }
-keep class org.drinkless.tdlib.TdApi$Close { *; }
-keep class org.drinkless.tdlib.TdApi$GetAuthorizationState { *; }
-keep class org.drinkless.tdlib.TdApi$GetMe { *; }
-keep class org.drinkless.tdlib.TdApi$CreateNewSupergroupChat { *; }
-keep class org.drinkless.tdlib.TdApi$SendMessage { *; }
-keep class org.drinkless.tdlib.TdApi$DownloadFile { *; }
-keep class org.drinkless.tdlib.TdApi$GetChatHistory { *; }

# Keep native method names / classes (not obfuscated).
-keepclassmembers class org.drinkless.tdlib.Client {
  native <methods>;
}

# Preserve enumeration values (not used heavily here, but safe).
-keepclassmembers enum * {
  public static **[] values();
  public static ** valueOf(java.lang.String);
}

# Do not obfuscate the package name constant used by native code.
-keep class org.drinkless.tdlib.Client {
  public static final java.lang.String PACKAGE_NAME;
}

-dontwarn org.drinkless.tdlib.**
