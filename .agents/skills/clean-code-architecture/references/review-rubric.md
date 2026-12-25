# Agent Diff Review Rubric

Triage every finding by severity before approving a PR or agent-generated patch.

## Severity Levels

- **Blocker (Must Fix Before Merge):**
  - Swallowed exceptions, silent fallbacks, or fabricated APIs/flags.
  - Unvalidated external input crossing trust boundaries or missing auth/invariant checks.
  - Failing typechecks, linters, tests, or `audit_slop.py` violations without documented exceptions.
- **Major (Fix or Explicitly Waive):**
  - Deep `if-else` pyramids or functions exceeding 50 lines with mixed abstraction levels.
  - Files exceeding 400 lines without a `Facade` boundary or justification.
  - Scope creep (unrequested refactors, drive-by formatting, or `utils/`/`helpers/` dumps).
  - Test theater (assertions that only mirror implementation or omit failure modes).
- **Minor (Polish / Follow-Up):**
  - Non-idiomatic naming, `I`-prefixed interfaces, or non-English identifiers/comments.
  - Redundant comments restating obvious code.

## Review Output Format

1. Verdict (`approve`, `request-changes`, or `blocked`).
2. Findings ordered by severity (`file:line`, rule violated, concrete fix).
3. Unverified claims or missing test evidence.
