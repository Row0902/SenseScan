## What
Closes #

Summarize the exact additions, modifications, or removals made in this PR.

## Why
Provide the technical and user-experience justification for this change. If this PR exceeds the **300–400 effective-line target**, state the slice boundary and why it ships as one unit.

## Where
List the exact modules, files, and symbols added, modified, or deleted, backed by verifiable evidence (focused test output, screenshots, or real-device screen-reader check):
- **Modules / files / symbols**:
- **Evidence (tests, logs, screenshots, device check)**:

## Deterministic contract & regression suite
- [ ] `node tools/contract/check-contract.mjs` (`R01`–`R16` all `[PASS]`)
- [ ] `node --test tools/contract/check-contract.test.mjs`
- [ ] `./gradlew checkContract`
- [ ] Follows `docs/architecture.md` (single responsibility, Facade split if over ceiling, `<= 50` lines/method, `<= 10` public methods/class, 1 top-level type/file, nesting `<= 2`, polymorphic validation instead of `else if`)

## Accessibility checklist
- [ ] Every spoken cue has a visible text equivalent (braille & low-vision safe).
- [ ] Headings expose `heading()`; links use `Role.Link`; buttons use `Role.Button`; no `allCaps` labels.
- [ ] Secondary actions use semantic `customActions` (and any gesture has a WCAG 2.5.1 simple equivalent).
- [ ] Uses `AriadnaTheme` Larimar tokens only (no raw hex colors or `dp` text sizes); glass surfaces fall back to solid tokens under reduced transparency.
- [ ] Verified on a real device (state screen reader & OS tested: TalkBack / Jieshuo / VoiceOver):

## Privacy, safety & performance checklist
- [ ] Announce-first, never-act-alone preserved (explicit tap + system confirmation for external actions).
- [ ] No sensitive payload leaks in logs, `toString()`, clipboard exports, or commits.
- [ ] No blocking camera, ML, I/O, or network work on the main thread.
- [ ] Bilingual EN + neutral Latin American ES ("tú", "escuchar") strings updated.
- [ ] Apache 2.0 `LICENSE` and `NOTICE` preserved where applicable.

## Checks run
```text
node tools/contract/check-contract.mjs
node --test tools/contract/check-contract.test.mjs
./gradlew :guidance-core:jvmTest
./gradlew :scanner-android:testDebugUnitTest :feedback-android:testDebugUnitTest :ui-android:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :ui-android:lintDebug :app:lintDebug
```
Paste brief observed results (including failures or skipped checks).
