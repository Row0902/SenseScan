# Testing & Coverage Policy

Every generated or integrated module—regardless of language—must be paired with deterministic regression tests and end-to-end (E2E) or integration verification for user-facing or cross-boundary flows.

## Coverage Thresholds

| Tier | Coverage | Agent Policy |
| --- | --- | --- |
| Minimum (Floor) | `>= 80%` | Hard merge/completion gate; below 80% blocks completion |
| Optimal | `>= 90%` | Target baseline for production modules and active refactors |
| Perfect (Target) | `>= 95%` | Required for critical domain cores, auth/billing, and release engines |

## Determinism Rules

- Inject fixed clocks, deterministic seeds, and isolated temp fixtures/databases.
- Assert exact domain outcomes, error variants, and boundary invariants—never test theater or unasserted snapshots.
- Keep E2E/integration suites repeatable with explicit setup/teardown and zero reliance on live unstubbed third-party state.
- Record the measured coverage percentage and runner command in the verification summary.
