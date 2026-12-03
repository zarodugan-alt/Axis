# Known Limitations

## Build & verification

**This sandbox cannot compile, test, or build** — no JDK, Gradle, Android SDK,
or NDK installed, and `dl.google.com`/`maven.google.com`/`services.gradle.org`
are unreachable from here.

**GitHub Actions runners CAN compile, test, and build** — verified by CI run
47009503051 on branch `arena/9f444619-axis` which completed successfully
with all steps passing (compile, unit tests, lint, assembleDebug,
assembleRelease).

**The `dl.google.com` blocker was sandbox-only.** It is NOT blocked from
GitHub Actions runners. The earlier CI failures were caused by the
`android-actions/setup-android@v4` action, not by network restrictions.
The current `.github/workflows/android-ci.yml` downloads the Android SDK
directly from `dl.google.com` using `wget`, which works on GitHub runners.

| Tool | Sandbox | GitHub Actions |
|------|---------|----------------|
| JDK 17 | NOT installed | Installed via apt |
| Android SDK / NDK | NOT installed | Downloaded from dl.google.com |
| Gradle distribution | NOT installed | Downloaded via Gradle wrapper |
| PHP / gperf | NOT installed | Installed via apt (TDLib build only) |
| Device / emulator | none | none (connected tests not run) |
| Telegram account / credentials | none | none (live testing not done) |

**Not yet executed anywhere:**
- TDLib native build (`tools/tdlib/build-local.sh`) — requires NDK/CMake/PHP/gperf.
  The TDLib Android Build workflow is committed and can be triggered from
  GitHub Actions.
- Connected Android tests (`connectedAndroidTest`) — no device/emulator.
- Live Telegram testing — no account, device, or credentials.

## CI workaround (external)

1. Go to https://github.com/zarodugan-alt/Axis/actions
2. Select "Android CI" → "Run workflow" → branch `arena/9f444619-axis`
3. Or push to `arena/**` — the workflow triggers automatically
4. Expected results: `testDebugUnitTest`, `lintDebug`, `assembleDebug`,
   `assembleRelease` all run; debug + release APKs uploaded as artifacts.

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