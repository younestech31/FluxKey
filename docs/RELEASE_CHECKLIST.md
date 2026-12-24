# FluxKey — Release Checklist

A release is not ready until every applicable item is checked and evidence is available.

## Product and UX

- [ ] Onboarding accurately explains that FluxKey is a third-party Android IME.
- [ ] Onboarding explains the threat boundary and limitations.
- [ ] User can enable FluxKey and select it from Android settings.
- [ ] User can switch back to a prior keyboard without losing system access.
- [ ] Arabic, French AZERTY, and English QWERTY output is verified.
- [ ] Numeric, phone, text, password, and multiline fields are tested.
- [ ] TalkBack, font scaling, RTL, and display scaling are tested.
- [ ] Keyboard does not change mapping mid-session.
- [ ] Reopening creates a fresh mapping.

## Security and privacy

- [ ] No typed text is stored, logged, or transmitted by FluxKey.
- [ ] No text surrounding the cursor is read.
- [ ] No clipboard access.
- [ ] No analytics, advertising, crash telemetry, cloud, account, or remote config SDKs.
- [ ] No Internet permission in the merged release manifest.
- [ ] No unexpected permissions or exported components.
- [ ] Production randomization uses SecureRandom + Fisher-Yates.
- [ ] Current layout exists only in memory and is cleared at session end.
- [ ] Dependency and license inventory reviewed.
- [ ] Release APK/AAB inspected.
- [ ] Threat model reviewed against actual implementation.

## Quality

- [ ] Unit tests pass.
- [ ] Instrumentation tests pass.
- [ ] Android lint passes or documented exceptions are reviewed.
- [ ] Device/OEM matrix passes.
- [ ] No critical/high defect remains.
- [ ] Performance and reliability targets are measured.
- [ ] Defensive video-inference experiment report is reviewed.
- [ ] Usability impact is documented.
- [ ] All public numerical security claims are supported by reproducible results.

## Distribution and operations

- [ ] Signing key is secured outside the repository and CI logs.
- [ ] Build is reproducible or deviations are documented.
- [ ] Versioning and release notes are prepared.
- [ ] Privacy policy matches shipped behavior and distribution requirements.
- [ ] Security contact and vulnerability-reporting path are published.
- [ ] Store listing avoids absolute security claims.
- [ ] Support instructions cover keyboard activation, switching, and disabling.
- [ ] Rollback/withdrawal procedure is understood.
