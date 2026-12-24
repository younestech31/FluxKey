# FluxKey — Development Guide

## 1. Source-of-truth order

When documents conflict, resolve them in this order:

1. Accepted Architecture Decision Records (ADRs).
2. Threat model and security/privacy baseline.
3. Product brief.
4. Roadmap and test strategy.
5. Implementation details.

If implementation reveals a bad decision, propose an ADR change instead of silently changing the architecture.

## 2. Planned stack

- Android native application.
- Kotlin.
- Gradle Kotlin DSL.
- Android Gradle Plugin and Android SDK versions pinned to compatible stable releases at bootstrap.
- Native Android View-based IME UI.
- AndroidX only where it provides clear value; dependencies kept minimal.
- Unit tests plus Android instrumentation tests.
- GitHub Actions for CI when code exists.

Proposed minimum SDK: API 26, pending device-distribution validation. Use the latest stable compile/target SDK required at the time of implementation and release.

## 3. Repository layout

~~~text
.
├── AGENTS.md
├── README.md
├── docs/
│   ├── PRODUCT_BRIEF.md
│   ├── THREAT_MODEL.md
│   ├── ARCHITECTURE.md
│   ├── SECURITY_PRIVACY.md
│   ├── ROADMAP.md
│   ├── TEST_STRATEGY.md
│   ├── DEVELOPMENT.md
│   ├── RELEASE_CHECKLIST.md
│   └── decisions/
│       ├── ADR-0001-ANDROID-KOTLIN-IME.md
│       └── ADR-0002-SESSION-RANDOMIZATION.md
└── app/                         # created in Phase 1
    ├── build.gradle.kts
    └── src/
        ├── main/
        ├── test/
        └── androidTest/
~~~

## 4. Coding rules

- Kotlin code should use immutable models wherever possible.
- Keep randomization pure and deterministic under injected test randomness.
- Keep Android lifecycle code in the IME integration layer.
- Keep rendering independent from input dispatch.
- Use semantic key actions; the renderer must not directly mutate editor contents.
- Use Unicode-aware operations.
- Avoid global mutable state. Session state belongs to the service/coordinator lifecycle.
- No application logging of entered content, key values, PINs, passwords, or text context.
- Do not add a database for the MVP.
- Do not create network clients or declare Internet permission.

## 5. Pull request discipline

Every implementation PR should include:

- Which roadmap phase and acceptance criteria it addresses.
- Behavior summary and screenshots/video for UI changes.
- Tests added/updated and actual test results.
- Security/permission/dependency impact.
- Any doc/ADR updates.
- Explicit statement that no text logging/storage/network path was introduced, supported by review evidence.

Keep PRs narrow. Separate pure layout engine work from IME lifecycle work and UI polish.

## 6. CI baseline (once the app module exists)

Required jobs:

1. Gradle wrapper validation and dependency resolution.
2. Kotlin compile.
3. Unit tests.
4. Android lint.
5. Instrumentation tests on a supported emulator.
6. Release merged-manifest permission allowlist check.
7. Dependency vulnerability/license report.
8. Release build artifact verification.

Do not treat CI as proof against camera inference. That requires the separate experiment in the test strategy.

## 7. AI-agent operating rules

- Read AGENTS.md and the referenced docs before coding.
- Make a plan tied to one roadmap phase before a broad change.
- Do not modify product scope or security claims without updating the documents.
- Do not introduce speculative abstractions, frameworks, cloud infrastructure, or background services.
- Never add text prediction, suggestions, history, clipboard access, telemetry, network calls, or permissions as “standard keyboard features.”
- Do not mark work complete without running the relevant tests and reporting exact results.
- Report unresolved platform/OEM behavior instead of inventing certainty.


## Phase 1 pinned toolchain baseline (2026-12-24)

- Android Gradle Plugin: 9.4.0.
- Gradle Wrapper: 9.6.0, with the official distribution SHA-256 pinned in gradle/wrapper/gradle-wrapper.properties.
- JDK: 17.
- compileSdk: Android API 37.0, expressed as `compileSdk { version = release(37) { minorApiLevel = 0 } }`.
- SDK Manager platform package: `platforms;android-37.0` (API 37 is published with a minor-version suffix).
- targetSdk: 37; Build Tools: 36.0.0.
- Android 18 is a preview and is not the release target.
- minSdk: 26, provisional until device-distribution evidence is reviewed.
- Kotlin uses AGP built-in Kotlin support; do not add the separate org.jetbrains.kotlin.android plugin.
- The app has no runtime dependencies in Phase 1 and declares no INTERNET permission.
