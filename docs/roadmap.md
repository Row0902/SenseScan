# Ariadna Progressive Roadmap

This roadmap turns our initial UX audit and architectural decisions into small, issue-ready work units. Each issue follows `CONTRACT.md` (tests first, Conventional Commits, bilingual ES/EN copy, non-blocking async work, and real-device screen-reader verification).

---

## Phase 0 — Engineering Foundation ✅
- `CONTRACT.md` — enforceable engineering contract (≤ 200 lines).
- `docs/design-system.md` — **Ariadna Larimar Design System** specification (tokens, WCAG 2.2 palette, Liquid Glass, gestures, dual speech routing, agnostic atomic catalog).
- `.github/ISSUE_TEMPLATE/` and `.github/PULL_REQUEST_TEMPLATE.md`.

---

## Phase 1 — Rebranding & Dependency Modernization

### 1.1 Rebrand to Ariadna (Apache 2.0 Attribution Preserved)
- Rename user-facing app name, launcher identity, `applicationId`, and Larimar adaptive launcher icon to **Ariadna**.
- Preserve Apache 2.0 `LICENSE` and clear attribution to **SenseScan / Martín Baldassarre** in `NOTICE` and About.

### 1.2 Upgrade Toolchain & Dependencies to Latest Stable
- Upgrade Gradle, AGP, Kotlin, `kotlinx-serialization`, AndroidX, CameraX, and Compose BOM to latest stable releases.
- Remove unused legacy stubs and verify `:guidance-core:jvmTest` (including KMP/iOS guards), all unit tests, Robolectric, lint, and debug build.

---

## Phase 2 — Agnostic `:design-system` Module

### 2.1 Larimar Tokens, `AriadnaTheme` & WCAG Contract Tests
- Add Gradle module `:design-system` with zero domain/core/scanner dependencies.
- Implement `LarimarPrimitives`, Light/Dark `AriadnaColorScheme`, typography (`sp`, no `allCaps`), spacing, shapes, and `ariadnaFocusRing()`.
- Add automated `PaletteContractTest` enforcing `>= 4.5:1` text and `>= 3.0:1` non-text contrast.

### 2.2 Agnostic Atomic Components
- Implement Atoms, Molecules, and Organisms defined in `docs/design-system.md` including `AriadnaGlassSurface` (API 31+ blur + opaque fallback) and `AriadnaCameraOverlayTemplate`.
- Add Compose UI semantics tests covering `heading()`, `Role.Link`/`Role.Button`, `customActions`, touch targets, and focus rings.

---

## Phase 3 — Reactive Jetpack Compose Migration & Modern UX Core

### 3.1 Migrate Non-Camera Screens to Compose + `ViewModel`/`StateFlow`
- Migrate Home, Settings, Help/FirstSteps, About, and Practice screens with `WindowSizeClass` adaptive layouts, `edge-to-edge`, and predictive back.
- Keep visible chrome delicate and uncluttered using `AriadnaCardSection` and semantic actions.

### 3.2 Migrate Live Camera & Image/Document Scanners
- Rebuild live camera capture and image/document scanning in Compose over the **real live CameraX viewfinder** with delicate floating `AriadnaGlassSurface` controls.
- Attach secondary actions via `customActions` and WCAG 2.5.1-safe gestures.
- Keep CameraX, ML Kit, ZXing, PDF parsing, and network work fully async on background dispatchers via Coroutines/`StateFlow`.

### 3.3 Selectable Speech Routing (Active Screen Reader vs. Internal TTS)
- Add Settings option:
  1. **Active Screen Reader (native)** — Compose `LiveRegionMode.Polite`/`Assertive` (no focus stealing, no deprecated `announceForAccessibility` on API 36) / iOS `AccessibilityNotification.Announcement`. Works with TalkBack, Jieshuo, and VoiceOver.
  2. **Ariadna Voice (internal TTS)** — existing engine retained as optional mode.
  3. **Sound & Haptics Only**.

---

## Phase 4 — Audited UX & Accessibility Improvements

1. **Camera permission-denied & hardware-failure recovery (Android)** — Hide inactive controls when denied, add **"Open Settings"** CTA (in both scanner and `PackageText`), and wire `CodeScanner` errors to emit `NO_CAMERA` and stop tones/haptics (`CodeScanner.kt`, `ScanActivity.kt`, `PackageTextActivity.kt`).
2. **Return to multi-code ("Several codes" / multi-page PDF) list** — Preserve gathered candidates until a new scan starts and expose **"Back to list (N codes)"** from a picked result (`ScanActivity.kt`, `ImageScanActivity.kt`, iOS `CameraScanner.swift`).
3. **Personal labels management & non-destructive cache clearing** — Add navigable screen to view, search, rename, delete, and export/import personal labels; split **"Clear product cache"** from permanent user labels (`PersonalLabelStore.kt`, `SenseScanSettings.kt`, `ChannelSettingsActivity.kt`).
4. **Visible live camera guidance banner on Android** — Mirror every spoken guidance cue (direction, aligned, too close, unreadable, torch) in `AriadnaStatusBanner` for braille and low-vision users (parity with iOS `lastPhrase`).
5. **Retry product lookup & offline label save** — Add **"Retry lookup"** (and allow saving a personal label) when product/medicine lookup returns `NoConnection` or `ServiceUnavailable`.
6. **Home state continuity & Android quick-launch shortcuts** — Persist last accepted result via `SavedStateHandle`, add quick Copy action on Home, and add `shortcuts.xml` launcher shortcuts (camera / clipboard).
7. **Flashlight toggle & carry-over in `PackageText` (Android)** — Inherit torch state from live scan and expose an accessible flashlight toggle while reading package text (parity with iOS).
8. **Security dialog heading & draft-only actions for `Email`/`Sms`/`GeoPoint`** — Add concise heading titles to link phishing-warning dialogs (`showWithHeadingTitle()` / iOS split `title` + `message:`); offer safe system-confirmed draft/open actions for email, SMS, and map coordinates.
9. **Passkey sign-in action & iOS PDF link parity** — Integrate `SIGN_IN_WITH_PASSKEY` (`FIDO:/` handoff, aligned with upstream `feat/passkey-open-ios`) and bring Android's in-app PDF link download/reader flow to iOS.

---

## Phase 5 — On-Device Banknote Recognition (Cash Reader Style)

### 5.1 Offline LiteRT Banknote Engine
- Build an async (`Dispatchers.Default`), 100% on-device banknote recognition pipeline using `litert-runtime` (zero cloud dependency, privacy-preserving).
- Prioritize **Dominican Peso (DOP)** plus major currencies (**USD**, **EUR**), announcing denomination and currency through the user's selected speech mode plus distinct haptic cues.

### 5.2 Seamless Mode Switching
- Switch between **Codes**, **Package Text**, and **Banknotes** via screen-reader-safe `customActions` and a minimal floating capsule without crowding the viewfinder.

---

## Phase 6 — iOS Modernization & Apple Liquid Glass

- Adopt **Apple Liquid Glass** (`swiftui-liquid-glass`, iOS 26+ with `#available` fallback and `Reduce Transparency` solid override) in floating camera/navigation chrome.
- Align Larimar tokens, multi-code back-to-list, personal labels management, and native VoiceOver announcement mode parity with Android.
