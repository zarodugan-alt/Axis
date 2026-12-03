#!/usr/bin/env bash
#
# CloudVault — Build TDLib for Android via Docker (reproducible route).
#
# Uses the official td/example/android Dockerfile pattern adapted to the pinned
# TDLib revision. Produces tdlib.zip (release) and tdlib-debug.zip containing
# the generated Java bindings and stripped native libraries.
#
# Prerequisites: Docker (not available in this sandbox).
#
# Usage:
#   cd tools/tdlib
#   ./build-docker.sh
#
# Output: tdlib/tdlib.zip and tdlib/tdlib-debug.zip (copy into :tdlib-bindings)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
TDLIB_VERSION="$(cat "$SCRIPT_DIR/TDLIB_VERSION")"

DOCKERFILE="$SCRIPT_DIR/Dockerfile"
ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-23.2.8568313}"
OPENSSL_VERSION="${OPENSSL_VERSION:-OpenSSL_1_1_1w}"
TDLIB_INTERFACE="${TDLIB_INTERFACE:-Java}"
ANDROID_STL="${ANDROID_STL:-c++_static}"

log() { echo "[build-docker] $*"; }
fail() { echo "[build-docker] ERROR: $*" >&2; exit 1; }

command -v docker >/dev/null 2>&1 || fail "Docker is required for build-docker.sh"

log "Building TDLib $TDLIB_VERSION in Docker..."

docker build \
  --build-arg COMMIT_HASH="$TDLIB_VERSION" \
  --build-arg ANDROID_NDK_VERSION="$ANDROID_NDK_VERSION" \
  --build-arg OPENSSL_VERSION="$OPENSSL_VERSION" \
  --build-arg TDLIB_INTERFACE="$TDLIB_INTERFACE" \
  --build-arg ANDROID_STL="$ANDROID_STL" \
  --output "$REPO_ROOT/.tdlib-docker-out" \
  -f "$DOCKERFILE" \
  "$REPO_ROOT/tools/tdlib" \
  || fail "Docker build failed"

log "Docker build complete. Outputs in $REPO_ROOT/.tdlib-docker-out/tdlib/"
