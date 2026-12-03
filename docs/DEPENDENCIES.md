# Dependencies

All versions are pinned in `gradle/libs.versions.toml`. This document records
the resolved versions used by CloudVault.

> **Verification note:** This sandbox cannot resolve dependencies (Maven
> Central, Google Maven, and Gradle distributions are unreachable), so the
> compatibility of every combination has not been resolution-verified here.
> Confirm with a real `./gradlew` build on a machine with the Android SDK/NDK
> and JDK 17.

## Build tooling

| Component | Version | Source |
|-----------|---------|--------|
| Gradle wrapper | 9.7.1 | services.gradle.org (blocked in sandbox) |
| Android Gradle Plugin (AGP) | 9.3.2 | Google Maven |
| Kotlin | 2.3.0 | JetBrains |
| Kotlin Symbol Processing (KSP) | 2.3.0 | JetBrains |
| Android desugar JDK libs | 2.1.4 | Google |
| Android build tools | 32.3.2 | Android SDK |

## AndroidX / Jetpack

| Component | Version |
|-----------|---------|
| activity-compose | 1.9.3 |
| appcompat | 1.7.0 |
| browser | 1.8.0 |
| compose BOM | 2025.09.01 |
| compose foundation | 1.8.0-alpha07 |
| compose material3 | (via BOM) |
| compose material3 adaptive | 1.1.0-rc01 |
| compose material3 adaptive-navigation | 1.3.0-alpha04 |
| compose material3 navigation suite | (via BOM) |
| compose runtime | (via BOM) |
| compose UI | (via BOM) |
| core-ktx | 1.15.0 |
| core-splashscreen | 1.0.1 |
| datastore | 1.2.0 |
| espresso | 3.6.1 |
| hilt-lifecycle-viewmodel-compose | 1.3.0-alpha02 |
| lifecycle | 2.10.0 |
| lint-gradle | 1.0.0-alpha03 |
| navigation | 2.8.5 |
| navigation3 | 1.2.0 |
| profileinstaller | 1.4.1 |
| savedstate-compose | 1.3.1 |
| test core | 1.7.0-rc01 |
| test ext (junit-ktx) | 1.3.0-rc01 |
| test rules | 1.7.0-rc01 |
| test runner | 1.7.0-rc01 |
| tracing | 1.3.0-alpha02 |
| uiautomator | 2.3.0 |
| window-manager | 1.3.0 |
| work-runtime-ktx | 2.10.0 |

## Compose UI / media

| Component | Version |
|-----------|---------|
| Coil | 2.7.0 |
| Coil Compose | 2.7.0 |
| Media3 ExoPlayer | 1.6.1 |
| Media3 Common | 1.6.1 |
| Media3 Datasource | 1.6.1 |
| Biometric | 1.2.0 |
| Paging 3 | 3.3.0 |

## Database / DI / serialization

| Component | Version |
|-----------|---------|
| Room | 2.8.3 |
| Room Paging | 2.8.3 |
| SQLCipher for Android | 4.6.0 |
| Hilt | 2.59 |
| kotlinx.serialization JSON | 1.8.0 |
| kotlinx.datetime | 0.6.1 |

## Kotlin coroutines

| Component | Version |
|-----------|---------|
| kotlinx-coroutines-core | 1.10.1 |
| kotlinx-coroutines-android | 1.10.1 |
| kotlinx-coroutines-test | 1.10.1 |

## TDLib / native

| Component | Version | Source |
|-----------|---------|--------|
| TDLib | 1.8.71 | github.com/tdlib/td @ f10611ee1f03f91ddae8185483a1ccfd3d664668 |
| OpenSSL | OpenSSL_1_1_1w | github.com/openssl/openssl |
| CMake (TDLib build) | 3.22.1 | Android SDK |
| Android NDK | 23.2.8568313 | Android SDK |
| compileSdk / targetSdk | 34 | Android SDK |
| minSdk | 24 | — |

## Testing & static analysis

| Component | Version |
|-----------|---------|
| JUnit 4 | 4.13.2 |
| Robolectric | 4.16 |
| Turbine | 1.2.0 |
| Truth | 1.4.4 |
| Detekt | 1.23.0 |
| ktlint | 1.4.0 |
| Spotless | 8.3.0 |
| Roborazzi | 1.56.0 |
| Jacoco | 0.8.12 |
| Dependency Guard | 0.5.0 |
| Google OSS licenses plugin | 0.12.0 |

## Explicitly NOT used

Retrofit, custom Telegram REST client, Firebase, Telethon, Pyrogram, Python
service, custom backend, Bot API tokens, analytics, ads, tracking.

## License / notice

Third-party licenses are tracked in `THIRD_PARTY_NOTICES`. TDLib is distributed
under the Boost Software License 1.0.
