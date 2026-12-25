# Control Flow, Errors, and Explicit Effects

## Eliminating `if-else` Chains

1. **Guard Clauses & Early Returns:** Reject invalid states at the top and return immediately. Language type narrowing is valid.
2. **Dispatch Tables & Pattern Matching:** Route variants or keys through maps, registries, or exhaustive `match` arms.
3. **Polymorphism / Strategy:** Encapsulate behavioral variation behind focused traits, interfaces, or strategy objects.

## Error Separation

- **Recoverable Domain Errors:** Model expected failures (missing record, invalid token, rate limit) as explicit `Result` or tagged unions. Never throw strings or return silent `null` to hide failures.
- **Programmer Defects:** Broken invariants belong in assertions/panics/defects at boundaries, never disguised as user-facing domain errors.

## Explicit Effects

Pass `Clock`, `RandomSource`, and storage/network ports explicitly. Never call wall-clock time, RNG, or globals inside pure domain rules.
