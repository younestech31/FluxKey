# FluxKey — Technical Architecture

**Status:** Proposed architecture baseline  
**Platform:** Android  
**Application model:** Native system input method (IME)

## 1. Architecture decisions at a glance

- Kotlin for the application and IME service.
- Android InputMethodService as the system integration point.
- Native Android View-based keyboard UI for predictable IME lifecycle and low overhead.
- A pure Kotlin layout engine independent from rendering.
- SecureRandom with Fisher-Yates for permutations.
- InputConnection for committing user-selected characters and editor actions.
- Local settings only; no server, analytics, telemetry, ads, or Internet permission.

## 2. Component architecture

~~~mermaid
flowchart TD
    A[Android Input Method Framework] --> B[FluxKeyInputMethodService]
    B --> C[InputProfileResolver]
    B --> D[KeyboardSessionCoordinator]
    D --> E[KeyboardLayoutCatalog]
    D --> F[LayoutGenerator]
    F --> G[SecureRandom]
    D --> H[KeyboardLayout]
    H --> I[KeyboardRenderer]
    I --> J[Semantic KeyAction]
    J --> K[InputDispatcher]
    K --> L[Current InputConnection]
    L --> M[Target App]
    N[Settings Activity] --> O[Local Settings Repository]
    O --> D
~~~

### Responsibilities

| Component | Responsibility | Must not do |
|---|---|---|
| FluxKeyInputMethodService | Android service lifecycle, current editor/input connection, attach keyboard view | Persist text or make network calls |
| InputProfileResolver | Map safe EditorInfo metadata to a keyboard profile | Read editor contents |
| KeyboardSessionCoordinator | Create/rotate and clear visible-session state | Persist a generated mapping |
| KeyboardLayoutCatalog | Define language layouts and action-key slots | Generate randomness |
| LayoutGenerator | Permute character values across slots | Render UI or access Android input |
| KeyboardRenderer | Display key labels, touch targets, RTL/accessibility semantics | Decide security policy or commit text |
| InputDispatcher | Convert semantic actions into InputConnection calls | Read surrounding text or retain typed text |
| SettingsRepository | Store language and non-sensitive UI preferences | Store typed text, key history, or layouts |

## 3. Android IME integration

The app contains:
- A setup/launcher Activity.
- A settings Activity.
- One service extending InputMethodService.
- IME metadata under res/xml/.
- Localized resources and keyboard layout definitions.

The service is declared with the system permission android.permission.BIND_INPUT_METHOD, an android.view.InputMethod intent filter, and IME metadata. The service is not a user-granted dangerous permission request; it lets Android bind the input method through its platform-controlled mechanism.

Conceptual manifest shape (final XML must be validated on the supported API matrix):

~~~xml
<service
    android:name=".ime.FluxKeyInputMethodService"
    android:label="@string/ime_name"
    android:permission="android.permission.BIND_INPUT_METHOD"
    android:exported="true">
    <intent-filter>
        <action android:name="android.view.InputMethod" />
    </intent-filter>
    <meta-data
        android:name="android.view.im"
        android:resource="@xml/method" />
</service>
~~~

The service must never be exported without the required platform permission. The settings Activity should be non-exported unless a documented system entry point requires otherwise. Launcher visibility is separate from IME service exposure.

## 4. IME lifecycle and randomization boundary

The Android InputMethodService provides callbacks including onStartInput, onCreateInputView, onStartInputView, onFinishInputView, and onFinishInput.

Proposed flow:

1. **onStartInput(EditorInfo, restarting):** classify the editor using metadata only. Determine numeric, phone, password, or text profile. Do not request text around the cursor.
2. **onCreateInputView():** create the keyboard view when Android requires it. This must not be the only trigger for randomization because view creation and visible-session start are different lifecycle events.
3. **onStartInputView(EditorInfo, restarting):** generate a fresh layout for this visible session, bind it to the renderer, and reset transient UI state.
4. During the visible session: keep the mapping stable so users can type. Do not reshuffle after each character in the MVP.
5. **onFinishInputView:** clear the active layout and references after the view finishes.
6. **onFinishInput:** clear editor/session state and release references.

A configuration change or re-measurement must not accidentally change key meanings in the middle of a visible typing session. A genuine hide-and-reopen cycle must generate a new layout.

## 5. Input profile resolution

Use only EditorInfo.inputType, EditorInfo.imeOptions, and other explicitly documented, non-content editor metadata.

Proposed profiles:

- NUMERIC: number fields and numeric password fields.
- PHONE: phone-number fields.
- TEXT_LATIN: French AZERTY or English QWERTY.
- TEXT_ARABIC: Arabic layout.
- TEXT_PASSWORD: password-specific text layout with no suggestions, no learning, no auto-correction, and appropriate symbol/number access.
- MULTILINE: text layout with newline behavior and the correct editor action.

If an editor type is unknown or unusual, fall back to a safe generic text profile. Never infer the user's content from field values.

## 6. Layout model

Separate *slots* from *symbols*.

Suggested immutable domain types:

- KeySlot(id, row, column, role): physical/logical position and semantic role.
- CharacterKey(value, output, metadata): printable symbol assigned to a character slot.
- ActionKey(action): delete, shift, space, enter, language, numeric/symbol toggle.
- KeyboardProfile(id, locale, direction, slots, symbols).
- KeyboardLayout(profileId, slotAssignments, sessionId): in-memory result only.
- KeyboardSession(layout, openedAtMonotonic, editorProfile): in-memory lifecycle state; do not persist.

