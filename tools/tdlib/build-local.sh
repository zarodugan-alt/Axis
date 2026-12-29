#!/usr/bin/env bash
#
# CloudVault — Build TDLib for Android locally (official JNI approach).
#
# Builds TDLib revision pinned in TDLIB_VERSION from source, using the official
# td/example/android build scripts, and copies the generated Java bindings and
# native libraries into the :tdlib-bindings Gradle module.
#
# Prerequisites (all must be installed on the build machine):
#   - Bash, curl, make, perl, php, gperf, tar, unzip, jar, javadoc, java (JDK 17)
#   - Android SDK with: ndk;23.2.8568313, cmake;3.22.1, build-tools;34.0.0, platforms;android-34
#   - ANDROID_SDK_ROOT and ANDROID_NDK_ROOT (or ndk dir under SDK)
#
# Usage:
#   cd tools/tdlib
#   ./build-local.sh
#
# Outputs:
#   tdlib/java/org/drinkless/tdlib/TdApi.java      -> :tdlib-bindings/src/main/java
#   tdlib/libs/{arm64-v8a,armeabi-v7a,x86_64}/libtdjni.so -> :tdlib-bindings/src/main/jniLibs/<abi>
#
# NOTE: This script cannot run in the current sandbox (no JDK/Android SDK/NDK/
# PHP/gperf, and dl.google.com is unreachable). Run it on a workstation with
# the Android SDK/NDK installed.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
TDLIB_VERSION="$(cat "$SCRIPT_DIR/TDLIB_VERSION")"
TDLIB_TARBALL="td-${TDLIB_VERSION}.tar.gz"
TDLIB_SRC_DIR="td-${TDLIB_VERSION}"
WORK_DIR="$REPO_ROOT/.tdlib-build"
BINDINGS_MODULE="$REPO_ROOT/tdlib-bindings"

ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}"
ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-23.2.8568313}"
ANDROID_API_LEVEL="${ANDROID_API_LEVEL:-16}"
ABIS="${ABIS:-arm64-v8a armeabi-v7a x86_64}"
TDLIB_INTERFACE="${TDLIB_INTERFACE:-Java}"
ANDROID_STL="${ANDROID_STL:-c++_static}"
OPENSSL_VERSION="${OPENSSL_VERSION:-OpenSSL_1_1_1w}"

log() { echo "[build-local] $*"; }

fail() { echo "[build-local] ERROR: $*" >&2; exit 1; }

echo "[build-local] STAGE: prerequisites check starting"

# ---------------------------------------------------------------------------
# 1. Check prerequisites
# ---------------------------------------------------------------------------
check_prerequisites() {
  log "Checking prerequisites..."
  for tool in bash curl make perl php gperf tar unzip jar javadoc java cmake ninja; do
    command -v "$tool" >/dev/null 2>&1 || fail "Missing required tool: $tool"
  done
  java -version >/dev/null 2>&1 || fail "Java (JDK 17) is required"
  [ -d "$ANDROID_SDK_ROOT" ] || fail "Android SDK not found at $ANDROID_SDK_ROOT (set ANDROID_SDK_ROOT)"
  [ -d "$ANDROID_SDK_ROOT/ndk/$ANDROID_NDK_VERSION" ] || fail "NDK $ANDROID_NDK_VERSION not found"
  [ -d "$ANDROID_SDK_ROOT/cmake/3.22.1" ] || fail "CMake 3.22.1 not found in SDK"
  [ -d "$ANDROID_SDK_ROOT/platforms/android-34" ] || fail "android-34 platform not found"
  log "Prerequisites OK."
}

# ---------------------------------------------------------------------------
# 2. Download TDLib source at the pinned revision
# ---------------------------------------------------------------------------
download_tdlib() {
  log "Downloading TDLib $TDLIB_VERSION..."
  mkdir -p "$WORK_DIR"
  cd "$WORK_DIR"
  if [ ! -f "$TDLIB_TARBALL" ]; then
    curl -sL -m 600 -o "$TDLIB_TARBALL" \
      "https://codeload.github.com/tdlib/td/tar.gz/$TDLIB_VERSION" \
      || fail "Failed to download TDLib source"
  fi
  rm -rf "$TDLIB_SRC_DIR"
  tar -xzf "$TDLIB_TARBALL"
  log "TDLib source extracted to $WORK_DIR/$TDLIB_SRC_DIR"
}

echo "[build-local] STAGE: copy scripts starting"

