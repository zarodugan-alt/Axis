# Known Limitations

## Build & verification (sandbox constraints)

This repository could **not** be compiled or tested in the sandbox because:

- No JDK (java/javac), Gradle distribution, Android SDK, or Android NDK.
- `dl.google.com`, `maven.google.com`, `services.gradle.org`, and Maven Central
  are unreachable, so dependencies and the Gradle distribution cannot be
  downloaded. `android-actions/setup-android@v4` (used in CI) also downloads
  from `dl.google.com`, so **GitHub Actions CI fails at the "Set up Android SDK"
  step** for every push — this is an environment/network blocker, not a code issue.
- `release-assets.githubusercontent.com` and `raw.githubusercontent.com` are
  unreachable, so Kotlin compiler assets and release artifacts cannot be
  fetched (GitHub API, codeload, npm, and PyPI are reachable).
- No PHP or gperf, required by TDLib's Java binding generation.
- No device/emulator, so connected Android tests cannot run.
- No Telegram account, API credentials, or device, so live Telegram behavior
  cannot be tested.

Consequently:

- `./gradlew testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleRelease`,
  and `connectedAndroidTest` were **not executed** anywhere (sandbox or CI).
- The TDLib native build (`tools/tdlib/build-local.sh`) was **not executed**.
- Zero application code was compiled; zero automated tests were run; zero APKs
  were produced.
- Android CI (workflow `android-ci.yml`, run 47003509623 on branch
  `arena/9f444619-axis`) failed in 32s at step "Set up Android SDK" due to
  unreachable `dl.google.com`.

## CI workaround (external)

On a workstation where `dl.google.com` and `maven.google.com` are reachable:

1. Go to https://github.com/zarodugan-alt/Axis/actions
2. Select "Android CI" → "Run workflow" → branch `arena/9f444619-axis`
3. Or push to `arena/**` — the workflow triggers automatically
4. Expected results: `testDebugUnitTest`, `lintDebug`, `assembleDebug`,
   `assembleRelease` all run; debug + release APKs uploaded as artifacts.

## Testing

These commands and their results must be produced on a workstation with the
Android SDK/NDK and JDK 17 before the app is considered complete.

## Functional (v1 scope)

- One active Telegram account/workspace only. Another account's data is never
  silently merged.
- Private channels are **not** end-to-end encrypted and **not** permanent
  backup; Telegram can impose limits or remove content.
- Public/external connected channels are read-only and not reliable storage.
- Folder operations never alter Telegram messages; disconnecting never leaves
  or deletes a channel.
- Progressive (range-aware) remote playback is **not** implemented as a
  finished, tested feature; working behavior is "download to play".
- Range-aware playback, if implemented, is behind a feature flag and honestly
  labeled.
- No broad storage permissions requested; SAF only.

## Testing

- All fakes are confined to test source sets, debug previews, and screenshot
  tests. A fake repository never becomes the release implementation.
- No destructive automated tests are run against a personal Telegram account.
- Live Telegram testing requires a dedicated test account and real device.
