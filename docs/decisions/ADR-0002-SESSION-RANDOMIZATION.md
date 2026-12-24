# ADR-0002: Cryptographically strong per-visible-session key permutation

- **Status:** Accepted as project baseline; validate through testing.
- **Date:** 2026-12-24

## Context

A static keyboard creates a stable relation between a character and its screen coordinate. FluxKey's primary goal is to make that relation change between sessions, so an observer who sees finger movement but cannot read the current labels cannot reuse a fixed coordinate map.

Reordering after every character could further disrupt a learned mapping but would make typing confusing and is not supported by the current product hypothesis.

## Decision

1. Generate a new key-to-slot mapping whenever the IME input view becomes visible for a new session.
2. Keep that mapping stable while the view remains visible.
3. Clear the mapping when the input view/session finishes.
4. Shuffle character symbols only; action keys stay in their predictable positions.
5. Use SecureRandom and Fisher-Yates.
6. Ensure the immediately previous layout is not repeated within the current process.
7. Never persist the mapping, seed, or mapping fingerprint.

## Alternatives considered

### Shuffle only the numeric keypad

Rejected as the only product behavior because it leaves alphabetic text entry exposed to fixed-layout coordinate inference. Numeric-only mode remains the first low-complexity spike and must be measured.

### Shuffle only within each row

Rejected as the default security behavior because it preserves substantial positional information. May be reconsidered as a usability mode only if tests demonstrate adequate protection.

### Shuffle all characters on every keypress

Deferred. It may reduce the lifetime of an observed mapping but creates severe usability and accessibility concerns and could itself create predictable timing/transition patterns. Requires separate research and ADR.

### Keep a fixed layout for familiar typing

Not the default privacy mode. A conventional layout may be offered as an explicitly labeled non-private compatibility mode only after product-owner approval; it must not be represented as protected mode.

## Consequences

- Users must learn a new character layout each time the keyboard opens.
- Stronger randomization may increase typing time and error rate; usability tests are mandatory.
- If a camera can read the current display, the current mapping is visible and the core defense no longer applies.
- Language/context and non-keyboard side channels may still support inference.
- Fresh mappings should reduce coordinate-map reuse but do not establish universal resistance to AI/video attacks.

## Validation

- Property tests verify permutation correctness and session rotation.
- Real-device lifecycle tests verify shuffle occurs on open, not during a visible session.
- Red-team testing compares randomized and fixed layouts under identical hands-visible/screen-hidden conditions.
- The product claim remains limited until independent evaluation supports a stronger statement.
