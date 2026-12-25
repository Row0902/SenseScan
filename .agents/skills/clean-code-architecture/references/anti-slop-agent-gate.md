# Anti-Slop Agentic Gate

AI coding agents routinely introduce **slop** when optimizing for plausibility over maintainability:

1. **Scope Creep & Unrequested Abstractions:** Extra factories, wrappers, or config layers for one call site. Fix: delete unused indirection; inline until a second real caller exists.
2. **Silent Fallbacks & Swallowed Errors:** Empty `catch {}`, dummy mock returns, or `|| defaultValue` masking broken contracts. Fix: fail explicitly or return typed domain errors.
3. **Cargo-Culted Comments & Docstrings:** Narrating obvious lines (`// increment i`). Fix: write comments only for invariants, trade-offs, or non-obvious external constraints.
4. **Hallucinated APIs & Partial Edits:** Inventing flags, methods, or leaving TODO stubs in production paths. Fix: verify against repo/docs and finish every touched invariant.
5. **Test Theater:** Happy-path-only assertions that mirror implementation instead of behavior. Fix: add boundary, failure-mode, and regression tests.

## Pre-Merge Verification Checklist

- [ ] Diff touches only in-scope files (no drive-by reformatting).
- [ ] Zero `if-else` chains where guard clauses or dispatch tables fit.
- [ ] No new `utils/` / `helpers/` dumps or `I`-prefixed interfaces.
- [ ] All functions `<= 50` lines and files `<= 400` lines (or justified).
- [ ] Typecheck, lint, and unit/integration tests pass on fresh output.
