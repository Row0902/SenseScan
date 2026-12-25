# Ariadna Larimar Design System

## 1. Context and Brand Intent

**Ariadna** is an independent accessibility assistant derived from SenseScan (Apache 2.0) that guides blind and low-vision users through codes, packaging text, documents, and banknotes.

Visual accessibility never justifies a cluttered or careless interface. Ariadna draws its identity from the **Larimar stone of Barahona, Dominican Republic**—serene lagoon blues, crisp white calcite veins, deep volcanic basalt, and warm cuprite-amber accents—paired with delicate, minimal-button layouts, a real live camera viewfinder, and adaptive translucent surfaces.

---

## 2. Three-Layer Token Architecture

No UI component may hardcode hex colors, raw text sizes, or arbitrary paddings. Every value resolves through three layers:

```text
Primitive (LarimarPrimitives)
        ↓
Semantic (AriadnaColorScheme / Typography / Spacing / Shapes)
        ↓
Component (AriadnaButtonDefaults / AriadnaGlassDefaults / ...)
```

### 2.1 Primitive Palette (`LarimarPrimitives`)

| Family | Token | Hex | Origin |
| :--- | :--- | :--- | :--- |
| Vein & Sky | `LarimarVeinWhite` | `#FFFFFF` | Pure calcite vein |
| Vein & Sky | `LarimarSky50` | `#F2FAFC` | Pale crystalline sky |
| Lagoon | `LarimarTurquoise200` | `#6FD6E6` | Luminous Barahona turquoise |
| Lagoon | `LarimarOcean700` | `#0A5E73` | Deep Caribbean Larimar |
| Lagoon | `LarimarAbyss950` | `#06252E` | Deep ink on luminous turquoise |
| Volcanic | `Basalt950` | `#102026` | Primary light-mode ink |
| Volcanic | `Basalt900` | `#121D22` | Dark-mode matrix canvas |
| Volcanic | `Basalt800` | `#1B2A31` | Dark-mode elevated card |
| Volcanic | `Basalt700` | `#22353E` | Dark-mode elevated dialog |
| Volcanic | `Basalt600` | `#374B54` | Secondary light-mode ink |
| Volcanic | `Basalt500` | `#5D7078` | Inactive switch track (light) |
| Volcanic | `Basalt400` | `#7E949E` | Inactive switch track (dark) |
| Volcanic | `Basalt200` | `#BFD2D9` | Secondary dark-mode ink |
| Volcanic | `Basalt50` | `#EEF6F8` | Primary dark-mode ink |
| Cuprite | `Cuprite700` | `#9E4700` | Warm oxide inclusion (light focus/accent) |
| Cuprite | `Amber300` | `#FFB74D` | Luminous amber inclusion (dark focus/accent) |
| Status | `CoralDangerLight` / `Dark` | `#B3261E` / `#FFB4AB` | Error and critical warning |
| Status | `EmeraldSuccessLight` / `Dark` | `#146C43` / `#7AD9A8` | Confirmation and verified state |

### 2.2 Semantic Color Scheme & Verified WCAG 2.2 Contrast

Every contrast ratio below is computed with the WCAG 2.2 relative-luminance formula (`>= 4.5:1` for text per SC 1.4.3, `>= 3.0:1` for meaningful UI controls and focus rings per SC 1.4.11).

| Semantic Token | Light Value | Light Contrast | Dark Value | Dark Contrast |
| :--- | :--- | :--- | :--- | :--- |
| `canvas` | `#F2FAFC` | Base | `#121D22` | Base |
| `surfaceCard` | `#FFFFFF` | Base | `#1B2A31` | Base |
| `surfaceDialog` | `#FFFFFF` | Base | `#22353E` | Base |
| `primary` / `onPrimary` | `#0A5E73` / `#FFFFFF` | **7.34:1** (vs card), **6.94:1** (vs canvas) | `#6FD6E6` / `#06252E` | **9.48:1** (onPrimary), **10.16:1** (canvas), **8.75:1** (card), **7.55:1** (dialog) |
| `inkPrimary` | `#102026` | **15.80:1** (canvas), **16.71:1** (card) | `#EEF6F8` | **15.66:1** (canvas), **13.48:1** (card) |
| `inkSecondary` | `#374B54` | **8.64:1** (canvas), **9.14:1** (card) | `#BFD2D9` | **10.97:1** (canvas), **9.45:1** (card) |
| `accentFocus` | `#9E4700` | **5.92:1** (canvas), **6.26:1** (card) | `#FFB74D` | **9.91:1** (canvas), **8.53:1** (card), **7.37:1** (dialog) |
| `switchTrackOff` / `thumb` | `#5D7078` / `#FFFFFF` | **4.90:1** (track/canvas), **5.18:1** (thumb/track) | `#7E949E` / `#121D22` | **5.40:1** (track/canvas & thumb/track) |
| `danger` | `#B3261E` | **6.54:1** (card) | `#FFB4AB` | **7.51:1** (dialog) |
| `success` | `#146C43` | **6.45:1** (card) | `#7AD9A8` | **7.48:1** (dialog) |

