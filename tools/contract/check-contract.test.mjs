import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { runContractChecks } from './check-contract.mjs';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = path.resolve(__dirname, '../..');

function write(root, rel, content) {
  const full = path.join(root, rel);
  fs.mkdirSync(path.dirname(full), { recursive: true });
  fs.writeFileSync(full, content, 'utf8');
}

function makeTempFixture() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'ariadna-contract-'));
  write(dir, 'CONTRACT.md', '# Contract\n\nClean contract.\n');
  write(dir, '.github/ISSUE_TEMPLATE/bug_report.md', '## What\nx\n## Why\ny\n## Where\nz\n');
  write(dir, '.github/ISSUE_TEMPLATE/feature_request.md', '## What\nx\n## Why\ny\n## Where\nz\n');
  write(dir, '.github/PULL_REQUEST_TEMPLATE.md', '## What\nx\n## Why\ny\n## Where\nz\n');
  write(dir, 'LICENSE', 'Apache License\nVersion 2.0\n');
  write(dir, 'NOTICE', 'Derived from SenseScan by Martín Baldassarre.\n');
  write(dir, 'docs/architecture.md', '# Architecture\n');
  write(dir, 'docs/roadmap.md', '# Roadmap\n');
  write(
    dir,
    'docs/design-system.md',
    [
      '### 2.2 Semantic Color Scheme & Verified WCAG 2.2 Contrast',
      '',
      '| Semantic Token | Light Value | Light Contrast | Dark Value | Dark Contrast |',
      '| :--- | :--- | :--- | :--- | :--- |',
      '| `canvas` | `#F2FAFC` | Base | `#121D22` | Base |',
      '| `surfaceCard` | `#FFFFFF` | Base | `#1B2A31` | Base |',
      '| `surfaceDialog` | `#FFFFFF` | Base | `#22353E` | Base |',
      '| `primary` / `onPrimary` | `#0A5E73` / `#FFFFFF` | ok | `#6FD6E6` / `#06252E` | ok |',
      '| `inkPrimary` | `#102026` | ok | `#EEF6F8` | ok |',
      '| `inkSecondary` | `#374B54` | ok | `#BFD2D9` | ok |',
      '| `accentFocus` | `#9E4700` | ok | `#FFB74D` | ok |',
      '| `switchTrackOff` / `thumb` | `#5D7078` / `#FFFFFF` | ok | `#7E949E` / `#121D22` | ok |',
      '| `danger` | `#B3261E` | ok | `#FFB4AB` | ok |',
      '| `success` | `#146C43` | ok | `#7AD9A8` | ok |',
      '',
    ].join('\n'),
  );
  write(dir, 'tools/contract/file-size-allowlist.txt', '# empty\n');
  write(dir, 'tools/contract/doc-size-allowlist.txt', '# empty\n');
  write(
    dir,
    'tools/contract/structural-allowlist.json',
    JSON.stringify({ longFunctions: {}, wideClasses: {}, multiTypeFiles: {}, deepNesting: {}, elseIfFiles: {} }),
  );
  write(
    dir,
    'ui-android/src/main/kotlin/com/sensescan/ui/ScanResult.kt',
    'data class ScanResult(val value: String) { override fun toString(): String = "ScanResult(redacted)" }\n',
  );
  return dir;
}

function ruleResult(outcome, id) {
  return outcome.results.find((r) => r.id === id);
}

test('real repository passes all 16 deterministic rules', () => {
  const outcome = runContractChecks(REPO_ROOT);
  const failures = outcome.results.filter((r) => !r.passed).map((r) => `${r.id}: ${r.errors.join('; ')}`);
  assert.equal(outcome.results.length, 16);
  assert.equal(outcome.passed, true, `Expected all rules to pass, failures:\n${failures.join('\n')}`);
});

