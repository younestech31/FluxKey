# FluxKey — Product Brief

**Status:** Baseline proposal, ready for technical validation  
**Product category:** Privacy-focused Android keyboard / input method  
**Primary outcome:** Reduce the usefulness of finger-motion observations for inferring typed characters when the current keyboard layout is not visible to the observer.

## 1. Problem

A person recording a phone user may be able to infer typed content by tracking thumb/finger movements, touch positions, timing, repeated motion patterns, and language context. Research has demonstrated video-based keystroke inference and other observation channels. A static keyboard makes it easier to associate a recurring screen coordinate with a recurring character.

FluxKey changes the character-to-position mapping at the start of each keyboard-visible session. A position therefore does not have a stable character meaning across sessions.

## 2. Product proposition

> A keyboard whose character positions change whenever it opens, reducing the ability to infer typed text from finger movement alone.

This is a risk-reduction control, not a universal anti-keylogging system. The value proposition must always be described with the threat boundary in mind.

## 3. Target users and use cases

- People entering PINs or short numeric secrets in public places.
- People typing sensitive text while concerned about cameras observing their hands.
- Journalists, professionals, and users who want a local-only keyboard with no typing telemetry.
- Users who prefer a privacy mode over predictive typing and convenience features.

Primary flows:

1. User installs FluxKey and follows Android's system flow to enable/select it.
2. User opens a numeric field. FluxKey displays a fresh randomized digit arrangement.
3. User opens a text field. FluxKey displays the selected language profile with character keys permuted for this visible session.
4. User hides and reopens the keyboard. A new arrangement is generated.
5. User can switch back to the device's prior keyboard using Android settings at any time.

## 4. Product principles

1. **Privacy by construction:** no collection, storage, or transmission of typed content.
2. **Local-only first release:** no network connection, account, cloud, analytics, advertising, or remote configuration.
3. **Fresh mapping:** new permutation whenever the keyboard becomes visible for a new visible session.
4. **No hidden behavior:** onboarding explains that this is a third-party input method and that an IME can process everything typed through it.
5. **Small attack surface:** native Android IME APIs, minimal dependencies, minimal permissions.
6. **Truthful claims:** protect one defined observation channel; explain what remains exposed.
7. **Usable accessibility:** support TalkBack, large text, adequate touch targets, and RTL behavior without silently changing the privacy model.

## 5. Scope

### 5.1 First usable release (MVP)

- Android system IME implemented with InputMethodService.
- Randomized numeric keypad (digits 0–9).
- Randomized character keyboard for English QWERTY, French AZERTY, and Arabic layouts.
- Character keys shuffled across character-key slots; action keys remain stable.
- Fresh permutation on every keyboard-visible session; stable while that visible session remains active.
- No suggestions, autocorrect, next-word prediction, personalized learning, or key-history storage.
- Basic shift/case, delete, space, enter/editor action, language selection, and numeric/symbol mode switching.
- Simple setup activity, settings screen, privacy explanation, keyboard preview, and instructions to switch back to another IME.
- Offline operation; no INTERNET permission.
- Explicit handling of numeric, phone, text, password, and multiline editor types.
- Arabic RTL and French/English Latin rendering.

### 5.2 Later candidates (not MVP commitments)

- Additional language layouts.
- Optional user-controlled layout families (full permutation vs constrained permutation).
- Accessibility refinements informed by testing.
- Optional haptics, disabled by default and only after side-channel review.
- Independent security evaluation and public technical report.

### 5.3 Explicit non-goals

- iOS keyboard (separate platform and separate ADR).
- A screen shield, anti-camera film, screen recorder, or camera-blocking feature.
- A malware scanner, antivirus, anti-spyware tool, or device integrity product.
- A replacement for password managers, passkeys, Autofill, or multi-factor authentication.
- Voice input, swipe/gesture typing, AI suggestions, cloud synchronization, accounts, or social features.
- Protection when the attacker can clearly read the current on-screen layout and observe the touches.
- Protection on a rooted/compromised device or against a malicious keyboard/OS.

## 6. Functional requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-01 | Register as a system IME and be selectable in Android settings | P0 |
| FR-02 | Generate a fresh randomized digit layout on every visible session | P0 |
| FR-03 | Generate a fresh randomized letter layout for each supported language | P0 |
| FR-04 | Keep action keys semantically stable and separate from character slots | P0 |
| FR-05 | Commit entered characters through the current InputConnection | P0 |
| FR-06 | Delete by Unicode code point where supported; do not inspect surrounding text | P0 |
| FR-07 | Respect editor actions such as Done, Search, Go, Next, and Send | P1 |
| FR-08 | Detect editor input profile from EditorInfo metadata only | P0 |
| FR-09 | Provide settings for language and basic keyboard behavior only | P1 |
| FR-10 | Provide a visible route to Android IME settings and a safe fallback keyboard | P1 |
| FR-11 | Never save typed content or current randomized layout | P0 |
| FR-12 | Work without network access | P0 |

## 7. UX requirements

- The new layout must not change while the user is typing in one visible keyboard session.
- Reopening the keyboard must produce a different layout from the immediately preceding session in the current app process.
- The user must be shown a brief, non-alarming explanation that the keyboard is randomized for privacy and may be slower to learn.
- Numeric keys must be large and easy to tap; target minimum touch dimensions should follow current Android accessibility guidance.
- Function keys should remain predictable (delete, enter, shift, space, language/mode).
- The UI must visually distinguish character keys from actions without encoding the true meaning into hidden geometry.
- Arabic keyboard rendering must respect RTL direction while preserving correct character values.
- There must be no candidate strip that displays text inferred from the current input.

## 8. Quality attributes and measurable goals

- **Security:** no typed content stored/transmitted by FluxKey; no unexpected permissions; no layout mapping persisted.
- **Randomization:** each layout is a valid bijection of the permitted character set; all slots are eligible; no repeat of the immediately prior layout within one process.
- **Performance:** target a responsive key-to-commit path with p95 under 50 ms on the supported reference device set; validate empirically.
- **Reliability:** no keyboard crash or lost committed character during the defined device/input matrix.
- **Usability:** measure typing speed, correction rate, completion time, and user preference against a fixed-layout baseline. Set final acceptable trade-offs after baseline testing rather than pretending they are already known.
- **Accessibility:** keyboard is operable with TalkBack and large font/display settings; test real devices, not only previews.

## 9. Product success criteria

MVP is not successful merely because the layout changes. It must pass all of the following:

1. System IME works in representative text, numeric, phone, password, and multiline fields.
2. Arabic, French AZERTY, and English QWERTY profiles behave correctly.
3. Randomization property tests pass and layout state is never persisted.
4. Static security checks confirm no network permission and no typed-content logging/storage.
5. A controlled, opt-in red-team experiment shows a meaningful reduction in inference accuracy for the defined hands-visible / screen-hidden scenario compared with a fixed keyboard.
6. Users can understand the limitations and switch back to another keyboard.

## 10. Approved user-facing wording

**Use:** “FluxKey changes character-key positions each time the keyboard opens to make finger-motion-based typing inference harder when the keyboard layout is not visible.”

**Do not use:** “Unhackable,” “100% secure,” “stops all cameras,” “prevents all AI surveillance,” or “protects against every keylogger.”