# ---------------------------------------------------------------------------
# 3. Copy official Android build scripts into the TDLib tree
# ---------------------------------------------------------------------------
copy_scripts() {
  log "Installing official Android build scripts..."
  cp "$REPO_ROOT/tools/tdlib/check-environment.sh" "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"
  cp "$REPO_ROOT/tools/tdlib/build-openssl.sh" "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"
  cp "$REPO_ROOT/tools/tdlib/build-tdlib.sh" "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"
  cp "$REPO_ROOT/tools/tdlib/fetch-sdk.sh" "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"
  cp "$REPO_ROOT/tools/tdlib/AddIntDef.php" "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"
  chmod +x "$WORK_DIR/$TDLIB_SRC_DIR/example/android/"*.sh
}

# ---------------------------------------------------------------------------
# 4. Build OpenSSL for Android (official script)
# ---------------------------------------------------------------------------
build_openssl() {
  log "Building OpenSSL $OPENSSL_VERSION for Android..."
  cd "$WORK_DIR/$TDLIB_SRC_DIR/example/android"
  ./build-openssl.sh "$ANDROID_SDK_ROOT" "$ANDROID_NDK_VERSION" openssl "$OPENSSL_VERSION" \
    || fail "OpenSSL build failed"
  log "OpenSSL built at $WORK_DIR/$TDLIB_SRC_DIR/example/android/openssl"
}

echo "[build-local] STAGE: build tdlib starting"

# ---------------------------------------------------------------------------
# 5. Build TDLib + generate Java bindings + native libs (official script)
# ---------------------------------------------------------------------------
build_tdlib() {
  log "Building TDLib ($TDLIB_INTERFACE interface) for ABIS: $ABIS"
  cd "$WORK_DIR/$TDLIB_SRC_DIR/example/android"
  ./build-tdlib.sh \
    "$ANDROID_SDK_ROOT" \
    "$ANDROID_NDK_VERSION" \
    openssl \
    "$ANDROID_STL" \
    "$TDLIB_INTERFACE" \
    "$ANDROID_API_LEVEL" \
    "$ABIS" \
    || fail "TDLib build failed"
  log "TDLib built at $WORK_DIR/$TDLIB_SRC_DIR/example/android/tdlib"
}

echo "[build-local] STAGE: install bindings starting"

# ---------------------------------------------------------------------------
# 6. Copy bindings + jniLibs into the Gradle module
# ---------------------------------------------------------------------------
install_bindings() {
  log "Installing bindings and native libs into :tdlib-bindings..."
  local src_java="$WORK_DIR/$TDLIB_SRC_DIR/example/android/tdlib/java/org/drinkless/tdlib/TdApi.java"
  local src_client="$WORK_DIR/$TDLIB_SRC_DIR/example/android/tdlib/java/org/drinkless/tdlib/Client.java"

  rm -rf "$BINDINGS_MODULE/src/main/java"
  mkdir -p "$BINDINGS_MODULE/src/main/java/org/drinkless/tdlib"
  cp "$src_java" "$BINDINGS_MODULE/src/main/java/org/drinkless/tdlib/TdApi.java"
  cp "$src_client" "$BINDINGS_MODULE/src/main/java/org/drinkless/tdlib/Client.java"

  rm -rf "$BINDINGS_MODULE/src/main/jniLibs"
  for abi in $ABIS; do
    local abi_dir="$BINDINGS_MODULE/src/main/jniLibs/$abi"
    mkdir -p "$abi_dir"
    local src_so="$WORK_DIR/$TDLIB_SRC_DIR/example/android/tdlib/libs/$abi/libtdjni.so"
    [ -f "$src_so" ] || fail "libtdjni.so not found for $abi"
    cp "$src_so" "$abi_dir/libtdjni.so"
    # Strip debug symbols to reduce artifact size (standard for release builds)
    strip --strip-unneeded "$abi_dir/libtdjni.so" || log "Warning: strip failed for $abi"
  done

  # Add a marker so the build can verify the pinned revision.
  mkdir -p "$BINDINGS_MODULE/src/main/assets"
  echo "TDLIB_REVISION=$TDLIB_VERSION" > "$BINDINGS_MODULE/src/main/assets/tdlib.version"

  log "Bindings and jniLibs installed."
}

# ---------------------------------------------------------------------------
# 7. Cleanup intermediate build dirs (keep the tarball for re-use)
# ---------------------------------------------------------------------------
cleanup() {
  log "Cleaning intermediate build directories..."
  rm -rf "$WORK_DIR/$TDLIB_SRC_DIR/build-*" || true
  log "Done."
}

check_prerequisites
download_tdlib
copy_scripts
build_openssl
build_tdlib
install_bindings
cleanup

log "TDLib Android build complete. Next: ./gradlew :app:assembleRelease"
log "Note: This script can also run in GitHub Actions via .github/workflows/tdlib-build.yml (triggered on push to tools/tdlib/** or tdlib-bindings/**)"
