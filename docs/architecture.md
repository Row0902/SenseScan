# Ariadna Architecture

Ariadna follows **Clean / Hexagonal OOP Architecture**, **Container-Presentational**, and **Atomic Design**. Every layer has one responsibility, strict typing, and explicit dependency direction so business logic stays independent of Android, Compose, cameras, and ML runtimes.

---

## 1. Layer and Module Map

```mermaid
flowchart TB
    app[":app (Android entry & host container)"] --> ui[":ui-android (feature containers, ViewModel + StateFlow)"]
    app --> ds[":design-system (agnostic atomic Compose UI)"]
    ui --> ds
    ui --> scanner[":scanner-android (CameraX, ML Kit, ZXing, LiteRT adapters)"]
    ui --> feedback[":feedback-android (audio, haptics, TTS adapters)"]
    scanner --> core[":guidance-core (pure OOP KMP domain & ports)"]
    feedback --> core
    ios["ios/SenseScan (SwiftUI + Liquid Glass)"] --> core
```

| Layer | Modules | Responsibility | Allowed Dependencies |
| :--- | :--- | :--- | :--- |
| **Domain Core** | `:guidance-core` | Value objects, sealed hierarchies, polymorphic validators/parsers, domain ports, bilingual wording | Kotlin stdlib + `kotlinx-serialization` (KMP-safe) |
| **Design System** | `:design-system` | Larimar tokens, `AriadnaTheme`, agnostic Atoms/Molecules/Organisms (`@Immutable`, callbacks only) | Compose UI / Foundation / Material 3 only (`R06`) |
| **Presentation** | `:ui-android`, `:app` | Feature containers, `ViewModel` + `StateFlow`, async orchestration, binding UI state to `:design-system` | `:guidance-core`, `:design-system`, adapter ports |
| **Infrastructure** | `:scanner-android`, `:feedback-android` | CameraX, ML Kit, ZXing, LiteRT banknotes, audio, haptics, TTS, storage, HTTP | `:guidance-core` + platform SDKs |

**Dependency rule**: dependencies point strictly **inward**. `:guidance-core` never knows about Android or SwiftUI; `:design-system` never knows about `:guidance-core`, cameras, ML, or ViewModels.

---

## 2. Facade Decomposition Policy (Code & Documentation)

Whenever a source file or documentation page approaches or exceeds its line ceiling, **never let it grow into a god file**. Decompose it into a thin **Facade** delegating to single-responsibility collaborators:

| Artifact | Ceiling | Decomposition Strategy | Rule |
| :--- | :--- | :--- | :--- |
| Kotlin main source file | `400 lines` | Thin `*Facade` class coordinating focused collaborators | `R05` |
| Markdown documentation | `200 lines` | Thin index page linking focused single-topic documents | `R11` |
| Function / method | `50 lines` | Extract cohesive private helpers or strategy classes | `R12` |
| Public methods per type | `10` | Split mixed concerns into dedicated domain collaborators | `R13` |
| Top-level types per file | `1` | One file per class/interface/object (`sealed` subtypes nested inside parent) | `R14` |
| Control-flow nesting | `2` | Use guard clauses, exhaustive `when`, and polymorphic dispatch | `R15` |
| `else if` chains | `0` | Replace with `InputValidator<T>` chains or sealed `when` | `R16` |

Legacy files exceeding these ceilings are locked in `tools/contract/file-size-allowlist.txt`, `tools/contract/doc-size-allowlist.txt`, and `tools/contract/structural-allowlist.json` as **shrinking ratchets**: they may shrink or be removed, never grow.

---

## 3. OOP Principles: Polymorphic Validation & Strict Types

- **Zero mixed responsibilities**: parsers parse, validators validate, formatters format, repositories persist, ViewModels orchestrate state, and Composables render.
- **No primitive obsession**: pass strict value objects and sealed domain types across boundaries instead of raw `String` or `Int` flags.
- **Polymorphic validation over `if / else if` pyramids**: encode each validation rule as a focused object implementing a common contract and compose them sequentially.

```kotlin
@JvmInline
value class PersonalLabel(val value: String)

sealed interface ValidationOutcome<out T> {
    data class Valid<T>(val value: T) : ValidationOutcome<T>
    data class Invalid(val reason: LabelValidationError) : ValidationOutcome<Nothing>
}

interface LabelRule {
    fun validate(raw: String): LabelValidationError?
}

class NonBlankLabelRule : LabelRule {
    override fun validate(raw: String): LabelValidationError? =
        LabelValidationError.BLANK.takeIf { raw.isBlank() }
}

class PersonalLabelValidator(private val rules: List<LabelRule>) {
    fun validate(raw: String): ValidationOutcome<PersonalLabel> {
        val failure = rules.firstNotNullOfOrNull { it.validate(raw) }
        return failure?.let(ValidationOutcome::Invalid)
            ?: ValidationOutcome.Valid(PersonalLabel(raw.trim()))
    }
}
```

This keeps every class tiny, testable in isolation, zero `else if` branches, nesting depth `<= 1`, and impossible states unrepresentable.

---

## 4. Asynchrony & Reactive UI Flow

- **Unidirectional Data Flow (UDF)**: `ViewModel` exposes one immutable `StateFlow<ScreenUiState>` (typically a `sealed interface` covering `Loading`, `Ready`, `Empty`, `Error`).
- **Off the main thread**: CameraX analysis, ML Kit, ZXing, LiteRT inference, PDF parsing, disk I/O, and network calls run exclusively on background dispatchers via structured Coroutines.
- **One-shot effects**: snackbars, system intents, and external handoffs emit through buffered events only after an explicit user tap.

---

## 5. Related Documents

- [CONTRACT.md](../CONTRACT.md) — enforceable rules (`R01`–`R16`) and CI gates.
- [design-system.md](design-system.md) — Larimar tokens, Liquid Glass, gestures, and atomic catalog.
- [roadmap.md](roadmap.md) — progressive 6-phase plan.
