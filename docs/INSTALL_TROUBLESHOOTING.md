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

To check your phone's ABI:

```bash
adb shell getprop ro.product.cpu.abi
# arm64-v8a  -> use app-arm64-v8a
# armeabi-v7a -> use app-armeabi-v7a
```

Without a cable: any "CPU-Z" / "Device Info" app shows it under *System → ABI*.

## Common install failures and their real causes

### "App not installed" / `INSTALL_FAILED_INVALID_APK`

Usually a **leftover package from a previous build** with a different signing key.
Uninstall the old copy first:

```bash
adb uninstall app.cloudvault.android
```

Then install fresh. If the old build was signed by a different machine, the keys
will never match and Android refuses the update.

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
  `engineAvailable = false` instead of throwing at load time. The app runs as a
  local vault until Telegram is reachable.

If it still crashes on launch, capture the reason:

```bash
adb logcat -b crash -d
```

### Play Protect blocks the install

"You may not have the latest version" or "Unsafe app blocked" is expected for any
self-signed sideloaded APK. Tap **More details → Install anyway**. This build is
signed with a debug key, which Play Protect does not recognise.

## Notes on signing

Release APKs are signed with the **debug keystore** (`signingConfig = debug`), so
they install on any device but cannot be published to Google Play and cannot be
upgraded over a build signed with a different key. If you distribute this app to
yourself only, that is fine — just always uninstall a previous copy if the key
ever changes, or keep using the same machine/workflow to build.
