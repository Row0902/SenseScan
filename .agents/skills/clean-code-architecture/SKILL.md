---
name: clean-code-architecture
description: Enforce language-agnostic clean code, declarative naming, flat control flow without if-else, explicit domain/error modeling, modular Facade architecture, deterministic regression and E2E testing with strict coverage gates (80% minimum, 90% optimal, 95% target), and anti-slop agentic guardrails across Rust, TypeScript, Python, and Kotlin. Use when writing, refactoring, reviewing, or auditing code, modules, PRs, or agent-generated diffs.
license: MIT
metadata:
  author: row0902
  version: "2.2.0"
  scope: polyglot-agentic-engineering
---

# Clean Code Architecture (Anti-Slop Edition)

Enforce deterministic, maintainable engineering standards in agent-driven workflows so generated code avoids AI slop: over-fragmentation, unrequested wrappers, silent fallbacks, vague abstractions, unverified edits, and regressions.

## Non-Negotiable Rules

1. **Language-Agnostic, Idiomatic Casing:** Match native casing (`snake_case` in Python/Rust, `camelCase`/`PascalCase` in TS/Kotlin). Keep all identifiers, types, comments, tests, and file names in English.
2. **Declarative Naming:** Name symbols for domain intent and behavior, never technical buckets (`data`, `info`, `manager`, `helper`, `utils`, `I`-prefixed interfaces, or sequential file numbers).
3. **Flat Control Flow (Zero `if-else` Chains):** Prefer guard clauses with early returns (including language type narrowing), exhaustive pattern matching/unions, dispatch tables, or polymorphism. Keep nesting at 2 levels max.
4. **Hard Size & Cohesion Budgets:** Functions/methods `<= 50` lines at one abstraction level; classes/structs `<= 10` public methods (1 primary type per file); files `<= 400` lines. Split growing subsystems behind a `Facade`.
5. **Explicit Boundaries & Effects:** Validate inputs at edges into domain value objects; separate recoverable domain errors (`Result`/unions) from programmer defects; inject clocks, randomness, and I/O ports explicitly.
6. **Deterministic Regression & E2E Coverage Gate:** Every generated or integrated change in any language must ship with a deterministic regression suite plus end-to-end/integration verification where applicable, meeting coverage thresholds of **80% minimum (floor)**, **90% optimal**, and **95% target/perfection**.
7. **Anti-Slop Agentic Gate:** Scope edits to the requested task; reuse existing modules before adding abstractions; never swallow errors or invent unverified APIs; run typechecks, linters, coverage, and tests before declaring done.

## Situational Decision Matrix

| Phase | Required Action | Primary Reference |
| --- | --- | --- |
| Explore / Read | Read contracts, types, and entry points; no edits or speculative wrappers | `SKILL.md` |
| Design / Plan | Define boundaries, `Facade`, explicit ports, domain value objects, and test matrix | `references/patterns.md`, `references/decision-tree.md`, `references/testing-and-coverage.md` |
| Implement / Refactor | Apply budgets, guard clauses, dispatch tables, declarative names, and regression tests | `references/naming-and-size.md`, `references/control-flow-and-errors.md` |
| Review / PR | Triage diffs by severity (`blocker`, `major`, `minor`) and verify coverage floors | `references/review-rubric.md`, `references/anti-slop-agent-gate.md` |
| Close / Verify | Run `python3 scripts/audit_slop.py --json <path>`, coverage gate check, typecheck, lint, tests | `scripts/audit_slop.py`, `scripts/check_coverage.py` |

## Agentic Workflow Protocol

1. **Inspect First:** Read existing conventions, types, and entry points before proposing changes.
2. **Plan & Scope:** State affected files, risk tier (low/medium/high), test/E2E plan, and exact done-conditions.
3. **Implement Flatly:** Apply `references/naming-and-size.md` and `references/control-flow-and-errors.md`.
4. **Author Deterministic Tests:** Add regression tests for every bug/contract and E2E/integration checks for wired flows.
5. **Audit & Gate:** Run `python3 scripts/audit_slop.py --json <path>` and `python3 scripts/check_coverage.py --coverage <pct> --json`.
6. **Verify & Escalate:** Execute tests/typechecks/lints; follow the Escalation Protocol below when blocked.

## Escalation Protocol

- **Ambiguity or Broken Invariant:** Stop editing, state the exact conflict, and present bounded options instead of guessing APIs or adding silent fallbacks.
- **Coverage Below 80% Minimum:** Block completion; add unit, regression, and E2E cases or document a scoped waiver only if explicitly approved.
- **Over-Budget File or Function:** Split along domain cohesion or extract behind a `Facade`; only record an exception if dictated by generated code or an external wire contract.
- **Environment or Tool Failure:** Report the exact failing command, exit code, and partial state; never mark a task complete without fresh verification evidence.
- **High-Risk Change:** Require an independent review pass covering boundary validation, error propagation, failure-mode tests, and E2E checks.

## Reference & Example Index (One Level Deep)

- [Naming & Size Budgets](references/naming-and-size.md)
- [Control Flow, Errors & Effects](references/control-flow-and-errors.md)
- [Testing & Coverage Policy](references/testing-and-coverage.md)
- [Patterns](references/patterns.md)
- [Anti-Patterns](references/anti-patterns.md)
- [Anti-Slop Agent Gate](references/anti-slop-agent-gate.md)
- [Decision Tree](references/decision-tree.md)
- [Review Rubric](references/review-rubric.md)
- [Examples: TypeScript & Rust](examples/ts-and-rust.md)
- [Examples: Python & Kotlin](examples/py-and-kotlin.md)
- [Static Slop Audit Script](scripts/audit_slop.py)
- [Coverage Gate Checker](scripts/check_coverage.py)