Action keys are not part of the permutation pool. Only character-bearing slots are shuffled. A renderer receives a ready layout and must not independently randomize characters.

## 7. Layout generation algorithm

Use Fisher-Yates with a cryptographically strong generator:

~~~kotlin
fun <T> secureShuffle(items: List<T>, random: SecureRandom): List<T> {
    val result = items.toMutableList()
    for (i in result.lastIndex downTo 1) {
        val j = random.nextInt(i + 1)
        val temp = result[i]
        result[i] = result[j]
        result[j] = temp
    }
    return result
}
~~~

Requirements:

- Inject the random source for tests, but production must use Android/Java SecureRandom without a fixed seed.
- Never seed it with time, coordinates, user data, device IDs, or app installation values.
- Assign the shuffled symbols to the ordered character slots as a bijection.
- Verify no character is lost, duplicated, or assigned to an action slot.
- Generate a new mapping for each visible session.
- Avoid repeating the immediately previous layout in the current process. Keep only the previous layout fingerprint in memory if needed; never persist the fingerprint or mapping.
- If a different layout cannot be produced due to an implementation bug, fail safely by generating again or showing an explicit error; never fall back silently to a fixed layout in privacy mode.

For numeric mode, shuffle ten digit symbols across ten digit slots. For text mode, shuffle all printable letter symbols across the language's character slots. Keep punctuation/special characters within a documented policy and test all language-specific transformations (case, accents, Arabic letter forms).

## 8. Input dispatch

The renderer emits semantic actions, not raw text mutations:

- CommitCharacter(character)
- DeleteBackward
- CommitSpace
- CommitNewline
- PerformEditorAction(actionId)
- ToggleShift
- SwitchLanguage(locale)
- SwitchMode(profile)

The dispatcher uses the current InputConnection:

- Character/space: commitText.
- Backspace: deleteSurroundingTextInCodePoints(1, 0) on supported API levels.
- Editor action: performEditorAction for recognized action IDs; use documented key-event fallback only where needed.
- Newline: preserve correct behavior for multiline editors and never assume every Enter key inserts a newline.

Do not call getTextBeforeCursor, getTextAfterCursor, getSelectedText, or clipboard APIs in the MVP. FluxKey does not need to read user-entered text to implement a randomized keyboard.

## 9. UI and accessibility

Use real accessible key views or an equivalent accessibility implementation. Requirements:

- Each key exposes the correct current semantic label to accessibility services.
- Touch targets meet Android accessibility guidance.
- Support TalkBack, font scaling, display scaling, high contrast, and keyboard height adjustments.
- Arabic uses RTL layout direction and correct output characters; language direction must not alter the semantic output mapping.
- Action keys are visually consistent and remain in predictable positions.
- No suggestion/candidate strip in MVP.
- Do not use an AccessibilityService to implement the keyboard.

## 10. Settings and persistence

Only non-sensitive preferences may persist:

- Selected language/layout.
- Theme and keyboard height/size.
- Haptic preference (future candidate; off by default).
- Whether privacy mode is the default profile.

Never persist:

- Typed characters, phrases, passwords, PINs, or clipboard contents.
- Current or previous full key-to-position mappings.
- Per-key timings or touch coordinates.
- Keyboard usage history.
- Any generated session ID if it can be linked to a typing event.

Use a small local settings store. DataStore is an acceptable candidate; ordinary local preferences are sufficient if they reduce dependencies. Settings must not contain text input samples.

## 11. Proposed package structure

~~~text
app/
  src/main/
    AndroidManifest.xml
    java/<package>/
      app/
        SetupActivity.kt
        SettingsActivity.kt
      ime/
        FluxKeyInputMethodService.kt
        ImeSessionState.kt
      profile/
        InputProfile.kt
        InputProfileResolver.kt
      keyboard/
        model/
          KeySlot.kt
          KeyboardProfile.kt
          KeyboardLayout.kt
          KeyAction.kt
        catalog/
          KeyboardLayoutCatalog.kt
          ArabicLayout.kt
          FrenchAzertyLayout.kt
          EnglishQwertyLayout.kt
        random/
          LayoutGenerator.kt
        ui/
          KeyboardView.kt
          KeyView.kt
      input/
        InputDispatcher.kt
      settings/
        SettingsRepository.kt
      privacy/
        PrivacyDisclosure.kt
    res/
      xml/method.xml
      values/
      values-ar/
      values-fr/
  src/test/
  src/androidTest/
docs/
  decisions/
~~~

Keep the first release in one Android app module. Split Gradle modules only when boundaries are proven and tests justify the additional build complexity.

## 12. Build and dependency policy

- Kotlin + Gradle Kotlin DSL + Android Gradle Plugin.
- Use the latest stable compatible Android SDK at implementation/release time and pin exact plugin/library versions in the version catalog.
- Proposed minimum SDK: API 26, subject to a device-usage check before implementation.
- Use the smallest practical runtime dependency set. Avoid network, analytics, advertising, crash-reporting, remote configuration, and AI/ML SDKs.
- Add dependency verification/locking and review transitive dependencies.
- CI should run unit tests, Android lint, instrumentation tests, manifest/security checks, and release build validation.

## 13. Open architecture decisions

- Confirm API 26 minimum against expected user-device distribution.
- Confirm exact Arabic layout convention with native Arabic typists.
- Decide whether punctuation is shuffled with letters or held in a separate symbol layer after usability testing.
- Decide whether the previous-layout anti-repeat rule remains process-local or is unnecessary in production.
- Decide haptic feedback only after testing whether it adds a measurable side channel.
