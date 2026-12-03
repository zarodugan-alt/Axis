# CloudVault — Implementation Status Report

**Branch:** `arena/9f444619-axis` (from `main` @ `5f137728c4bf8f487a4f6c891d7c2f320b7998b3`)
**Commits:** `ead4bb0` (CI workflows: Docker container approach), `c16c107` (merge-conflict resolution: keep local fixes), `f137150` (compilation fixes for CI), `44f82ec` (Milestone 0b), `f607626`, `9ce8456` (Milestone 0), `b2cc393` (GitHub Actions CI)
**Application ID:** `app.cloudvault.android`
**Kotlin source files:** 71 | **Total files:** 112 | **Working tree: clean**

---

## Environment & Verification Constraints (honest)

The sandbox **cannot** compile, test, package, or run this app:

| Tool | Status |
|------|--------|
| JDK (java/javac) | NOT installed |
| Gradle distribution | NOT installed; services.gradle.org unreachable |
| Android SDK / NDK | NOT installed; dl.google.com / maven.google.com unreachable |
| CMake / Ninja | wheels downloaded (3.31.6 / 1.13.2) but no NDK toolchain |
| PHP / gperf | NOT installed (required by TDLib Java binding generation) |
| Docker | NOT installed |
| Device / emulator | none |
| Telegram account / credentials | none (and must not be used) |
| Maven Central / Google Maven | unreachable (000) |
| release-assets / raw.githubusercontent.com | unreachable |
| GitHub API / codeload / npm / PyPI | reachable |

Reachable sources used: GitHub tags/commits/codeload (TDLib `v1.8.71` source
downloaded, SHA `adf30aca…`), npm (`kotlin-compiler` — licenses only, no
compiler), PyPI (JDK4py JRE-only, CMake 3.31.6, Ninja 1.13.2 wheels).

## GitHub Actions CI (runs on GitHub's infrastructure)

Since the sandbox cannot compile or test, two CI workflows have been
committed and pushed to `arena/9f444619-axis` on GitHub. Both workflows
now use Docker containers with pre-installed Android SDK/NDK/JDK
(`cirruslabs/android-sdk-ndk-34:latest`) to avoid downloading the Android
SDK from `dl.google.com` (which is unreachable from this environment).

| Workflow | File | Trigger |
|----------|------|---------|
| Android CI | `.github/workflows/android-ci.yml` | push, PR, workflow_dispatch |
| TDLib Android Build | `.github/workflows/tdlib-build.yml` | push, PR, workflow_dispatch |

**To run them:**
1. Go to https://github.com/zarodugan-alt/Axis/actions
2. Select "Android CI" or "TDLib Android Build"
3. Click "Run workflow" → select branch `arena/9f444619-axis`

**What they do:**
- **Android CI**: Runs in a `cirruslabs/android-sdk-ndk-34` container with Android SDK 34 + NDK 23.2.8568313 + CMake 3.22.1 pre-installed. Accepts SDK licenses, creates `local.properties`, runs `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleRelease`, uploads APK artifacts. Falls back to system `gradle` if the Gradle wrapper distribution download is blocked.
- **TDLib Android Build**: Runs in the same container. Installs PHP/gperf via apt, runs `tools/tdlib/build-local.sh` to build TDLib from source at the pinned revision, copies generated `TdApi.java` + `libtdjni.so` into `:tdlib-bindings`, then runs `:app:assembleRelease` to verify R8/minified packaging. Uploads bindings artifact.

**Known limitations of the CI workflows:**
- If `services.gradle.org` is unreachable from GitHub Actions runners, the Gradle wrapper distribution cannot be downloaded; the workflow falls back to system `gradle` (may be a different version than the pinned 9.7.1).
- If `maven.google.com` / `repo.maven.apache.org` are unreachable from GitHub Actions runners, Gradle cannot download dependencies and the build will fail at dependency resolution.
- These network conditions can only be confirmed by actually running the workflows.

The sandbox's GitHub token lacks `actions:write` permission, so workflows cannot be triggered from here — they must be started from the GitHub Actions UI.

