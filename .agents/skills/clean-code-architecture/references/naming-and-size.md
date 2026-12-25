# Naming and Structural Limits

## Naming Conventions (English Only)

- **Variables & Collections:** Intent-revealing nouns; plural for collections.
- **Functions & Methods:** Action verbs for side effects (`publish_release`); domain nouns/phrases for pure transforms (`normalized_email`).
- **Predicates / Booleans:** Question prefixes (`is_eligible`, `has_pending_balance`, `can_retry` / `isEligible`, `hasPendingBalance`, `canRetry`).
- **Types, Interfaces & Classes:** Domain concepts (`Invoice`, `PaymentGateway`). Never use `I` prefixes on interfaces/traits.
- **Constants:** Compile-time invariants in `UPPER_SNAKE_CASE` (`MAX_RETRY_ATTEMPTS`).
- **Files & Folders:** Domain-scoped names without sequential numbers (`invoice.ts`, `payment_gateway.rs`). Allow digits only in official standards (`oauth2`, `sha256`).

## Structural Thresholds

| Unit | Budget | Action When Exceeded |
| --- | --- | --- |
| Function / Method | `<= 50` lines, 1 abstraction level | Extract cohesive collaborator |
| Nesting Depth | `<= 2` levels | Early returns, dispatch maps, match |
| Class / Struct | 1 primary type/file, `<= 10` public methods | Split responsibility or add Facade |
| File | `<= 400` lines | Decompose internals behind Facade |
| Module Layout | Domain-scoped | Remove `utils/` or `helpers/` dumps |
