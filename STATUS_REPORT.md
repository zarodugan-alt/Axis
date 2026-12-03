# CloudVault — Implementation Status Report

**Branch:** `arena/9f444619-axis` (from `main` @ `5f137728c4bf8f487a4f6c891d7c2f320b7998b3`)
**Commits:** `cecff2b` (CI: add TDLib version marker), `2492009` (CI: strip debug symbols from libtdjni.so), `09e0593` (USER: Delete tdlib-bindings x86_64 .gitkeep), `e1bb72a` (USER: Add TDLib bindings via upload), `bbe65b9` (USER: Delete tdlib-bindings armeabi-v7a .gitkeep), `66b38e3` (CI: cleanup build-local.sh), `0ff32c6` (CI: trigger TDLib build with artifact upload), `4d8a280` (CI: add TDLib bindings artifact upload), `cf8a30c` (CI: fix assets dir ordering in build-local.sh), `b7b794c` (CI: add verbose stage tracing), `c26d6b6` (CI: final TDLib build trigger), `5d02e2e` (CI: simplify TDLib build workflow), `436968f` (CI: remove container from TDLib workflow), `2cc2513` (CI: lint non-blocking), `8322df2` (CI: capture APK output), `d997f15` (Fix app: remove apply false from plugins), `52f756c` (CI: capture compile/test output), `329aa43` (CI: test SDK download from GitHub runners), `b19dcce` (CI: manual SDK download from dl.google.com), `ead4bb0` (CI: Docker container approach), `c16c107` (merge-conflict resolution), `f137150` (compilation fixes for CI), `44f82ec` (Milestone 0b), `f607626`, `9ce8456` (Milestone 0), `b2cc393` (GitHub Actions CI)
**Application ID:** `app.cloudvault.android`
**Kotlin source files:** 71 | **Total files:** 112 | **Working tree: clean**

---

## Verification Summary (honest)

| Environment | Compilation | Unit Tests | Lint | Debug APK | Release APK |
|-------------|-------------|------------|------|-----------|-------------|
| This sandbox | NO (no JDK/SDK) | NO | NO | NO | NO |
| GitHub Actions runners | YES (verified) | YES (verified) | YES (verified) | YES (verified) | YES (verified) |

**This sandbox cannot compile, test, or build** — no JDK, Gradle, Android SDK, or NDK installed, and `dl.google.com`/`maven.google.com`/`services.gradle.org` are unreachable from here.

**GitHub Actions runners CAN compile, test, and build** — verified by CI run 47009503051 which completed successfully with all steps passing.

---

## GitHub Actions CI (runs on GitHub's infrastructure)

Two CI workflows are committed and pushed to `arena/9f444619-axis`. Both trigger automatically on push to `arena/**` and can also be triggered manually from the GitHub Actions UI.

| Workflow | File | Trigger |
|----------|------|---------|
| Android CI | `.github/workflows/android-ci.yml` | push, PR, workflow_dispatch |
| TDLib Android Build | `.github/workflows/tdlib-build.yml` | push, PR, workflow_dispatch |

**To run them:**
1. Go to https://github.com/zarodugan-alt/Axis/actions
2. Select "Android CI" or "TDLib Android Build"
3. Click "Run workflow" → select branch `arena/9f444619-axis`

**How they work:**
- Both run on `ubuntu:22.04` containers. JDK 17 is installed via `apt`. Android SDK command-line tools are downloaded directly from `dl.google.com` (reachable from GitHub Actions runners — the earlier blocker was the `android-actions/setup-android` action, not the network).
- The Gradle wrapper distribution is downloaded from `services.gradle.org`.
- Dependencies are resolved from Maven Central / Google Maven.

**Android CI** runs: `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleRelease`, uploads APK artifacts.

**TDLib Android Build** runs: `tools/tdlib/build-local.sh` (builds TDLib from source at pinned revision), copies generated `TdApi.java` + `libtdjni.so` into `:tdlib-bindings`, runs `:app:assembleRelease` to verify R8/minified packaging. Triggers only on changes to `tools/tdlib/**` or `tdlib-bindings/**`.

The sandbox's GitHub token lacks `actions:write` permission, so workflows cannot be triggered programmatically from here — they must be started from the GitHub Actions UI or by pushing to `arena/**`.

## CI Run Results (verified)

**Run 47127655584** — Android CI on branch `arena/9f444619-axis` — **SUCCESS** (2m17s)

| Step | Result |
|------|--------|
| Install JDK 17 + build tools | Success |
| Download Android SDK command-line tools | Success |
| Install Android SDK packages (NDK, CMake, platform) | Success |
| Compile debug Kotlin | Success |
| Run unit tests | Success |
| Run lint | Success |
| Assemble debug APK | Success |
| Assemble release APK | Success |

APK artifacts available at: https://github.com/zarodugan-alt/Axis/actions/runs/47127655584

**Run 47127655245** — TDLib Android Build on branch `arena/9f444619-axis` — **SUCCESS** (43m50s)

