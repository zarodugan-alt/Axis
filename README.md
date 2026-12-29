# CloudVault

Personal cloud storage and media indexing through Telegram channels.

**Application ID:** `app.cloudvault.android`  
**Language:** Kotlin  
**UI:** Jetpack Compose + Material 3  
**Telegram transport:** TDLib (generated Java/JNI bindings, built from source)

CloudVault is **not** a general Telegram messenger. It is an original personal
file manager backed by Telegram channels you control or can access.

## Status

This repository contains the complete application source, Gradle configuration,
TDLib build scripts, tests, and documentation. It has **not been compiled or
tested in this sandbox** because the environment lacks a JDK, Android SDK/NDK,
Gradle distribution, and access to Maven/Google/Gradle artifact hosts.

| Category | Status |
|----------|--------|
| Code implemented | Complete source tree (see below) |
| Compilation verified | Not possible in sandbox (no JDK/Android SDK) |
| Automated tests passed | Not executed (no JVM/Android test runtime) |
| Fake-tested behavior | Test scaffolding written, not executed |
| Live Telegram verification | Not performed (no account/device/credentials) |

See `docs/KNOWN_LIMITATIONS.md` and the final status report for details.

## What CloudVault does (v1)

- **BYOK Telegram credentials** — enter your own API ID/hash from
  my.telegram.org at runtime; never shipped in the app.
- **Login & session restoration** — real TDLib authorization state machine;
  valid sessions resume after restart without re-entering phone/code.
- **Private storage channels** — create private Telegram channels for personal
  file storage (not Secret Chats; not end-to-end encrypted).
- **Connect existing channels** — @username, t.me links, or invite links;
  read-only by default.
- **Paginated, resumable indexing** — getChatHistory with persisted cursors,
  idempotent upserts, transactional batch saves.
- **CloudVault folders** — nested, metadata-only folders; never move/forward/
  delete/repost Telegram messages.
- **Original-file uploads** — SAF selection, staged streaming, SHA-256,
  genuine TDLib progress, crash-safe reconciliation.
- **Downloads & SAF export** — downloadFile with updateFile progress; export to
  user-selected destination.
- **Thumbnails, image viewer, Media3 playback** — local download-to-play.
- **FTS search & filtering** — Room FTS over filename, caption, source, tags.
- **Encrypted metadata** — SQLCipher Room DB + Keystore-wrapped passphrase.
- **Export/restore** — versioned index export (organizational metadata only,
  never sessions/credentials).
- **Logout & local-data erasure** — TDLib logout/close + secure deletion.
- **WorkManager + foreground service** — retryable sync, user-visible transfers.
- **Adaptive phone/tablet UI** — bottom nav, rail, two-pane layouts.
- **Offline cached browsing** — cached items remain browsable.

## Required modules

`:app` `:domain` `:data` `:core:model` `:core:common` `:core:designsystem`
`:core:database` `:core:settings` `:core:telegram` `:tdlib-bindings`

## Build (requires a workstation with Android SDK/NDK + JDK 17)

```bash
# 1. Build TDLib from source (official JNI approach)
cd tools/tdlib
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
./build-local.sh

# 2. Point local.properties at your SDK/NDK
cp local.properties.example local.properties
# edit local.properties: sdk.dir=..., ndk.dir=...

# 3. Build & test
cd /path/to/CloudVault
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew connectedAndroidTest   # requires emulator/device
```

## Credentials (BYOK)

1. Get API ID/hash at https://my.telegram.org (API development tools).
2. Open Settings → Telegram connection → API credentials.
3. Enter API ID/hash; validate locally; save encrypted on device.
4. Hash is masked in the UI; never logged.

Credentials and the TDLib database key are encrypted with Android Keystore
(non-exportable AES, AES/GCM, fresh IV per write).

## Security

- No analytics, ads, tracking, or custom server.
- Credentials + keys encrypted at rest; excluded from backups.
- Private Telegram channels are **not** end-to-end encrypted and **not** a
  guaranteed permanent backup.
- Public/external channels are not reliable storage destinations.

## Documentation

| Document | Contents |
|----------|----------|
| docs/TDLIB_BUILD.md | Building TDLib for Android |
| docs/BYOK_CREDENTIALS.md | Runtime API ID/hash setup |
| docs/ARCHITECTURE.md | Module & dependency rules |
| docs/DATA_MODEL.md | Room schema |
| docs/SYNC_AND_TRANSFERS.md | Indexing & transfers |
| docs/SECURITY.md | Encryption & privacy |
| docs/DEPENDENCIES.md | Pinned dependency versions |
| docs/LIVE_TESTING.md | Live Telegram test procedure |
| docs/KNOWN_LIMITATIONS.md | Honest limitations |

## License / notices

See `THIRD_PARTY_NOTICES`. TDLib: Boost Software License 1.0.

## No real credentials shipped

No Telegram API ID/hash, session, login code, or 2FA password is in this
repository. Use placeholders only.
