# Repository instructions for AI agents and contributors

Read these documents before changing implementation or product behavior:

1. README.md
2. docs/PRODUCT_BRIEF.md
3. docs/THREAT_MODEL.md
4. docs/ARCHITECTURE.md
5. docs/SECURITY_PRIVACY.md
6. docs/ROADMAP.md

## Product invariants

- FluxKey is an Android system IME, not an overlay, screen recorder, accessibility service, or per-app keyboard.
- The first platform is Android. Do not start an iOS port without a separate approved ADR.
- The core privacy property is fresh randomized character-key placement per keyboard-visible session.
- Use Android InputMethodService and InputConnection contracts.
- Use SecureRandom and a correct Fisher-Yates shuffle. Never use Random, Math.random(), timestamps, device identifiers, or a hard-coded seed for security-sensitive permutation.
- Never persist a live key-to-position mapping or a generated layout.
- Keep action keys (space, shift, delete, enter, language/mode switch) stable unless a tested design decision says otherwise. Shuffle character slots only.
- Do not read existing text, selected text, text before/after cursor, clipboard contents, contacts, or other app data. The product does not need them.
- Do not add typing history, suggestions based on captured input, personalized learning, analytics, ads, cloud sync, remote configuration, crash telemetry, account systems, or network calls.
- The release manifest must not request android.permission.INTERNET. Any proposed permission requires a documented security review and ADR.
- Never log typed characters, committed text, key values, PINs, passwords, field contents, or generated permutations.
- Clear session layout state when the input view finishes or the input session ends.
- Do not claim protection against screen-visible attacks, compromised devices, malicious apps/IMEs, accessibility capture, or all AI/video inference. Document residual risks.
- Do not disable Android Autofill or interfere with password managers. Do not claim that FluxKey replaces passkeys or a credential manager.

## Architecture boundaries

- InputMethodService owns Android IME lifecycle integration.
- InputProfileResolver reads only safe editor metadata such as EditorInfo.inputType and imeOptions.
- LayoutGenerator is pure logic apart from its injected secure random source.
- KeyboardLayoutCatalog defines language and key-slot profiles.
- KeyboardRenderer displays the provided layout and forwards semantic key actions.
- InputDispatcher translates semantic actions to the current InputConnection.
- Settings store preferences only, never entered text or layout mappings.
- Keep the keyboard service small, deterministic in behavior, and free of network-capable dependencies.

## Change discipline

- Implement only the next accepted ROADMAP slice; do not silently widen scope.
- Add or update tests for every behavioral change.
- Update architecture/security docs when a trust boundary or data flow changes.
- Keep dependencies minimal. Explain why each new runtime dependency is needed and review its permissions, network behavior, and transitive dependencies.
- Prefer small, reviewable pull requests. Never rewrite the default branch history.
- A green build is not proof of privacy. Run the security and red-team checks defined in docs/TEST_STRATEGY.md.
- Do not fabricate test results, user-study results, threat-model coverage, or security claims.