### 2.3 Typography, Spacing, Shapes & Focus

- **Typography (`sp`-scaled, respects system font scale, `textAllCaps = false` always)**:
  - `displayTitle`: `24sp`, Bold (screen hero headings when used).
  - `toolbarTitle`: `20sp`, SemiBold (top bar heading).
  - `primaryAction`: `20sp`, Bold (single dominant CTA).
  - `sectionHeading`: `18sp`, Bold.
  - `body` / `controlLabel`: `16sp`, Regular / Medium (minimum readable size).
  - `caption`: `14sp`, Medium (secondary metadata only; never critical guidance).
- **Spacing (4dp base grid)**: `4dp`, `8dp`, `12dp`, `16dp`, `24dp`, `32dp`.
- **Touch targets**: `>= 64dp` for the primary action, `>= 48dp` for every interactive control and row.
- **Radii**: `8dp` (chips/secondary buttons), `12dp` (primary buttons), `16dp` (cards, dialogs, floating glass capsules).
- **Keyboard focus ring**: `2dp` solid `accentFocus` stroke with `2dp` gap around the focused control (WCAG 2.4.13).

---

## 3. Live Viewfinder & Translucency (Liquid Glass)

- **Real camera feed**: During active capture (codes, package text, banknotes), the real CameraX / AVFoundation preview fills the viewport behind delicate floating chrome so low-vision users or sighted helpers can visually inspect alignment at any time.
- **iOS 26+**: Adopt native **Apple Liquid Glass** (`.glassEffect()`, `GlassEffectContainer`, native glass controls) strictly for floating navigation/camera chrome—never behind dense reading content. Guard with `#available(iOS 26, *)` and clean material fallback on iOS 16–25.
- **Android (Compose)**: Render delicate frosted floating capsules using `Modifier.blur` on API 31+ layered with a contrast-safe tinted Larimar scrim (`canvas` at controlled opacity) and a crisp `1dp` border. Fall back cleanly on API 26–30.
- **Mandatory accessibility override**: When `Reduce Transparency` (iOS) or high-contrast mode is enabled, all glass surfaces switch automatically to solid opaque Larimar tokens (`surfaceCard` / `surfaceDialog`) with full WCAG contrast.

---

## 4. Screen-Reader-Safe Gestures & Responsive Layouts

- **Low-clutter chrome**: Keep visible controls on each screen to the essential minimum—never stack walls of buttons.
- **Semantic actions first**: Expose secondary actions (copy, toggle torch, switch mode, retry lookup, save personal label, back to multi-code list, show secret) via Compose `semantics { customActions = [...] }` and SwiftUI `.accessibilityAction(...)`, making them directly reachable through TalkBack/Jieshuo vertical swipe or VoiceOver rotor.
- **WCAG 2.5.1 parity**: Every multi-finger, double-tap, or swipe gesture (e.g., two-finger tap to toggle torch or pause/resume scanning, Magic Tap on iOS) must have a simple single-tap button or semantic `customAction` equivalent.
- **Responsive layout**: Adapt every screen using `WindowSizeClass` (`Compact`, `Medium`, `Expanded`), supporting portrait, landscape, tablets, and foldables with full `edge-to-edge` insets and predictive back navigation.

---

## 5. Selectable Speech & Announcement Routing

Users choose how Ariadna verbalizes guidance, results, and alerts in Settings:

| Mode | Behavior | Platform Mechanism |
| :--- | :--- | :--- |
| **Active Screen Reader (native)** | Delegates speech directly to TalkBack, Jieshuo (CSR), or VoiceOver using the user's own voice, rate, and braille pipeline—without moving focus and without an external TTS engine. | Android Compose `LiveRegionMode.Polite` (throttled live hints) & `LiveRegionMode.Assertive` (results, warnings) — no deprecated `announceForAccessibility` on API 36. iOS `AccessibilityNotification.Announcement`. |
| **Ariadna Voice (internal TTS)** | Uses the built-in TTS engine with selectable voice and audio channel for users without a screen reader or who prefer separate guidance. | `:feedback-android` / `AVSpeechSynthesizer`. |
| **Sound & Haptics Only** | Suppresses spoken phrases while keeping spatial audio cues, haptics, and visible on-screen text for braille displays. | `:feedback-android` / Core Haptics + `AriadnaStatusBanner`. |

