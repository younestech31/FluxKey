# ADR-0001: Android-first native IME using Kotlin

- **Status:** Accepted as project baseline; validate during Phase 1.
- **Date:** 2026-12-24

## Context

FluxKey must provide a keyboard that can be selected system-wide on a phone. A normal Activity or overlay cannot reliably replace the operating system's input method and would create unnecessary permissions and compatibility problems.

The product also handles highly sensitive user input. A small, native implementation is preferable to a large cross-platform runtime or remote service.

## Decision

1. Build Android first.
2. Implement the keyboard as an Android application containing a service derived from InputMethodService.
3. Use Kotlin as the primary language.
4. Use native Android Views for the IME keyboard UI in the first release.
5. Use a separate setup/settings Activity.
6. Keep the first release in a single app module and minimize dependencies.
7. Proposed minimum SDK is API 26, pending confirmation against the expected device population.
8. Do not build iOS or a backend in the MVP.

## Consequences

### Positive

- Uses Android's supported system input-method lifecycle.
- Can be selected and used across applications.
- Kotlin provides type safety and direct access to Android APIs.
- Native Views keep the service UI lightweight and avoid embedding an additional rendering runtime in the IME.
- A local-only architecture reduces data exposure and operational cost.

### Negative / trade-offs

- Android-specific implementation; iOS requires a separate design and has different system restrictions.
- IME lifecycle and OEM behavior require device testing.
- A third-party keyboard is part of the sensitive input path; user trust and transparent disclosure are essential.
- Native View accessibility and RTL behavior require deliberate implementation.

## Alternatives considered

- **WebView keyboard / HTML overlay:** rejected for the system keyboard; it is not the native system IME surface and increases attack surface.
- **Flutter/React Native:** rejected for the MVP because system IME integration and service lifecycle still require native Android glue, while introducing an unnecessary runtime layer.
- **Cross-platform from day one:** rejected until the Android security and usability model is proven.
- **Custom overlay:** rejected because it is not a proper replacement IME and typically requires overlay-related permissions.

## Validation

Phase 1 must prove service registration, enablement, text delivery, editor switching, and system lifecycle behavior on real devices. Revisit this ADR only if a platform constraint or measurable maintenance issue invalidates the decision.
