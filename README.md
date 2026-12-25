English | [Español](README.es.md)

# Ariadna

**An accessible sensory-guidance assistant for blind, low-vision, and braille users.** Named after the thread of Ariadne and styled with the **Larimar** stone palette of Barahona, Dominican Republic, Ariadna guides your camera with sound, vibration, and voice—so you can read codes, documents, packaging, and soon banknotes with full autonomy.

> Derived from **SenseScan** (Apache License 2.0) by Martín Baldassarre; see [NOTICE](NOTICE) and [LICENSE](LICENSE).

---

## What Ariadna Does

| Capability | Today |
| :--- | :--- |
| **Live sensory guidance** | Stereo panning, pitch, and haptic pulses guide the camera toward barcodes and QR codes without requiring you to see the screen. |
| **Images, documents & clipboard** | Read codes from gallery images, shared files (PDF, Word, Excel, PowerPoint, LibreOffice), or the clipboard (WCAG 2.5.4 alternative). |
| **Rich meaning, not raw strings** | Announces links (with real registrable domain and phishing/look-alike warnings), Wi-Fi, contacts, events, SEPA/Swiss/Pix/UPI/pagoPA/crypto payments, ARCA/AEAT invoices, IDs, 2FA setup, passkey QRs, and GS1 DataMatrix/DataBar codes. |
| **Announce first, never act alone** | Nothing opens, dials, connects, or pays without an explicit tap and the system's own confirmation dialog. |
| **Package text & personal labels** | On-device OCR for package text and expiry dates, plus local personal labels for products and medicines. |

### Where Ariadna Is Heading

Track progress in [docs/roadmap.md](docs/roadmap.md) and our [GitHub Issues](https://github.com/Row0902/SenseScan/issues):

- **Larimar Design System & Jetpack Compose** — agnostic `:design-system` module with WCAG 2.2 AA/AAA contrast, live camera viewfinder, delicate minimal-button chrome, and Liquid Glass / frosted surfaces with solid fallback.
- **Native Screen-Reader Speech Mode** — choose between delegating announcements to your active screen reader (TalkBack, Jieshuo, VoiceOver via `LiveRegionMode` / `AccessibilityNotification.Announcement`), built-in TTS, or sound & haptics only.
- **Offline Banknote Recognition** — Cash Reader-style on-device LiteRT engine prioritizing **DOP**, **USD**, and **EUR**.
- **iOS Liquid Glass Parity** — modern SwiftUI chrome for iOS 26+ with clean fallback for iOS 16–25.

---

## Quick Start

### Verify deterministic contract guards (Node 24+, zero installs)

```bash
node tools/contract/check-contract.mjs
node --test tools/contract/check-contract.test.mjs
```

### Build and test Android (requires JDK 17 & Android SDK)

```bash
./gradlew checkContract
./gradlew :guidance-core:jvmTest
./gradlew :scanner-android:testDebugUnitTest :feedback-android:testDebugUnitTest :ui-android:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :ui-android:lintDebug :app:lintDebug
```

> On Windows, set `GRADLE_USER_HOME` to a path without accents so test workers start cleanly.

---

## Architecture & Engineering Standards

Ariadna follows **Clean / Hexagonal OOP Architecture**, **Facade decomposition**, **Atomic Design**, and strict **KMP** separation:

| Document | Covers |
| :--- | :--- |
| [CONTRACT.md](CONTRACT.md) | Enforceable contract and deterministic rules `R01`–`R16` (ratchets + CI gates) |
| [docs/architecture.md](docs/architecture.md) | Layer boundaries, Facade policy, polymorphic validation, and async UDF flow |
| [docs/design-system.md](docs/design-system.md) | Barahona Larimar tokens (WCAG 2.2 verified), Liquid Glass, gestures, and atomic catalog |
| [docs/roadmap.md](docs/roadmap.md) | 6-phase progressive roadmap mapped to GitHub issues |
| [docs/INTEGRATION.md](docs/INTEGRATION.md) | Embedding the Android library modules in a host app |

### Modules

| Module | Role |
| :--- | :--- |
| `:guidance-core` | Pure Kotlin Multiplatform domain: geometry, guidance state machine, parsers, link safety, bilingual wording |
| `:scanner-android` | CameraX, ML Kit, and ZXing adapters for live scanning and images/documents |
| `:feedback-android` | Spatial tones, haptics, and optional TTS engine |
| `:ui-android` | Ready-to-use scan, image, and settings screens plus contracts (`ScanContract`, `ScanOutcomeContract`) |
| `:app` | Ariadna Android app (`io.github.row0902.ariadna`) |
| `ios/SenseScan` | SwiftUI iPhone app consuming `SenseScanCore.xcframework` |

---

## Accessibility & Privacy

- **High contrast by contract**: every Larimar light/dark pair passes WCAG 2.2 (`>= 4.5:1` text, `>= 3.0:1` controls/focus) via `R08`.
- **Screen-reader-first interaction**: semantic headings, `Role.Button` vs. `Role.Link`, no `allCaps` labels (`R07`), `customActions` with WCAG 2.5.1 simple equivalents, and visible text for braille displays.
- **Offline & private by default**: zero analytics or tracking; scanned values are redacted from `ScanResult.toString()` (`R09`) and never logged; optional product lookup stays off until enabled.

---

## Contributing & Security

- Read [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md) before opening issues or PRs.
- Every issue and PR requires **What**, **Why**, and **Where** with verifiable evidence (`R02`) and must pass `R01`–`R16` in CI.
- Never attach real IDs, invoices, payment codes, Wi-Fi passwords, passkeys, or banknotes.

---

## License & Attribution

Licensed under the **Apache License 2.0** ([LICENSE](LICENSE)). Ariadna builds upon **SenseScan** (Copyright 2026 Martín Baldassarre); see [NOTICE](NOTICE) for full attribution and third-party licenses (ML Kit, AndroidX/CameraX, ZXing, Public Suffix List MPL 2.0, Open Food Facts ODbL).
