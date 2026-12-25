# Ariadna Engineering Contract

> **Status**: Active / Canonical
> **Scope**: Android modules (`:core:design-system`, `:ui-android`, `:scanner-android`, `:feedback-android`, `:app`) and shared core (`:guidance-core`). Not covered yet: `ios/` (after Phase 6) and `proxy/`.
> **Stack profile**: Kotlin Multiplatform + Android Gradle (derived from doctrine and CI; no prebuilt Kotlin profile).

## Provenance

| Field | Value |
| :--- | :--- |
| Profile | Kotlin Multiplatform + Android Gradle |
| Toolchain observed | Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.9.4`, `jvmToolchain(25)` (bytecode `JVM_17`), `compileSdk 37.1`, `minSdk 26`; host `java` OpenJDK `25.0.5.1`, Node `26.13.1` |
| Reconciled against | `gradle/libs.versions.toml`, `settings.gradle.kts`, `.github/workflows/contract-guard.yml`, `.github/workflows/android-build.yml`, `CONTRIBUTING.md` |
| Revisit when | Kotlin, AGP, Gradle, or Node pin changes in manifests or CI reports a deprecation |

---

## How this document is enforced

Every clause carries one of four levels. Rules `R01`–`R16` execute on every push and PR via `.github/workflows/contract-guard.yml`, `node tools/contract/check-contract.mjs`, and `./gradlew checkContract`.

| Level | Means | The clause names |
| :--- | :--- | :--- |
| **Enforced** | A check fails the build or required CI gate | The exact test or gate command |
| **Ratchet** | Enforced; recorded legacy allowance may only shrink | The check and its allowlist |
| **Judgement** | No machine can decide it | The decider and PR evidence |
| **Target** | Aspiration deliberately not wired as a hard gate | Evidence attached when exceeded |

### Limits

| Limit | Value | Level | Where it is checked |
| :--- | :--- | :--- | :--- |
| Text contrast (WCAG 1.4.3) | `>= 4.5:1` | **Enforced** | `R08` (`tools/contract/rules-architecture.mjs`) |
| Non-text / focus ring contrast (WCAG 1.4.11) | `>= 3.0:1` | **Enforced** | `R08` (`tools/contract/rules-architecture.mjs`) |
| Primary / standard touch target | `>= 64dp` / `>= 48dp` | **Target** | Promotes to **Enforced** in `:design-system` UI tests |
| Keyboard focus ring | `>= 2dp` width, `>= 2dp` gap | **Enforced** | `:design-system` tokens + UI tests (`dimens.xml` today) |
| Source file ceiling (Facade split) | `400 lines` | **Ratchet** | `R05` + `tools/contract/file-size-allowlist.txt` |
| Documentation page ceiling (Facade split) | `200 lines` | **Ratchet** | `R11` + `tools/contract/doc-size-allowlist.txt` |
| Function / method ceiling | `50 lines` | **Ratchet** | `R12` + `tools/contract/structural-allowlist.json` |
| Public methods per class/interface/object | `<= 10` | **Ratchet** | `R13` + `tools/contract/structural-allowlist.json` |
| Top-level types per file | `1` | **Ratchet** | `R14` + `tools/contract/structural-allowlist.json` |
| Control-flow nesting depth | `<= 2` | **Ratchet** | `R15` + `tools/contract/structural-allowlist.json` |
| `else if` chains | `0` | **Ratchet** | `R16` + `tools/contract/structural-allowlist.json` |
| Effective lines per change | `300-400 lines` | **Target** | PR states slice boundary when exceeded |
| Contract document ceiling | `200 lines` | **Enforced** | `R01` (`tools/contract/rules-governance.mjs`) |

---

## Deterministic Rules Suite (`R01`–`R16`)

Every addition, modification, or removal must pass `node tools/contract/check-contract.mjs` (self-tested by `node --test tools/contract/check-contract.test.mjs`):

| Rule | Guarantee | Level |
| :--- | :--- | :--- |
| `R01` | `CONTRACT.md` `<= 200` lines and free of harness/platform names | **Enforced** |
| `R02` | Issue & PR templates require `## What`, `## Why`, and `## Where` | **Enforced** |
| `R03` | Apache 2.0 `LICENSE` and SenseScan / Baldassarre attribution in `NOTICE` | **Enforced** |
| `R04` | No tracked secrets/keystores; `ui-android` `release` clears all GS1 fields | **Enforced** |
| `R05` | Kotlin main source ceiling `400 lines` (tightening allowlist) | **Ratchet** |
| `R06` | `:design-system` imports zero domain, scanner, camera, ML, or ViewModel types | **Enforced** |
| `R07` | No raw `Color(0x...)`, no `textAllCaps=true`, no `announceForAccessibility`/`Thread.sleep`/`runBlocking` in `@Composable` | **Enforced** |
| `R08` | Larimar Light/Dark palette math passes WCAG 2.2 AA contrast ratios | **Enforced** |
| `R09` | `ScanResult.toString()` stays redacted | **Enforced** |
| `R10` | `docs/architecture.md`, `docs/design-system.md`, and `docs/roadmap.md` exist | **Enforced** |
| `R11` | Markdown doc ceiling `200 lines` (Facade index + sub-docs on split) | **Ratchet** |
| `R12` | Function/method length `<= 50 lines` | **Ratchet** |
| `R13` | Public methods per class/interface/object `<= 10` | **Ratchet** |
| `R14` | One top-level type per file (`sealed` nested subtypes count as parent) | **Ratchet** |
| `R15` | Control-flow nesting `<= 2` (Compose UI trailing lambdas excluded) | **Ratchet** |
| `R16` | Zero `else if` chains (prefer polymorphic validation & sealed `when`) | **Ratchet** |

