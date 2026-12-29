# Installing CloudVault on a phone

## Which APK to install

CI produces several APKs. Pick by CPU architecture — almost every phone from 2018
onwards is `arm64-v8a`:

| APK | When to use it |
|---|---|
| `app-arm64-v8a-*.apk` | **Recommended.** Any 64-bit ARM phone (nearly all modern devices). ~20 MB. |
| `app-armeabi-v7a-*.apk` | Older 32-bit ARM phones (~2015–2018). |
| `app-x86_64-*.apk` | Emulators and rare Intel tablets. |
| `app-universal-*.apk` | Fallback. Works everywhere, but is ~60 MB because it carries all three native libraries. |

GitHub downloads each Actions artifact as a **ZIP archive**. Extract it first,
then install one `.apk` file from inside; do not try to install the ZIP or the
entire set of per-ABI APKs. If unsure which architecture to choose, use the
universal APK.

To check your phone's ABI:

```bash
adb shell getprop ro.product.cpu.abi
# arm64-v8a  -> use app-arm64-v8a
# armeabi-v7a -> use app-armeabi-v7a
```

Without a cable: any "CPU-Z" / "Device Info" app shows it under *System → ABI*.

## Common install failures and their real causes

### Generic "App not installed"

Android shows this for several different failures. First install from ADB to get
the exact package-manager reason:

```bash
adb install -r path/to/the-downloaded.apk
```

A common cause is `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: another CloudVault
build is already installed but has a different signing certificate. This is
especially likely when replacing an APK downloaded from a different GitHub
Actions run: each hosted run gets a fresh debug keystore unless stable
release-signing secrets are configured. To replace it, uninstall CloudVault in
Android Settings and install the APK again. **Uninstalling erases local app
data** (credentials, settings, and the local index); Telegram files/channels are
not deleted. Don't uninstall until you are sure local data can be discarded.

Other package-manager codes are listed below.

If you can't use ADB, tell me the exact APK filename and phone model/Android
version, and whether CloudVault was already installed. Don't uninstall yet if
you need to preserve unsynced local organization data.

### `INSTALL_FAILED_INSUFFICIENT_STORAGE`

The universal APK plus its native libraries needs ~120 MB transiently. Use the
per-ABI APK (~20 MB) and make sure at least 200 MB is free.

### `INSTALL_FAILED_NO_MATCHING_ABIS`

You downloaded the APK for the wrong architecture. Use `arm64-v8a`, or the
universal APK.

### `INSTALL_FAILED_OLDER_SDK`

The device runs Android below 7.0 (API 24). CloudVault requires API 24 or newer.

### `INSTALL_PARSE_FAILED_NO_CERTIFICATES`

The download was truncated. Re-download the APK; do not use a partial file.

### Install works, then the app crashes immediately

Two independent startup paths are hardened for this:

- **Keystore / SQLCipher unavailable** — the database falls back to an
  unencrypted file rather than crashing, so the app still opens and you can see
  the error.
- **TDLib native library missing or incompatible** — the gateway reports
  `engineAvailable = false` instead of throwing at load time. Telegram-dependent
  browsing and uploads remain unavailable until a supported build is installed.

If it still crashes on launch, capture the reason:

```bash
adb logcat -b crash -d
```

### Play Protect blocks the install

"You may not have the latest version" or "Unsafe app blocked" is expected for any
self-signed sideloaded APK. Tap **More details → Install anyway**. This build is
signed with a debug key, which Play Protect does not recognise.

## Notes on signing

For local builds without signing configuration, and for CI runs without signing
secrets, the release variant falls back to the Android **debug keystore**. A new
GitHub Actions runner creates a new debug key each run, so APKs from separate
runs won't upgrade over one another. This is a common cause of Android's generic
"App not installed" message when replacing a prior build.

For repeatable upgrades, configure these repository Actions secrets with one
stable, privately-held keystore and its credentials:

- `CLOUDVAULT_SIGNING_KEYSTORE_BASE64`
- `CLOUDVAULT_SIGNING_STORE_PASSWORD`
- `CLOUDVAULT_SIGNING_KEY_ALIAS`
- `CLOUDVAULT_SIGNING_KEY_PASSWORD`

The workflow uses that key for release APKs when all four are set. Never commit
the keystore or put its passwords in source control/chat. If using the temporary
CI key, uninstall the previous copy before installing a different run's APK,
keeping in mind that uninstalling deletes local app data.