When no screen reader is active and **Active Screen Reader** is selected, Ariadna displays a clear status notice and falls back cleanly without failing silently.

---

## 6. Agnostic Atomic Component Catalog (`:design-system`)

**Isolation rule**: `:design-system` must never depend on `:guidance-core`, camera, ML, ViewModels, or domain models. Components accept immutable data (`@Immutable`) and lambdas only.

### Atoms
- `AriadnaPrimaryButton` / `AriadnaSecondaryButton` / `AriadnaRowButton` / `AriadnaTextButton` — single-tap actions, `textAllCaps = false`, `Role.Button`.
- `AriadnaLink` — external web links with `Role.Link` semantics (distinct from buttons).
- `AriadnaSwitchRow` / `AriadnaRadioRow` — whole-row touch targets, opaque `>= 3:1` switch track, explicit checked semantics.
- `AriadnaHeading` — visual hierarchy + mandatory `semantics { heading() }`.
- `AriadnaStatusBanner` — visible guidance/status text for braille and low vision; supports passive, `Polite`, or `Assertive` live-region mode.
- `AriadnaGlassSurface` — translucent floating capsule with automatic opaque fallback.
- `Modifier.ariadnaFocusRing()` — `2dp` `accentFocus` stroke + `2dp` gap.

### Molecules
- `AriadnaTopBar` — back navigation + `AriadnaHeading` + minimal trailing slot.
- `AriadnaCardSection` — visual grouping surface without capturing screen-reader focus.
- `AriadnaCollapsibleSection` — expandable details with announced state.
- `AriadnaAlertDialog` — mandatory heading title (standard and warning variants).
- `AriadnaSelectionList` — reusable list for multi-code results, voices, languages, and personal labels.
- `AriadnaRecoveryState` — permission denied, missing camera, or offline error with clear CTA.

### Organisms
- `AriadnaScaffold` — `edge-to-edge` layout shell with `AriadnaTopBar` and adaptive spacing.
- `AriadnaCameraOverlayTemplate` — live camera background slot + `AriadnaStatusBanner` + minimal floating `AriadnaGlassSurface` controls + `customActions` host.
- `AriadnaResultTemplate` — ordered slots: primary announcement → optional warning → primary action → collapsible details → secondary semantic actions.

### Required Interaction States

| Component | Default | Focused | Pressed | Disabled | Loading / Error |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Primary / Secondary Button | Larimar token fill/outline | `ariadnaFocusRing` | Ripple / scale feedback | Reduced alpha, non-clickable | Optional inline spinner / alert copy |
| Switch / Radio Row | Opaque `>= 3:1` track | Row `ariadnaFocusRing` | Ripple feedback | Reduced alpha | Announced state change |
| Glass Surface | Frosted translucent + `1dp` edge | Inner control ring | — | — | Solid opaque fallback |
| Alert Dialog | `surfaceDialog` + heading | First button focused on keyboard | Ripple | — | `danger` accent for warnings |

---

## 7. Anti-Patterns and QA Checklist

**Prohibited**
- Hardcoded hex colors or `dp` text sizes inside feature modules.
- Uppercase button labels (`allCaps`), which distort screen-reader pronunciation.
- Multi-finger gestures without a single-tap or `customAction` equivalent.
- Translucent glass behind dense body text without a solid fallback.
- Calling deprecated `announceForAccessibility` on API 36+ instead of `LiveRegionMode`.
- Putting domain types (`ScannedContent`, `ScanResult`, `ViewModel`) inside `:design-system`.

**PR QA Checklist**
- [ ] Every color pair passes `PaletteContractTest` in light and dark themes.
- [ ] All headings expose `heading()`; links expose `Role.Link`; buttons expose `Role.Button`.
- [ ] Secondary actions are reachable via `customActions` / VoiceOver actions without cluttering the screen.
- [ ] Glass surfaces remain legible over bright camera frames and degrade to solid tokens under reduced transparency.
- [ ] Layout holds at 200% system font scale and in landscape/tablet widths.
- [ ] Verified with TalkBack, Jieshuo, or VoiceOver on a physical device.
