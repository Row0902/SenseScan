[Docs index](README.md)

# Repository Modules

Ariadna separates pure shared domain logic from Android adapters, feedback engines, UI containers, and the iOS SwiftUI app. See [architecture.md](architecture.md) for the dependency direction and Facade rules.

| Module | Role |
| --- | --- |
| `:guidance-core` | Pure Kotlin Multiplatform domain: geometry, guidance state machine, parsers, link safety, and bilingual wording |
| `:scanner-android` | CameraX, ML Kit, and ZXing adapters for live scanning, images, and documents |
| `:feedback-android` | Spatial tones, haptics, and optional internal TTS engine |
| `:ui-android` | Ready-to-use scan, image, and settings screens plus contracts (`ScanContract`, `ScanOutcomeContract`) |
| `:app` | Ariadna Android application (`io.github.row0902.ariadna`) |
| `ios/SenseScan` | SwiftUI iPhone application consuming `SenseScanCore.xcframework` |

The planned `:design-system` module will hold Larimar tokens and agnostic Compose components with zero domain, camera, ML, or ViewModel dependencies (enforced by `R06` in [../CONTRACT.md](../CONTRACT.md)).