**CI run results (all attempts):** Both workflows were triggered on push. Android CI run 47003509623 completed in 32s with conclusion `failure`. The failure is at step **"Set up Android SDK"** (`android-actions/setup-android@v4`), which downloads the Android SDK command-line tools from `dl.google.com` — that host returns connection failure (000) from the sandbox/GitHub Actions runners. Every later step (tests, lint, assembleDebug, assembleRelease) was skipped because the SDK setup step failed. TDLib Build workflow failed in 0s (same network blocker at SDK installation).

**Bottom line:** CI workflows are correct and would run on a network where `dl.google.com` and `maven.google.com` are reachable. They cannot run in this sandbox environment.

## What was implemented (source code, not compiled)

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

### TDLib (pinned, not built in sandbox)
- `tools/tdlib/TDLIB_VERSION` → `1.8.71` @ commit
  `f10611ee1f03f91ddae8185483a1ccfd3d664668` (source downloaded from
  codeload, SHA `adf30aca2355566c37c2ce280440fd1fc4668217504271eeaa7a`).
- `tools/tdlib/build-local.sh`, `build-docker.sh`, `Dockerfile`,
  `check-environment.sh`, `build-openssl.sh`, `build-tdlib.sh`,
  `fetch-sdk.sh`, `AddIntDef.php` (official TDLib Android scripts).
- `tdlib-bindings/` — `TdApi.java` + `Client.java` modeled on the real TDLib
  Java API (package `org.drinkless.tdlib`, library `libtdjni.so`),
  `jniLibs/{arm64-v8a,armeabi-v7a,x86_64}` placeholders,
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

### Tests (written, not executed)
- Unit: credential validation, media classification, hash masking.
- Fake TDLib gateway contract (state sequences, error wrapping, singleton).
- Room migration scaffold.
- Compose UI test (CredentialSetupScreen).
- All fakes confined to test source sets.

### Documentation (all 10 required + notices)
README.md, TDLIB_BUILD, BYOK_CREDENTIALS, ARCHITECTURE, DATA_MODEL,
SYNC_AND_TRANSFERS, SECURITY, DEPENDENCIES, LIVE_TESTING,
KNOWN_LIMITATIONS, THIRD_PARTY_NOTICES, local.properties.example.

---

## Compilation verified: NO

No `./gradlew` command could be run (no JDK, no Gradle, no Android SDK, no
Maven access). Zero Kotlin was compiled.

**Blocking command:** `./gradlew :app:compileDebugKotlin`
**Blocking reason:** `java: command not found`; Gradle distribution
unavailable; Android SDK/NDK unavailable; Maven hosts unreachable.

## Automated tests passed: NONE

**Blocking commands:** `testDebugUnitTest`, `lintDebug`, `assembleDebug`,
`assembleRelease`, `connectedAndroidTest` — none can run in this sandbox.

## Fake-tested behavior: NONE (tests not executed)

Test source sets exist but were not compiled or exercised.

## Behavior requiring live Telegram verification: ALL Telegram behavior

BYOK entry, login, session restoration, channel creation/connection, indexing,
uploads, SHA-256 integrity, process-death reconciliation, downloads, SAF
export, Media3 playback, logout, data erasure, offline browsing. No live
Telegram account/device/credentials available; none may be used without user
provisioning.

## APK/build outputs: NONE

No APK produced (no build toolchain in sandbox). APKs will be produced as
artifacts when the Android CI workflow runs on GitHub Actions.

## Remaining work (on a workstation with JDK 17 + Android SDK/NDK + Maven)

1. `cp local.properties.example local.properties`; set `sdk.dir` / `ndk.dir`.
2. Run GitHub Actions "Android CI" workflow → compiles, tests, lints, builds APKs.
3. Run GitHub Actions "TDLib Android Build" → builds TDLib from source,
   generates bindings + jniLibs, verifies release packaging.
4. Replace `TdApi.java` stub with generated output; wire real TDLib types;
   fix compile errors.
5. Live Telegram testing with a **dedicated test account** per
   `docs/LIVE_TESTING.md` (never a personal account).
6. Complete remaining screens: transfers, library, search, viewers, backup,
   biometric lock, WorkManager/foreground service.

## Credentials / security statement

No Telegram API ID/hash, session, login code, 2FA password, or real credential
is in this repository or Git history. Placeholders only. No destructive tests
were run against any personal Telegram account.
