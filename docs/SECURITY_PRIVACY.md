# FluxKey — Security and Privacy Baseline

This document defines mandatory implementation and release controls. It is not a legal privacy policy; a final user-facing policy must be reviewed against the actual shipped binary and distribution requirements.

## 1. Core privacy promise

FluxKey processes a key press only to deliver the character/action the user selected to the currently focused application. FluxKey does not need to inspect existing text, predict text, retain text, or send text anywhere.

The target application receives the characters by design. Android, the target app, password managers, accessibility tools, and other software on the device remain separate trust domains.

## 2. Permissions

### Required

- No user-granted dangerous permissions are required for the MVP.
- The IME service must declare android:permission="android.permission.BIND_INPUT_METHOD" so Android controls who can bind it.

### Forbidden in the first release

Do not declare:

- android.permission.INTERNET
- Camera or microphone permissions
- Contacts, SMS, call log, phone state, location, or calendar permissions
- External storage/media permissions
- Accessibility service declarations
- Overlay permissions
- Usage access or notification listener permissions

If a future feature appears to need a permission, stop and create a security review and ADR before adding it.

## 3. Data inventory

| Data | Collected by FluxKey? | Stored? | Transmitted? |
|---|---:|---:|---:|
| Typed characters | Only transiently as the selected key action/output | No | No |
| PINs/passwords | Only transiently as selected output | No | No |
| Text before/after cursor | No | No | No |
| Clipboard | No | No | No |
| Touch coordinates/timing history | No | No | No |
| Current key layout | In memory while visible | No | No |
| Language/theme preferences | Yes | Local only | No |
| Crash or analytics events | No | No | No |
| Device identifiers | No | No | No |

## 4. Runtime controls

- No network stack or remote-service SDK in the runtime.
- No input-content logging. Never interpolate key values or committed text into log statements, exceptions, analytics, or crash reports.
- No text prediction, personalized learning, autocorrection, or user dictionary in MVP.
- No clipboard read/write.
- No capture of screenshots, audio, video, eye movements, motion sensors, or touch trajectories.
- Do not query the target field's text to implement deletion, selection, or suggestions.
- Do not persist keyboard mappings or session layouts.
- Clear active mapping references at the end of the visible input session.
- Avoid long-lived references to InputConnection or editor metadata after the corresponding session ends.
- Do not expose components or content providers unnecessarily.
- Keep the settings Activity private to the app unless the platform explicitly requires an exported entry point.

## 5. Manifest and build gates

CI must fail if:

1. Release merged manifest contains android.permission.INTERNET.
2. A permission outside the documented allowlist appears.
3. An exported component is introduced without a documented reason and test.
4. Any dependency adds an unexpected permission or network-capable SDK.
5. A release build includes debug-only logging or test hooks capable of recording input.

Add a machine-readable allowlist for manifest permissions when implementation begins. Review the merged release manifest, not only the source manifest.

## 6. Cryptographic randomness

- Use platform SecureRandom.
- Do not use Random, ThreadLocalRandom, Math.random(), time-based seeds, UUID-based shuffling, or hard-coded seeds for layout generation.
- Do not manually seed SecureRandom unless a future cryptographic design explicitly requires and reviews it.
- Use Fisher-Yates and verify implementation correctness with property tests.
- Inject a test random source only in unit tests; production construction must be explicit and auditable.

## 7. Third-party dependencies

For each added runtime dependency, record:

- Purpose and why platform APIs are insufficient.
- Maintainer and update cadence.
- Transitive dependencies.
- Manifest permissions and network behavior.
- License.
- Known vulnerabilities and release status.

Prefer Android platform APIs and a small dependency graph. Do not add analytics, advertisements, crash reporting, telemetry, remote config, AI inference, or cloud services in the first release.

## 8. Secrets and settings

- No authentication secrets, user accounts, or API keys exist in the MVP.
- Settings are not secrets and can use app-private local storage.
- Never store a PIN/password, current key mapping, layout seed, or text-derived value.
- Do not back up anything that could contain keyboard session state. Settings backup behavior must be reviewed before release.

## 9. Onboarding disclosure

Before a user enables FluxKey, explain plainly:

- It is a third-party keyboard and Android will route typed input through it.
- The app is designed to operate locally without sending typed content to FluxKey servers.
- The keyboard changes character positions on each opening.
- It may reduce usability and does not protect against a camera that can read the current screen, compromised devices, malicious apps/IMEs, or the target app itself.
- The user can change back to another keyboard using Android system settings.

Do not use misleading language such as “we can never see your keystrokes” without explaining the system IME trust boundary.

## 10. Security review checklist

Before every beta/release:

- Review source and merged manifest permissions.
- Review all third-party dependencies and update advisories.
- Search code for logging of key values, commitText payloads, text extraction APIs, and clipboard APIs.
- Verify no input content or layout mapping is stored in app files/preferences/database.
- Verify no network requests are possible from the app binary.
- Verify exported components and intent filters.
- Run tests for layout generation, session lifecycle, and editor-type handling.
- Inspect the release APK/AAB and its manifest.
- Test keyboard switching and safe fallback.
- Re-check all product wording against the threat model.

## 11. Incident response

If a release is found to log, store, or transmit entered content unexpectedly:

1. Stop distribution and pause rollout.
2. Reproduce and identify affected versions/data paths.
3. Remove or disable the behavior; do not silently patch without documenting scope.
4. Assess what data may have been exposed and applicable notification duties.
5. Publish a clear user advisory and remediation path where needed.
6. Add a regression test and update the threat model.

## 12. Reference standards and documentation

- [Android security checklist](https://developer.android.com/privacy-and-security/security-tips)
- [Android input method guide](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method)
- [Android SecureRandom](https://developer.android.com/reference/java/security/SecureRandom)
- [Android weak PRNG guidance](https://developer.android.com/privacy-and-security/risks/weak-prng)
