# FluxKey — Threat Model

**Status:** Initial threat model; must be revisited before public security claims and each major feature.

## 1. Security objective

Reduce the success of an observer who records a person's fingers/hands while the keyboard display itself is not readable, and who attempts to infer the typed characters from spatial finger motion and timing.

FluxKey does not promise to conceal all text entry or defeat every video inference method.

## 2. Assets

| Asset | Sensitivity | Desired property |
|---|---|---|
| Typed characters and secrets | Critical | FluxKey never stores or transmits them |
| Current key-to-position mapping | High | Exists only in memory while keyboard is visible |
| Language and keyboard preferences | Low/medium | Local storage only |
| Random generator state | High | Not exposed, hard-coded, or persisted |
| App/service integrity | High | Minimal components and dependencies |
| User trust | Critical | Accurate, comprehensible privacy claims |

## 3. Trust boundaries

1. Android system and IME framework.
2. FluxKey IME service and its in-memory keyboard session.
3. Target application receiving text through InputConnection.
4. Camera/video observer outside the device.
5. Other apps and services installed on the device.
6. Build/dependency/release pipeline.

FluxKey cannot control what the target application does with text after it receives the input.

## 4. Primary attacker model (in scope)

The attacker:

- Can record the user's hands and finger/thumb motion.
- Can observe touch locations, timing, and broad device orientation.
- Cannot clearly see or decode the active key labels/layout in the recorded video.
- Does not control the phone, Android OS, target app, or FluxKey process.
- May use computer vision, motion tracking, statistical models, and language context.
- May know that the user is using a randomized keyboard but does not know the current permutation.

### Primary mitigation

Generate a new permutation for character keys on every keyboard-visible session using a cryptographically strong random source. Do not preserve the mapping between sessions. Keep the layout stable only for the duration of one visible session so the user can type.

The benefit is that a finger coordinate does not have a stable character meaning across sessions. This makes training or inference that depends on a fixed coordinate-to-character map less reusable.

## 5. Out-of-scope / stronger attackers

| Attacker capability | Protected by randomization alone? | Reason |
|---|---|---|
| Camera clearly sees screen and labels | No | The current mapping can be read from the video |
| Screen recording, screenshots, screen mirroring | No | The visible layout and entered text may be directly observed |
| Compromised/rooted Android OS | No | The OS can inspect input, memory, or process behavior |
| Malicious or compromised keyboard/IME | No | An IME is itself in the trusted input path |
| Target app records text | No | The target app receives the committed characters by design |
| Accessibility service with broad observation privileges | No guarantee | Accessibility can expose UI semantics and interaction |
| Eye-movement or gaze-based inference | Not established | Randomization may change gaze patterns, but this requires separate testing |
| Language-model/context-only guessing | Partial/uncertain | Context can narrow possibilities independent of key geometry |
| Shoulder surfing where labels are visible | No | This is direct visual observation |
| Hardware/OS side channels outside the IME | No guarantee | FluxKey does not control the system's other sensors/APIs |

Research such as “Towards a General Video-based Keystroke Inference Attack” and EyeTell demonstrates that inference can use different observation signals and assumptions. Therefore, the threat model must not assume that all attacks depend solely on a static keyboard map.

## 6. Threats and controls

| Threat | Control | Residual risk |
|---|---|---|
| Reuse of coordinate-to-character mapping | Fresh per-session permutation | Attacker may infer mapping from context or visible UI |
| Predictable shuffle | Android SecureRandom and Fisher-Yates | Platform implementation and coding errors still need testing |
| Mapping survives app restart | Never persist mapping; clear session state | Memory forensics on compromised device is out of scope |
| Accidental text telemetry | No analytics/crash SDK/network permission; code review | OS and target app remain outside FluxKey's control |
| Logs reveal secrets | No input values in logs; release logging policy | Third-party system logs are outside app control |
| Dependency introduces network behavior | Minimal dependencies, dependency review, manifest audit | Supply-chain risk cannot be reduced to zero |
| UX encourages false sense of safety | Onboarding and accurate claims | Users may still overestimate the protection |

## 7. Security design requirements

- Use SecureRandom without caller-supplied fixed seeds. Do not use java.util.Random, timestamps, UUIDs, or device identifiers as a security random source.
- Implement Fisher-Yates over the permitted character slots.
- Keep action keys (delete, enter, space, shift, language/mode) separate from the shuffle pool.
- Generate a new mapping when onStartInputView begins a new visible session.
- Keep the current mapping in memory only; do not save it in preferences, files, logs, saved state, backups, or analytics.
- Clear layout references on onFinishInputView and onFinishInput.
- Do not request or inspect the text currently in the target field.
- Do not use clipboard APIs, accessibility services, overlays, screen capture, or sensors.
- Do not declare INTERNET permission in the release manifest.
- Keep suggestions, auto-correction, personalized learning, and input history out of the first release.

## 8. Entropy is not a security guarantee

For a fully shuffled 10-digit keypad there are 10! possible layouts (about 21.8 bits of permutation choice). For 26 fully shuffled letter slots there are 26! possible layouts (about 88.4 bits). These are combinatorial counts, not measured attack resistance. They do not account for visible labels, linguistic context, side channels, user adaptation, or model inference.

## 9. Security claim matrix

| Claim | Status |
|---|---|
| A new mapping is generated each time the keyboard opens | Intended product behavior; must be tested |
| FluxKey does not store typed text | Required by architecture; must be verified by code and tests |
| FluxKey does not send typed text to a server | Required by no-network design; verify manifest and dependencies |
| Randomization reduces fixed-layout coordinate reuse | Plausible design rationale; validate experimentally |
| Randomization prevents all video-based keystroke inference | **Not supported; do not claim** |
| Randomization protects when screen labels are visible | **Not supported; do not claim** |
| FluxKey protects against malware or a malicious OS | **Not supported; do not claim** |

## 10. Open questions before release

- How much does full alphabet permutation reduce inference accuracy under a modern video model?
- Does a constrained permutation preserve enough usability while retaining measurable protection?
- Can eye-gaze traces reveal typed symbols despite a changing keyboard?
- How do TalkBack and switch-access semantics affect the attack surface and user experience?
- Which Android editor types or OEM IME implementations require special handling?
- What is the minimum Android API level that can be supported without compromising reliability or maintainability?
