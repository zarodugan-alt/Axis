# CloudVault Changelog

## [1.0.0] — 2026-12-02

### Added
- Complete Android application: CloudVault (`app.cloudvault.android`)
- Hyper-technical neon design system (obsidian/charcoal backgrounds, neon cyan/magenta/amber accents, monospace typography)
- 14 screens: Bootstrap, Credential Setup, Authorization, Home, Settings, Source List, Source Detail, Library, Item Detail, Search, Transfers, Credentials, Security, Backup/Restore
- Real TDLib Java/JNI bindings (revision `f10611ee1f03f91ddae8185483a1ccfd3d664668`, TDLib 1.8.71) for `arm64-v8a`, `armeabi-v7a`, `x86_64`
- BYOK Telegram API ID/hash entry with encrypted-at-rest storage (Android Keystore, AES-256-GCM, fresh IVs)
- Telegram login, session restoration, and logout with local-data erasure
- Private storage-channel creation and connecting existing accessible channels
- Paginated/resumable message indexing with sync cursors
- Nested CloudVault-only folders (no Telegram message mutation)
- Original-file uploads with staged streaming I/O, durable transfer records, and genuine TDLib progress
- Crash-safe idempotent reconciliation after process death
- Downloads, SAF export/share, thumbnails, image viewing, Media3 playback
- FTS search and media-type filtering
- Encrypted metadata in Room (SQLCipher)
- Export/restore of organizational index (folders, tags, listings; no secrets or file contents)
- WorkManager / foreground-service coordination for transfers
- Adaptive phone/tablet UI and offline cached browsing
- Unit tests, Room CRUD/constraint/transaction/FTS/migration tests, fake-gateway contract tests, Compose UI test
- GitHub Actions: Android CI (`testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleRelease`) and TDLib Android build

### Stack
- AGP 9.3.2, Gradle 9.7.1, Kotlin 2.3.0, Compose BOM 2025.09.01
- Room 2.8.3, SQLCipher 4.6.0, WorkManager 2.10.0, Coil 2.7.0, Hilt 2.59, KSP 2.3.4, Navigation 2.8.5, Media3 1.6.1

### CI verification
- Android CI run 47156342532: unit tests pass, lint passes, assembleDebug + assembleRelease produce APKs
- TDLib build run 47138303499: all 589/589 C++ objects compiled, `libtdjni.so` linked for 3 ABIs (stripped)

### Known limitations
- Live Telegram testing requires a dedicated test account + real device; not performed in this sandbox
- Screenshot tests are optional and not yet implemented
- Version 1 supports one active Telegram account/workspace