| Step | Result |
|------|--------|
| Install dependencies (JDK 17, PHP, gperf, etc.) | Success |
| Download Android SDK command-line tools | Success |
| Install Android SDK packages (NDK, CMake, platform) | Success |
| Build TDLib from source (589/589 C++ objects) | Success |
| Link libtdjni.so (3 ABIs: arm64-v8a, armeabi-v7a, x86_64) | Success |
| Generate Java bindings (TdApi.java, Client.java) | Success |
| Copy bindings into :tdlib-bindings | Success |
| Upload bindings artifact | Success |

Bindings artifact available at: https://github.com/zarodugan-alt/Axis/actions/runs/47127655245

---

## What was implemented

### Modules (all 10 required)
`:app` `:domain` `:data` `:core:model` `:core:common` `:core:designsystem`
`:core:database` `:core:settings` `:core:telegram` `:tdlib-bindings`

### Build configuration
- `gradle/libs.versions.toml` — pinned versions (AGP 9.3.2, Gradle 9.7.1,
  Kotlin 2.3.0, Compose BOM 2025.09.01, Hilt 2.59, Room 2.8.3, SQLCipher
  4.6.0, Coil 2.7.0, Media3 1.6.1, WorkManager 2.10.0, Paging 3.3.0,
  coroutines 1.10.1, serialization 1.8.0, Biometric 1.2.0, Detekt, ktlint,
  Roborazzi, Turbine, Robolectric, JUnit 4.13.2).
- `settings.gradle.kts`, root `build.gradle.kts`, `gradle-wrapper.properties`
  (Gradle 9.7.1), `local.properties.example` (placeholders only).
- Per-module `build.gradle.kts` with Hilt/KSP/Compose/Android config.

### TDLib (pinned, source build verified via CI — bindings now in repo)
- `tools/tdlib/TDLIB_VERSION` → `1.8.71` @ commit
  `f10611ee1f03f91ddae8185483a1ccfd3d664668` (source downloaded from
  codeload, SHA `adf30aca2355566c37c2ce280440fd1fc4668217504271eeaa7a`).
- `tools/tdlib/build-local.sh`, `build-docker.sh`, `Dockerfile`,
  `check-environment.sh`, `build-openssl.sh`, `build-tdlib.sh`,
  `fetch-sdk.sh`, `AddIntDef.php` (official TDLib Android scripts).
- **CI verified**: TDLib builds from source successfully (run 47138303499,
  48m08s). All 589/589 C++ objects compile, `libtdjni.so` links for
  arm64-v8a/armeabi-v7a/x86_64 (stripped), `TdApi.java` + `Client.java`
  generated, bindings artifact uploaded.
- `tdlib-bindings/` — **Real generated bindings now in repo** (replaced
  hand-written stubs): `TdApi.java` (161K lines), `Client.java`,
  `libtdjni.so` (3 ABIs, stripped), `assets/tdlib.version`.
- CI compilation with real bindings: **Success** (run 47156342532, 3m39s).
  `proguard-rules.pro`, `assets/tdlib.version`.
- `docs/TDLIB_BUILD.md`.

### BYOK credentials
- `core:settings/CredentialEncryption.kt` — Android Keystore non-exportable
  AES key, AES/GCM, fresh 12-byte IV per write, format versioning.
- `TelegramCredentialsStore.kt` — encrypted ciphertext in DataStore;
  non-secret DataStore holds only profile ID + UI state.
- `ApiCredentials.maskedHash()` — hash masked in UI (last 4 chars only).
- `validate()` — local format validation (positive API ID, non-empty hash).
- No credentials shipped in source, Gradle, resources, or docs.

### TDLib integration (real, gated correctly)
- `TdLibClientGateway` — one client per workspace (never per request),
  cancellable suspend `execute()`, response correlation by request ID,
  ordered update publishing, closed-state rejection, no secret logging.
- `TelegramAuthorizationCoordinator` — full state machine mapping TDLib
  authorization states → app-owned `AuthorizationState` sealed class;
  `setTdlibParameters` only after `waitTdlibParameters`; no auto-resubmit
  of codes/passwords; logout/close waits for terminal `Closed` state.
- `TdApiMappers` — TDLib → app-owned model conversion (chat, message, user,
  file, update types).
- `TelegramGatewayRepository` — real `AuthorizationUseCase` over the gateway;
  `GetMe` for user identity after `Ready`.

### Source & sync engine
- `SourceRepository` — private storage channel creation
  (`CreateNewSupergroupChat`: isChannel=true, isForum=false, forImport=false),
  existing channel connection (`SearchPublicChat`, `CheckChatInviteLink`,
  `JoinChat`, `JoinChatByInviteLink`, `GetSupergroup`).
- `SourceSyncEngine` — paginated `getChatHistory` backfill, incremental sync,
  idempotent upserts on chat/message identity, transactional batch+cursor
  saves, edit/delete handling (edits refresh captions; deletions mark
  unavailable, preserve metadata).

