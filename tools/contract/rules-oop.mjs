import fs from 'node:fs';
import path from 'node:path';
import { analyzeKotlinFile } from './kotlin-lexer.mjs';
import { walkFiles, relPosix } from './rules-governance.mjs';

export const MAX_FUNCTION_LINES = 50;
export const MAX_PUBLIC_METHODS = 10;
export const MAX_TOP_LEVEL_TYPES = 1;
export const MAX_CONTROL_NESTING = 2;

const EMPTY_ALLOWLIST = {
  longFunctions: {},
  wideClasses: {},
  multiTypeFiles: {},
  deepNesting: {},
  elseIfFiles: {},
};

function loadAllowlist(rootDir) {
  const full = path.join(rootDir, 'tools/contract/structural-allowlist.json');
  if (!fs.existsSync(full)) return EMPTY_ALLOWLIST;
  const parsed = JSON.parse(fs.readFileSync(full, 'utf8'));
  return {
    longFunctions: parsed.longFunctions || {},
    wideClasses: parsed.wideClasses || {},
    multiTypeFiles: parsed.multiTypeFiles || {},
    deepNesting: parsed.deepNesting || {},
    elseIfFiles: parsed.elseIfFiles || {},
  };
}

export function scanKotlinMetrics(rootDir) {
  const files = walkFiles(rootDir, (full) => {
    const rel = relPosix(rootDir, full);
    return rel.endsWith('.kt') && /\/src\/[^/]*[Mm]ain\/kotlin\//.test(`/${rel}`);
  });
  return files.map((full) => ({
    rel: relPosix(rootDir, full),
    metrics: analyzeKotlinFile(fs.readFileSync(full, 'utf8')),
  }));
}

function enforceRatchet(actualMap, allowedMap, ceiling, label, errors) {
  for (const [key, value] of Object.entries(actualMap)) {
    if (Object.prototype.hasOwnProperty.call(allowedMap, key)) {
      const recorded = allowedMap[key];
      if (value > recorded) {
        errors.push(`${label}: ${key} grew from allowlisted ${recorded} to ${value}`);
      } else if (value <= ceiling) {
        errors.push(`${label}: ${key} is now ${value} (<= ${ceiling}); remove stale entry from structural-allowlist.json`);
      }
    } else if (value > ceiling) {
      errors.push(`${label}: ${key} is ${value} (ceiling: ${ceiling})`);
    }
  }
  for (const key of Object.keys(allowedMap)) {
    if (!Object.prototype.hasOwnProperty.call(actualMap, key)) {
      errors.push(`${label}: stale allowlist entry (no longer present): ${key}`);
    }
  }
}

export function buildStructuralSnapshot(rootDir) {
  const snapshot = {
    longFunctions: {},
    wideClasses: {},
    multiTypeFiles: {},
    deepNesting: {},
    elseIfFiles: {},
  };
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    for (const fn of metrics.functions) {
      if (fn.lineCount > MAX_FUNCTION_LINES) {
        snapshot.longFunctions[`${rel}::${fn.key}`] = fn.lineCount;
      }
      if (fn.maxControlNesting > MAX_CONTROL_NESTING) {
        snapshot.deepNesting[`${rel}::${fn.key}`] = fn.maxControlNesting;
      }
    }
    for (const type of metrics.topLevelTypes) {
      if (type.publicMethods > MAX_PUBLIC_METHODS) {
        snapshot.wideClasses[`${rel}::${type.name}`] = type.publicMethods;
      }
    }
    if (metrics.topLevelTypes.length > MAX_TOP_LEVEL_TYPES) {
      snapshot.multiTypeFiles[rel] = metrics.topLevelTypes.length;
    }
    if (metrics.elseIfLines.length > 0) {
      snapshot.elseIfFiles[rel] = metrics.elseIfLines.length;
    }
  }
  // Sort keys deterministically for stable diffs.
  for (const section of Object.keys(snapshot)) {
    const sorted = {};
    for (const k of Object.keys(snapshot[section]).sort()) {
      sorted[k] = snapshot[section][k];
    }
    snapshot[section] = sorted;
  }
  return snapshot;
}

export function checkR12(rootDir) {
  const errors = [];
  const allow = loadAllowlist(rootDir).longFunctions;
  const actual = {};
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    for (const fn of metrics.functions) {
      const key = `${rel}::${fn.key}`;
      if (fn.lineCount > MAX_FUNCTION_LINES || Object.prototype.hasOwnProperty.call(allow, key)) {
        actual[key] = fn.lineCount;
      }
    }
  }
  enforceRatchet(actual, allow, MAX_FUNCTION_LINES, 'Function > 50 lines', errors);
  return errors;
}

export function checkR13(rootDir) {
  const errors = [];
  const allow = loadAllowlist(rootDir).wideClasses;
  const actual = {};
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    for (const type of metrics.topLevelTypes) {
      const key = `${rel}::${type.name}`;
      if (type.publicMethods > MAX_PUBLIC_METHODS || Object.prototype.hasOwnProperty.call(allow, key)) {
        actual[key] = type.publicMethods;
      }
    }
  }
  enforceRatchet(actual, allow, MAX_PUBLIC_METHODS, 'Class > 10 public methods', errors);
  return errors;
}

export function checkR14(rootDir) {
  const errors = [];
  const allow = loadAllowlist(rootDir).multiTypeFiles;
  const actual = {};
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    if (metrics.topLevelTypes.length > MAX_TOP_LEVEL_TYPES || Object.prototype.hasOwnProperty.call(allow, rel)) {
      actual[rel] = metrics.topLevelTypes.length;
    }
  }
  enforceRatchet(actual, allow, MAX_TOP_LEVEL_TYPES, 'File > 1 top-level type', errors);
  return errors;
}

export function checkR15(rootDir) {
  const errors = [];
  const allow = loadAllowlist(rootDir).deepNesting;
  const actual = {};
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    for (const fn of metrics.functions) {
      const key = `${rel}::${fn.key}`;
      if (fn.maxControlNesting > MAX_CONTROL_NESTING || Object.prototype.hasOwnProperty.call(allow, key)) {
        actual[key] = fn.maxControlNesting;
      }
    }
  }
  enforceRatchet(actual, allow, MAX_CONTROL_NESTING, 'Control nesting > 2', errors);
  return errors;
}

export function checkR16(rootDir) {
  const errors = [];
  const allow = loadAllowlist(rootDir).elseIfFiles;
  const actual = {};
  for (const { rel, metrics } of scanKotlinMetrics(rootDir)) {
    if (metrics.elseIfLines.length > 0 || Object.prototype.hasOwnProperty.call(allow, rel)) {
      actual[rel] = metrics.elseIfLines.length;
    }
  }
  enforceRatchet(actual, allow, 0, 'else-if chain count > 0', errors);
  return errors;
}