---

## Core Pillars

### Pillar I — Safety, Privacy & Irreversible Effects
- **Announce first, never act alone** (`Enforced` by unit/UI tests + `Judgement`): external actions require an explicit tap and system confirmation (`ui-android/.../ContentActions.kt`).
- **Zero sensitive leakage** (`Enforced` by `R04`, `R09`, DNI/passkey tests): no secrets in `toString()`, logs, or unprotected clipboard exports; credentials stay out of Git and `release`.
- **Non-destructive storage** (`Target` → `Enforced` in Phase 4): clearing `ProductCache` must never wipe permanent `PersonalLabelStore` entries.
- **Licensing & attribution** (`Enforced` by `R03`): keep Apache 2.0 `LICENSE` and `NOTICE`.

### Pillar II — OOP Architecture, Facades & Polymorphic Typing
See [docs/architecture.md](docs/architecture.md) for the Clean/Hexagonal layer map and concrete examples.
- **Zero mixed responsibilities**: Domain (`:guidance-core`), Atomic UI (`:design-system`), Presentation (`ViewModel`/`StateFlow`), and Adapters (`:scanner-android`, `:feedback-android`) stay strictly separated (`R06`).
- **Facade decomposition**: files exceeding `400 lines` (`R05`) or docs exceeding `200 lines` (`R11`) decompose into a thin Facade delegating to focused collaborators.
- **Strict OOP discipline**: `<= 50 lines`/method (`R12`), `<= 10` public methods/type (`R13`), `1` top-level type/file (`R14`), control nesting `<= 2` (`R15`), and zero `else if` chains (`R16`) via polymorphic validation and strict value types.

### Pillar III — Accessibility, Performance & CI Gates
- Larimar WCAG 2.2 tokens (`R07`, `R08`), real live camera viewfinder, Liquid Glass / frosted chrome with solid fallback under reduced transparency, screen-reader-safe `customActions` (WCAG 2.5.1), and selectable speech routing (`LiveRegionMode.Polite`/`Assertive` vs. internal TTS).
- CameraX, ML Kit, ZXing, LiteRT, I/O, and network stay off the main thread via Coroutines and `StateFlow` (`R07` + `Judgement`).
- Required gates (`.github/workflows/contract-guard.yml` + `android-build.yml`):

```bash
node tools/contract/check-contract.mjs
node --test tools/contract/check-contract.test.mjs
./gradlew checkContract
./gradlew :guidance-core:jvmTest
./gradlew :scanner-android:testDebugUnitTest :feedback-android:testDebugUnitTest :ui-android:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :ui-android:lintDebug :app:lintDebug
```

### Pillar IV — Governance, Language & Review
- **Mandatory What / Why / Where with evidence** (`Enforced` by `R02`): every issue and PR states **What**, **Why**, and **Where** with real paths, lines, logs, or device evidence.
- **Tests first** (`Judgement`): failing test before production code.
- **Languages** (`Enforced` parity via `:guidance-core:jvmTest`): code, comments, and Conventional Commits in English; UI copy in EN and neutral Latin American ES ("tú", "escuchar", not "oír").

---

## What Judgement covers

| Obligation | Where it lives | Decider & PR artifact |
| :--- | :--- | :--- |
| Visual restraint, live viewfinder clarity & glass fallback | Pillar III | Maintainer — light/dark screenshots or recording |
| Gesture ergonomics & TalkBack / Jieshuo / VoiceOver feel | Pillar III | Maintainer — physical-device verification note |
| Clean OOP boundaries, Facade seams & async dispatchers | Pillar II, III | Reviewer — diff + slice boundary rationale |
| Test-first workflow & Spanish tone | Pillar IV | Reviewer — PR history and copy check |
