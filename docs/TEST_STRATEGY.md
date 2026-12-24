# FluxKey — Test Strategy

## 1. Test philosophy

FluxKey is a security-oriented keyboard. A UI demo, a successful build, or a visibly shuffled layout is not sufficient evidence. Tests must cover Android IME behavior, randomization invariants, data minimization, language correctness, accessibility, usability, and the actual inference threat model.

Never use real passwords, PINs, banking data, or private messages in research recordings. Use synthetic test strings and informed participants.

## 2. Unit tests

### Layout models and generator

- Every input symbol appears exactly once in the result.
- No non-character/action key enters the shuffle pool.
- Every eligible slot is assigned exactly once.
- Result mapping is a bijection (no omissions or duplicates).
- A new visible session produces a new mapping, including anti-repeat against the immediately previous mapping in the current process.
- A mapping stays constant while the current session is visible.
- End-of-session clears the active mapping.
- Empty/single-item/small-list edge cases do not crash.
- Arabic, Latin, accented French letters, digits, and symbol profiles preserve the correct output value.
- Tests inject a deterministic fake random source; production construction must use SecureRandom.

Statistical distribution tests may be useful as sanity checks, but they do not prove cryptographic quality. Cryptographic source selection and correct algorithm implementation are reviewed separately.

## 3. Android integration tests

Test with an internal host activity containing:

- Plain text.
- Numeric and decimal input.
- Phone input.
- Password and visible-password input.
- Email and URI input.
- Multiline notes.
- Fields with Done/Search/Go/Next/Send actions.
- Arabic RTL fields and mixed Arabic/Latin strings.
- Fields used with Autofill/password managers.

Validate:

- IME can be enabled and selected from Android system settings.
- Service starts and stops correctly.
- A new mapping appears on each show/reopen.
- Mapping does not change mid-session.
- Rotation, window resizing, multi-window, process recreation, and app switching do not silently create incorrect key semantics.
- Backspace, shift, language switching, and editor actions work correctly.
- Target app receives exactly the intended characters.

## 4. Device and OS matrix

Minimum test matrix proposal:

- AOSP/Pixel-like device on the minimum supported API.
- A current Android device on the latest stable Android release.
- Samsung One UI device.
- Xiaomi/HyperOS device.
- At least one low-memory or lower-performance device.
- Real tablet or large-screen device if included in the release statement.

The exact supported matrix must be published. Do not claim broad Android compatibility based on emulator tests alone.

## 5. Security and privacy tests

Automated CI checks:

- Merged release manifest has no INTERNET permission.
- No unapproved permissions.
- No unexpected exported services/receivers/providers/activities.
- No analytics, advertising, crash reporting, remote-config, or AI SDK dependencies.
- Dependency inventory and vulnerability scan are reviewed.
- Production code has no logging of typed values or committed text.
- Production code does not call text-extraction APIs or clipboard APIs.
- No layout mappings or input content exist in app-private files, databases, preferences, backups, or caches.
- No network requests occur during setup, typing, settings, or app idle tests.

Manual review:
- Inspect release APK/AAB and merged manifest.
- Review dependency graph and transitive permissions.
- Review all service intents and IPC.
- Review memory/session lifecycle and state clearing.
- Review privacy copy against shipped behavior.

## 6. Defensive video-inference experiment

### Goal

Measure whether FluxKey reduces character inference when the observer can see hand/finger motion but cannot read the active keyboard layout.

### Conditions

A. Fixed-layout baseline keyboard.  
B. FluxKey with a fresh randomized layout per visible session.  
C. Control condition in which the screen and labels are visible, to document that layout randomization alone is not intended to defeat direct visual observation.

Use the same device, participants, camera positions, text strings, lighting, and evaluation pipeline across conditions. Randomize condition order to reduce learning effects.

### Data handling

- Obtain informed consent.
- Use synthetic phrases and synthetic PINs only.
- Do not collect real credentials or personal messages.
- Store recordings in a controlled, access-limited research location.
- Define retention and deletion before collection.
- Do not ship collected video or typed ground truth inside the app.
- Publish only aggregate results unless participants explicitly agree to other use.

### Metrics

- Character Top-1 accuracy.
- Character Top-k accuracy.
- Exact PIN/sequence recovery rate.
- Character error rate (CER).
- Word error rate (WER) where applicable.
- Confidence calibration.
- Accuracy versus number of visible sessions.
- Accuracy versus whether the observer knows the app family but not the active permutation.
- Typing speed (words per minute), correction rate, and task completion time.

### Acceptance logic

Before testing, define the minimum meaningful reduction and sample-size approach. Compare FluxKey against the fixed baseline using confidence intervals and a pre-registered protocol. Do not choose the threshold after seeing results. If the effect is small, inconsistent, or offset by unacceptable typing errors, revise the product rather than inflate the claim.

### Interpretation guardrails

- A screen-visible failure is expected and must be disclosed.
- A successful limited experiment does not prove protection against gaze inference, all modern AI models, compromised devices, or every recording geometry.
- Red-team results must identify model/version, training assumptions, device, camera, view angle, and dataset composition.

## 7. Accessibility and usability tests

- TalkBack reads the correct current character/action for each key.
- Focus order matches visual order in RTL and LTR profiles.
- Touch targets remain usable with font/display scaling.
- High contrast and dark/light themes preserve labels.
- Users can switch layout language without losing text or changing key semantics.
- Measure first-session learning time and error rate.
- Compare randomized versus fixed keyboard typing performance.
- Confirm user can recover from accidental wrong language or mode.

## 8. Performance and reliability

- Measure key-down to committed-character latency; target p95 under 50 ms on reference hardware.
- Profile keyboard view creation and session permutation time.
- Test repeated show/hide cycles, rapid app switching, rotation, and process recreation.
- Verify no memory leak retains old mappings or editor connections.
- Run a prolonged typing test with synthetic text and check for crashes, dropped characters, and unexpected session resets.

## 9. Release blockers

Release is blocked by:

- Any evidence that FluxKey stores or transmits typed content.
- Unexpected Internet or sensitive permissions.
- A predictable or broken production randomization implementation.
- A fixed-layout fallback activated without clear user consent.
- Any P0/P1 crash or text-loss issue in supported editors/devices.
- Unsupported public claims or missing privacy disclosure.
