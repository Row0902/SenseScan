# Core Patterns

## 1. Validated Domain Value Objects
Parse and validate primitives once at system boundaries (`EmailAddress`, `MoneyCents`, `NonEmptySlug`). Downstream logic consumes already-valid types.

## 2. Dispatch Table Over `if-else`
Replace multi-branch `if / else if` chains with lookup maps or exhaustive pattern matching.

## 3. Facade Over Growing Subsystems
Keep internal orchestration files focused and expose one entry point (`ReleaseFacade`, `BillingFacade`) with `<= 10` public methods.

## 4. Ports & Explicit Adapters
Define domain-owned interfaces/traits for I/O; bind concrete SDKs/drivers at the composition root.
