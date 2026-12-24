# Phase 1 — Android IME Technical Spike

**Status:** CI passed (Run #11); physical-device validation is pending.  
**Branch:** feat/android-ime-spike

## Objective

Prove that FluxKey is a genuine Android system input method before implementing randomized layouts or a full keyboard.

## What this spike contains

- Native Android application module using Kotlin and Android Gradle Plugin.
- A system IME service: FluxKeyInputMethodService.
- Android IME service registration protected by android.permission.BIND_INPUT_METHOD.
- Setup screen linking to Android input-method settings and the keyboard picker.
- A host test pad with plain-text, numeric, phone, password, and multiline fields.
- One temporary F button that sends a single test character through the current InputConnection.
- An offline manifest contract check and GitHub Actions build workflow.
- No INTERNET or dangerous permissions.

## Pinned build baseline

| Component | Version |
|---|---|
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| JDK | 17 |
| Compile SDK | Android API 37.0 |
| Target SDK | Android API 37 |
| Build Tools | 36.0.0 |
| Minimum SDK | API 26 (provisional; validate device distribution) |
| Kotlin | AGP built-in Kotlin support |

Android SDK publishes API 37 under `platforms;android-37.0`. The app declares the matching compile SDK with `compileSdk { version = release(37) { minorApiLevel = 0 } }`; the workflow installs that exact package. AGP 9.4.0 supports API 37, Gradle 9.6.0, Build Tools 36.0.0, and JDK 17.

AGP 9 provides built-in Kotlin support; this project therefore does not apply the separate org.jetbrains.kotlin.android plugin. See the official [migration guide](https://developer.android.com/build/migrate-to-built-in-kotlin).

## Build commands

~~~bash
./gradlew --version
./gradlew :app:assembleDebug
./gradlew :app:lintDebug :app:testDebugUnitTest
python3 tools/verify_manifest_contract.py
~~~

Debug APK output:

app/build/outputs/apk/debug/app-debug.apk

The first build needs internet access to download the pinned Gradle distribution, Android SDK platform, and Android Gradle Plugin. The installed app itself has no Internet permission.

## Manual validation procedure

1. Install the debug APK on a supported Android device.
2. Open FluxKey.
3. Tap Open keyboard settings and enable FluxKey.
4. Return to FluxKey and open the test pad.
5. Tap the plain-text field.
6. Open the keyboard picker and select FluxKey.
7. Confirm the FluxKey test keyboard appears.
8. Tap F — send test character.
9. Confirm the focused field receives the letter F.
10. Repeat for numeric, phone, password, and multiline fields. The spike only proves service startup and InputConnection delivery; it does not implement specialized layouts for these field types.
11. Switch back to the user's previous keyboard and confirm the system remains usable.
12. Inspect the merged debug manifest and verify there is no Internet or dangerous permission.

## Acceptance gate

Phase 1 is complete only when:

- CI passes wrapper validation, manifest contract checks, debug build, lint, and unit-test tasks.
- FluxKey can be enabled and selected in Android input settings on at least one physical device.
- The test character is delivered to each representative host field.
- Hide/show and app switching do not crash the IME.
- No typed content is logged, stored, or transmitted by FluxKey.
- A test report records device model, Android version, build SHA, and outcomes.

## Explicit exclusions

This is not the randomized keyboard. It has no shuffling, final key layout, predictive text, autocorrection, swipe input, language profiles, or privacy-security effectiveness claim. Those belong to later roadmap phases.