test('R01 fails when CONTRACT.md exceeds 200 lines or names a harness', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'CONTRACT.md', Array.from({ length: 201 }, (_, i) => `Line ${i + 1}`).join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R01').passed, false);
    write(dir, 'CONTRACT.md', '# Contract\nConfigured for Antigravity agent.\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R01').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R02 fails when PR template omits ## Where', () => {
  const dir = makeTempFixture();
  try {
    write(dir, '.github/PULL_REQUEST_TEMPLATE.md', '## What\nx\n## Why\ny\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R02').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R03 fails when NOTICE drops SenseScan attribution', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'NOTICE', 'Copyright 2026 Example.\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R03').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R05 enforces 400-line ceiling and tightening ratchet', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'app/src/main/kotlin/com/ariadna/Big.kt', Array(401).fill('val x = 1').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R05').passed, false);
    write(dir, 'tools/contract/file-size-allowlist.txt', '405 app/src/main/kotlin/com/ariadna/Big.kt\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R05').passed, true);
    write(dir, 'app/src/main/kotlin/com/ariadna/Big.kt', Array(406).fill('val x = 1').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R05').passed, false);
    write(dir, 'app/src/main/kotlin/com/ariadna/Big.kt', Array(350).fill('val x = 1').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R05').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R06 fails when :core:design-system imports ViewModel or :guidance-core', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'core/design-system/src/main/kotlin/com/ariadna/ds/Bad.kt', 'import androidx.lifecycle.ViewModel\nclass Bad\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R06').passed, false);
    write(dir, 'core/design-system/src/main/kotlin/com/ariadna/ds/Bad.kt', 'import com.sensescan.guidance.content.ScannedContent\nclass Bad\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R06').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R06 fails when :design-system imports ViewModel or :guidance-core', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'design-system/src/main/kotlin/com/ariadna/ds/Bad.kt', 'import androidx.lifecycle.ViewModel\nclass Bad\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R06').passed, false);
    write(dir, 'design-system/src/main/kotlin/com/ariadna/ds/Bad.kt', 'import com.sensescan.guidance.content.ScannedContent\nclass Bad\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R06').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R07 fails on raw hex Color, textAllCaps=true, and bad calls in @Composable', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'app/src/main/kotlin/com/ariadna/RawColor.kt', 'val c = Color(0xFF123456)\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R07').passed, false);
    fs.rmSync(path.join(dir, 'app/src/main/kotlin/com/ariadna/RawColor.kt'));

    write(dir, 'app/src/main/res/layout/bad.xml', '<Button android:textAllCaps="true" />\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R07').passed, false);
    fs.rmSync(path.join(dir, 'app/src/main/res/layout/bad.xml'));

    write(dir, 'app/src/main/kotlin/com/ariadna/BadScreen.kt', '@Composable fun Bad() { view.announceForAccessibility("hi") }\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R07').passed, false);
    write(dir, 'app/src/main/kotlin/com/ariadna/BadScreen.kt', '@Composable fun Bad() { runBlocking { } }\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R07').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R08 fails when light primary contrast drops below WCAG 4.5:1', () => {
  const dir = makeTempFixture();
  try {
    const doc = fs.readFileSync(path.join(dir, 'docs/design-system.md'), 'utf8');
    write(dir, 'docs/design-system.md', doc.replace('#0A5E73', '#A0D8E0'));
    assert.equal(ruleResult(runContractChecks(dir), 'R08').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R09 fails when ScanResult.kt removes redacted toString()', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'ui-android/src/main/kotlin/com/sensescan/ui/ScanResult.kt', 'data class ScanResult(val value: String)\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R09').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R11 enforces 200-line Markdown doc ceiling and tightening ratchet', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'docs/big.md', Array(201).fill('text').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R11').passed, false);
    write(dir, 'tools/contract/doc-size-allowlist.txt', '205 docs/big.md\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R11').passed, true);
    write(dir, 'docs/big.md', Array(206).fill('text').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R11').passed, false);
    write(dir, 'docs/big.md', Array(150).fill('text').join('\n') + '\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R11').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R12 enforces 50-line function ceiling', () => {
  const dir = makeTempFixture();
  try {
    const body50 = ['class A {', ...Array(48).fill('  val x = 1'), '}'].join('\n');
    write(dir, 'app/src/main/kotlin/com/ariadna/Ok.kt', `class Ok {\n  fun run() {\n${Array(48).fill('    val a = 1').join('\n')}\n  }\n}\n`);
    assert.equal(ruleResult(runContractChecks(dir), 'R12').passed, true);
    write(dir, 'app/src/main/kotlin/com/ariadna/TooLong.kt', `class TooLong {\n  fun run() {\n${Array(49).fill('    val a = 1').join('\n')}\n  }\n}\n`);
    assert.equal(ruleResult(runContractChecks(dir), 'R12').passed, false);
    void body50;
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R13 enforces max 10 public methods per class', () => {
  const dir = makeTempFixture();
  try {
    const pub10 = Array.from({ length: 10 }, (_, i) => `  fun m${i}() {}`).join('\n');
    const priv5 = Array.from({ length: 5 }, (_, i) => `  private fun p${i}() {}`).join('\n');
    write(dir, 'app/src/main/kotlin/com/ariadna/Good.kt', `class Good {\n${pub10}\n${priv5}\n}\n`);
    assert.equal(ruleResult(runContractChecks(dir), 'R13').passed, true);

    const pub11 = Array.from({ length: 11 }, (_, i) => `  fun m${i}() {}`).join('\n');
    write(dir, 'app/src/main/kotlin/com/ariadna/Wide.kt', `class Wide {\n${pub11}\n}\n`);
    assert.equal(ruleResult(runContractChecks(dir), 'R13').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R14 enforces 1 top-level type per file while allowing nested sealed subtypes', () => {
  const dir = makeTempFixture();
  try {
    write(
      dir,
      'app/src/main/kotlin/com/ariadna/Outcome.kt',
      'sealed interface Outcome {\n  data class Ok(val v: String) : Outcome\n  data object Empty : Outcome\n}\n',
    );
    assert.equal(ruleResult(runContractChecks(dir), 'R14').passed, true);

    write(dir, 'app/src/main/kotlin/com/ariadna/Two.kt', 'class First {}\nclass Second {}\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R14').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R15 limits control-flow nesting to 2 without penalizing Compose UI lambdas', () => {
  const dir = makeTempFixture();
  try {
    write(
      dir,
      'app/src/main/kotlin/com/ariadna/Screen.kt',
      [
        '@Composable',
        'fun Screen(ok: Boolean) {',
        '  Column {',
        '    Row {',
        '      Box {',
        '        if (ok) {',
        '          for (i in 0..1) {',
        '            Text("hi")',
        '          }',
        '        }',
        '      }',
        '    }',
        '  }',
        '}',
      ].join('\n') + '\n',
    );
    assert.equal(ruleResult(runContractChecks(dir), 'R15').passed, true);

    write(
      dir,
      'app/src/main/kotlin/com/ariadna/Deep.kt',
      'class Deep {\n  fun run(a: Boolean, b: Boolean) {\n    if (a) {\n      for (i in 0..1) {\n        if (b) {\n          println(i)\n        }\n      }\n    }\n  }\n}\n',
    );
    assert.equal(ruleResult(runContractChecks(dir), 'R15').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});

test('R16 forbids new else-if chains', () => {
  const dir = makeTempFixture();
  try {
    write(dir, 'app/src/main/kotlin/com/ariadna/Clean.kt', 'class Clean {\n  fun f(x: Int) = when (x) { 1 -> "a"; else -> "b" }\n}\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R16').passed, true);

    write(dir, 'app/src/main/kotlin/com/ariadna/Chain.kt', 'class Chain {\n  fun f(x: Int) {\n    if (x == 1) {\n    } else if (x == 2) {\n    }\n  }\n}\n');
    assert.equal(ruleResult(runContractChecks(dir), 'R16').passed, false);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
});
