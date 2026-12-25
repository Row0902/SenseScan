---
name: Feature or UX improvement
about: Propose an accessibility, design-system, or feature improvement for Ariadna
title: "feat: "
labels: enhancement
---

## What
Describe the exact feature, improvement, or integration proposed.

## Why
Provide concrete justification and measurable benefit for blind, low-vision, or braille users (or architectural reliability / maintainability).

## Where
Identify the exact target modules, existing file paths/line numbers affected, and supporting evidence (audit finding, platform parity gap, or specification reference):
- [ ] `:guidance-core` (shared KMP)
- [ ] `:design-system` (agnostic atomic Compose)
- [ ] Android app / UI (`:ui-android`, `:app`, `:scanner-android`, `:feedback-android`)
- [ ] iOS app
- **Evidence / files / lines**:

## Accessibility, privacy & performance
- **Visible text equivalent** for every spoken hint:
- **Gesture / `customActions` design** (plus WCAG 2.5.1 simple equivalent):
- **Speech routing behavior** (Active Screen Reader `LiveRegionMode` vs. internal TTS):
- **Larimar contrast & reduced transparency impact** (light/dark + solid fallback):
- **Privacy / network / async impact** (new network calls, stored data, background dispatchers):

## Acceptance criteria
- [ ] Test added first (failing before the change)
- [ ] Deterministic contract suite passes (`node tools/contract/check-contract.mjs` / `./gradlew checkContract`)
- [ ] Bilingual strings updated (EN + neutral Latin American ES using "tú" and "escuchar")
