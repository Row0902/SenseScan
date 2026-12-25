/**
 * Facade entry point for Ariadna's deterministic contract and regression suite (R01-R16).
 * Delegates governance, architecture, and OOP structural checks to focused rule modules.
 */
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { checkR01, checkR02, checkR03, checkR04, checkR10, checkR11 } from './rules-governance.mjs';
import { checkR05, checkR06, checkR07, checkR08, checkR09 } from './rules-architecture.mjs';
import { checkR12, checkR13, checkR14, checkR15, checkR16 } from './rules-oop.mjs';

const RULES = [
  { id: 'R01', name: 'Contract ceiling & agent-agnostic guard', run: checkR01 },
  { id: 'R02', name: 'Governance templates What/Why/Where guard', run: checkR02 },
  { id: 'R03', name: 'Apache 2.0 LICENSE & NOTICE attribution guard', run: checkR03 },
  { id: 'R04', name: 'Secrets & credentials hygiene guard', run: checkR04 },
  { id: 'R05', name: 'Source file ceiling ratchet (400 lines)', run: checkR05 },
  { id: 'R06', name: ':design-system agnosticism boundary guard', run: checkR06 },
  { id: 'R07', name: 'Static UI, token & accessibility discipline guard', run: checkR07 },
  { id: 'R08', name: 'Deterministic Larimar WCAG 2.2 contrast math', run: checkR08 },
  { id: 'R09', name: 'Sensitive payload redaction guard (ScanResult)', run: checkR09 },
  { id: 'R10', name: 'Canonical documentation presence guard', run: checkR10 },
  { id: 'R11', name: 'Documentation page ceiling ratchet (200 lines)', run: checkR11 },
  { id: 'R12', name: 'Function/method length ratchet (50 lines)', run: checkR12 },
  { id: 'R13', name: 'Class public method count ratchet (10 methods)', run: checkR13 },
  { id: 'R14', name: 'Single top-level type per file ratchet', run: checkR14 },
  { id: 'R15', name: 'Control-flow nesting depth ratchet (max 2)', run: checkR15 },
  { id: 'R16', name: 'else-if chain ratchet (max 0)', run: checkR16 },
];

export function runContractChecks(rootDir = process.cwd()) {
  const results = RULES.map((rule) => {
    const errors = rule.run(rootDir);
    return { ...rule, passed: errors.length === 0, errors };
  });
  return {
    passed: results.every((r) => r.passed),
    results,
  };
}

function main() {
  const args = process.argv.slice(2);
  let rootDir = process.cwd();
  const rootIdx = args.indexOf('--root');
  if (rootIdx !== -1 && args[rootIdx + 1]) {
    rootDir = path.resolve(args[rootIdx + 1]);
  }

  const outcome = runContractChecks(rootDir);
  for (const r of outcome.results) {
    const badge = r.passed ? '[PASS]' : '[FAIL]';
    console.log(`${badge} ${r.id} ${r.name}`);
    for (const err of r.errors) {
      console.log(`       - ${err}`);
    }
  }
  const passCount = outcome.results.filter((r) => r.passed).length;
  console.log(`\nSummary: ${passCount}/${outcome.results.length} rules passed.`);
  process.exit(outcome.passed ? 0 : 1);
}

if (process.argv[1] && import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href) {
  main();
}