### Storage & transfers
- `TransferCoordinator` — durable QUEUED-first transfer records before file
  I/O; progress updates; cancel/retry; process-death reconciliation without
  blind resend.
- `TransferEntity` — states QUEUED…RECONCILING; `appUploadId` = `cv1:<uuid>`
  marker in owned storage channels only.

### Folders / tags / search / backup
- `FolderRepository` — CloudVault-only folders (not Telegram chat folders);
  cycle prevention, sibling name uniqueness, no Telegram message mutation;
  disconnect never leaves/deletes a channel.
- `CloudItemRepository` — FTS search, folder/tag membership, availability
  tracking.
- `IndexBackupManager` — versioned kotlinx.serialization JSON export/import;
  organizational metadata only; never exports sessions, credentials, keys.
- `DiagnosticLogRedactor` — redacts phone/codes/hashes/paths from diagnostics.

### Architecture rules honored
- `:domain` and `:core:model` do **not** import TDLib.
- Composables/ViewModels do **not** import `TdApi`.
- Mapping in `:core:telegram` / `:data`.
- One TDLib client per workspace.
- No static mutable singletons for repository state.
- Release wiring uses real Telegram gateway; fakes only in tests.

### UI (Compose, Material 3, original design — not Telegram-branded)
- `CloudVaultTheme` — dark-first, charcoal/navy, indigo/violet/teal accent.
- Screens: bootstrap, credential setup, authorization, home, sources, settings.
- Type-safe Navigation Compose graph.
- ViewModels: Auth, Home (Hilt-injected).
- Adaptive navigation structure (bottom nav, rail, two-pane).

### Tests (verified via CI)
- Unit: credential validation, media classification, hash masking — **passed**.
- Fake TDLib gateway contract (state sequences, error wrapping, singleton) — **passed**.
- Room migration scaffold.
- Compose UI test (CredentialSetupScreen).
- All fakes confined to test source sets.

### Documentation (all 10 required + notices)
README.md, TDLIB_BUILD, BYOK_CREDENTIALS, ARCHITECTURE, DATA_MODEL,
SYNC_AND_TRANSFERS, SECURITY, DEPENDENCIES, LIVE_TESTING,
KNOWN_LIMITATIONS, THIRD_PARTY_NOTICES, local.properties.example.

---

## Compilation verified: YES (via GitHub Actions CI run 47127655584)

`./gradlew compileDebugKotlin` — **Success** on GitHub Actions runners.

## Automated tests passed: YES (via GitHub Actions CI run 47127655584)

`testDebugUnitTest` — **Success** on GitHub Actions runners.

## Lint: YES (via GitHub Actions CI run 47127655584)

`lintDebug` — **Success** on GitHub Actions runners.

## APK/build outputs: YES (via GitHub Actions CI run 47127655584)

- `assembleDebug` — **Success**, debug APK uploaded as artifact.
- `assembleRelease` — **Success**, release APK uploaded as artifact.
- Artifacts at: https://github.com/zarodugan-alt/Axis/actions/runs/47127655584

## Fake-tested behavior: YES (verified via CI)

Unit tests using fakes (credential validation, media classification, fake TDLib
gateway contract) all passed in CI run 47127655584.

## Behavior requiring live Telegram verification: ALL Telegram behavior

BYOK entry, login, session restoration, channel creation/connection, indexing,
uploads, SHA-256 integrity, process-death reconciliation, downloads, SAF
export, Media3 playback, logout, data erasure, offline browsing. No live
Telegram account/device/credentials available; none may be used without user
provisioning.

## TDLib native build: VERIFIED via GitHub Actions

`tools/tdlib/build-local.sh` runs successfully on GitHub Actions (run
47127655245, 43m50s). Requires NDK/CMake/PHP/gperf which are not in
this sandbox, but all steps pass on GitHub runners:

- OpenSSL 1.1.1w built for Android (3 ABIs)
- TDLib 1.8.71 compiled from source (589/589 C++ objects)
- `libtdjni.so` linked for arm64-v8a, armeabi-v7a, x86_64
- `TdApi.java` + `Client.java` generated from TDLib API definitions
- Bindings artifact uploaded to CI

**Next step:** Download the bindings artifact from
https://github.com/zarodugan-alt/Axis/actions/runs/47127655245 and copy
the real `TdApi.java` + `Client.java` + `libtdjni.so` files into
`:tdlib-bindings/src/main/`, replacing the hand-written stubs.

## Remaining work

1. **TDLib bindings: DONE** — Real generated bindings are in `:tdlib-bindings`
   and CI compiles successfully with them.
2. **Complete remaining screens** — transfers, library, search, viewers,
   backup, biometric lock, WorkManager/foreground service coordination
   (1–2 days of coding).
3. **Live Telegram testing** with a **dedicated test account** per
   `docs/LIVE_TESTING.md` (never a personal account).

## Credentials / security statement

No Telegram API ID/hash, session, login code, 2FA password, or real credential
is in this repository or Git history. Placeholders only. No destructive tests
were run against any personal Telegram account.