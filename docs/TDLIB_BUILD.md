# TDLib Android Build

CloudVault uses real TDLib for Telegram transport. TDLib is **pinned to an exact
revision**, built from source with the official Android/JNI approach, and paired
with Java bindings generated from the **same revision**. No third-party prebuilt
TDLib binary is ever used.

## Pinned revision

- File: `tools/tdlib/TDLIB_VERSION`
- Revision: `1.8.71` (commit `f10611ee1f03f91ddae8185483a1ccfd3d664668`)
- Source: `https://github.com/tdlib/td`
- License: Boost Software License 1.0

## Build scripts

| Script | Purpose |
|--------|---------|
| `tools/tdlib/build-local.sh` | Build TDLib from source on a Linux workstation |
| `tools/tdlib/build-docker.sh` | Build TDLib via Docker (reproducible) |
| `tools/tdlib/Dockerfile` | Docker image for the build |
| `tools/tdlib/TDLIB_VERSION` | Pinned commit SHA |

## Prerequisites (build machine)

The build machine must have:

- Bash, curl, make, perl, **php**, **gperf**, tar, unzip, jar, javadoc
- **JDK 17** (`java`, `javac`, `javadoc`)
- Android SDK with:
  - NDK `23.2.8568313`
  - CMake `3.22.1`
  - build-tools `34.0.0`
  - platform `android-34`
- `ANDROID_SDK_ROOT` set (e.g. `$HOME/Android/Sdk`)

These match the versions required by TDLib's official Android example
(`td/example/android/README.md` at the pinned revision).

## How to build

```bash
cd tools/tdlib
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
./build-local.sh
```

What `build-local.sh` does:

1. Checks prerequisites.
2. Downloads TDLib source at the pinned commit from codeload.github.com.
3. Copies the official Android build scripts (`check-environment.sh`,
   `build-openssl.sh`, `build-tdlib.sh`, `fetch-sdk.sh`) into the TDLib tree.
4. Builds OpenSSL `OpenSSL_1_1_1w` for Android (official script).
5. Builds TDLib with the Java/JNI interface, generating:
   - `tdlib/java/org/drinkless/tdlib/TdApi.java` (generated bindings)
   - `tdlib/java/org/drinkless/tdlib/Client.java`
   - `tdlib/libs/{arm64-v8a,armeabi-v7a,x86_64}/libtdjni.so`
6. Installs bindings + jniLibs into the `:tdlib-bindings` Gradle module.

### Docker route

```bash
cd tools/tdlib
./build-docker.sh
```

Outputs `tdlib.zip` / `tdlib-debug.zip` with bindings + stripped native libs.

## What gets packaged

The `:tdlib-bindings` module contains:

- `src/main/java/org/drinkless/tdlib/TdApi.java` — generated from the pinned
  `td_api.tl` scheme at the pinned revision.
- `src/main/java/org/drinkless/tdlib/Client.java` — TDLib Java client.
- `src/main/jniLibs/<abi>/libtdjni.so` — native JNI library for arm64-v8a,
  armeabi-v7a, x86_64.
- `src/main/assets/tdlib.version` — records the pinned revision.
- `proguard-rules.pro` — R8 rules for the JNI bindings.

The application loads `libtdjni.so` via `System.loadLibrary("tdjni")` in
`Client`. The Java binding/native library pair **must** come from the same
TDLib revision — never mix bindings from one revision with native binaries from
another.

## ProGuard / R8

`tdlib-bindings/proguard-rules.pro` keeps the `org.drinkless.tdlib` classes
and native methods. Release/minified builds are verified with R8.

## Native smoke test

A small smoke test (in `:tdlib-bindings` or `:app` androidTest) verifies:

1. `System.loadLibrary("tdjni")` succeeds.
2. `Client` is created and a harmless request (`GetOption("version")`) returns
   the TDLib version option.
3. The generated binding/native library pair works on Android.

This runs only on a device/emulator (connected test).

## Limitations in this sandbox

The sandbox cannot run this build: no JDK, Android SDK/NDK, PHP, or gperf are
installed, and `dl.google.com` / `services.gradle.org` are unreachable. The
scripts are written and reviewed against the official TDLib Android example but
cannot be executed here. They must be run on a workstation with the Android
SDK/NDK installed.

## Verification command (on a proper build machine)

```bash
./tools/tdlib/build-local.sh
./gradlew :app:assembleRelease      # verifies R8/minified packaging
./gradlew connectedAndroidTest      # runs the native smoke test on a device
```
