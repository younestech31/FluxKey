# FluxKey — Roadmap and Delivery Gates

The roadmap is gate-based, not date-based. A phase is complete only when its acceptance criteria are evidenced in the repository or attached test report.

## Phase 0 — Product and security foundation

**Status:** Documented; implementation is progressing on feat/android-ime-spike.

Deliverables:
- Product brief and scope.
- Threat model with explicit in-scope and out-of-scope attackers.
- Android IME architecture and data-flow design.
- Security/privacy baseline.
- Test strategy and release checklist.
- Agent/contributor rules and decision records.

Exit gate:
- Product owner accepts the threat boundary, languages, Android minimum API proposal, and MVP usability trade-off.
- No implementation starts by assuming the keyboard prevents every camera or AI attack.

## Phase 1 — Android IME technical spike

Objective: prove the system integration before building the full keyboard.

Deliverables:
- Minimal Android app with a launcher/setup screen.
- Minimal InputMethodService registered with Android.
- IME metadata and correct system binding.
- Minimal test keyboard that commits one known character to a focused input field.
- Instructions/screenshots for enabling and switching the IME.
- A sample host/test activity containing text, numeric, password, phone, and multiline fields.

Exit gate:
- Install/uninstall and enable/disable work on the reference devices.
- Android can select FluxKey and the test keyboard can type into the sample app.
- No unexpected manifest permissions.
- No input contents are logged or stored.

## Phase 2 — Randomization engine

Objective: implement the privacy core independently from Android views.

Deliverables:
- Immutable key-slot and keyboard-layout models.
- SecureRandom provider in production.
- Fisher-Yates generator with injected test source.
- Numeric 0–9 layout.
- Alphabetic layout permutation.
- Session coordinator: fresh mapping at keyboard-visible start, stable during active session, cleared at finish.
- No layout persistence.

Exit gate:
- Property tests prove bijection, complete symbol coverage, action-key isolation, no invalid mapping, session freshness, and anti-repeat behavior.
- Production random source is verified by code review.
- No fixed-layout fallback can silently activate in privacy mode.

## Phase 3 — Functional keyboard MVP

Objective: deliver useful Arabic/French/English typing and numeric entry.

Deliverables:
- Random numeric keypad.
- English QWERTY, French AZERTY, and Arabic layouts.
- Shift/case, delete, space, enter/editor action, language switch, numeric/symbol switch.
- Password-specific profile with no suggestions, no autocorrect, no learning.
- Correct RTL rendering and Unicode-safe deletion.
- Accessible key labels and touch targets.

Exit gate:
- Integration tests pass across supported editor types.
- Arabic/French/English output verified against expected strings.
- Backspace handles supplementary Unicode code points correctly.
- No text-context inspection is introduced.

## Phase 4 — Setup, settings, privacy, and reliability

Objective: make installation and daily use understandable and dependable.

Deliverables:
- Setup wizard explaining how to enable FluxKey in Android settings.
- Settings for language, theme, keyboard size/height, and default profile.
- Privacy disclosure and limitation notice.
- Clear path to Android's input-method settings.
- Safe fallback and switch-back instructions.
- OEM and accessibility compatibility fixes.

Exit gate:
- New user can enable, use, and switch away from FluxKey without undocumented steps.
- TalkBack and display/font scaling are tested.
- No keyboard crash or text loss in the defined device/editor matrix.

## Phase 5 — Defensive evaluation and red-team validation

Objective: demonstrate whether randomization measurably helps for the declared threat model.

Deliverables:
- Fixed-layout baseline and FluxKey randomized condition.
- Reproducible test protocol using synthetic text/secrets only.
- Hands-visible, screen-hidden recording condition.
- Separate screen-visible control condition to document the limitation.
- Automated or expert inference evaluation with blinded ground truth.
- Usability comparison for typing speed, error rate, and completion time.
- Results report with sample, device, camera, model, and limitations.

Exit gate:
- The primary hands-visible/screen-hidden condition shows a pre-agreed meaningful reduction in inference accuracy over baseline.
- Results include confidence intervals and error analysis; no cherry-picking.
- Usability cost is acceptable or product scope is adjusted.
- No public quantitative claim until results are independently reviewed.

## Phase 6 — Release hardening and distribution

Objective: ship a trustworthy, supportable Android keyboard.

Deliverables:
- Release signing and reproducible build process.
- CI gates for tests, lint, manifest permissions, dependency review, and release artifact.
- Privacy policy matched to the actual binary and distribution process.
- Store listing with accurate claims and screenshots.
- Support/security contact and vulnerability-report process.
- Device compatibility statement and known limitations.
- Release checklist completed.

Exit gate:
- Security checklist is signed off.
- No unresolved critical/high security issue.
- Release APK/AAB merged manifest has no Internet permission.
- All user-facing security statements match the test evidence.

## Deferred roadmap (not part of MVP)

- Gesture/swipe typing.
- Predictive text and personalized dictionary.
- Voice input.
- Cloud synchronization, accounts, telemetry, or remote configuration.
- iOS, desktop, wearables, or cross-device keyboard.
- Per-keypress layout reshuffling (high usability risk; requires separate research and ADR).
- AI-powered features.
- Monetization, ads, or subscription infrastructure.

## Priority order

1. Prove Android IME lifecycle and compatibility.
2. Prove correct and unpredictable session randomization.
3. Build input basics and language layouts.
4. Prove no storage/network leakage.
5. Measure security benefit and usability cost.
6. Harden and distribute only after evidence supports the product claim.


## Phase 1 implementation tracking

The first implementation slice is documented in [PHASE_1_IME_SPIKE.md](PHASE_1_IME_SPIKE.md). It proves a native InputMethodService and InputConnection path only. It does not include randomization or production keyboard behavior. Phase 1 cannot be marked complete until CI and physical-device acceptance evidence are attached.
