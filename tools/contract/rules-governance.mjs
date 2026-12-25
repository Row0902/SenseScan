import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';

const CONTRACT_LINE_CEILING = 200;
const DOC_LINE_CEILING = 200;
const FORBIDDEN_HARNESS_PATTERN = /\b(Antigravity|Claude|Codex|Cursor|Engram|MCP|Gemini|Copilot)\b/i;
const TRACKED_SECRET_PATTERN = /(^|\/)keystore\.properties$|(^|\/)local\.properties$|\.(jks|keystore)$/i;

export function readLines(filePath) {
  const raw = fs.readFileSync(filePath, 'utf8');
  if (raw.length === 0) return [];
  return raw.replace(/\r\n/g, '\n').replace(/\n$/, '').split('\n');
}

export function walkFiles(dir, predicate, results = []) {
  if (!fs.existsSync(dir)) return results;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (entry.name === '.git' || entry.name === 'build' || entry.name === '.gradle' || entry.name === 'node_modules') {
      continue;
    }
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walkFiles(full, predicate, results);
    } else if (entry.isFile() && predicate(full)) {
      results.push(full);
    }
  }
  return results;
}

export function relPosix(rootDir, fullPath) {
  return path.relative(rootDir, fullPath).split(path.sep).join('/');
}

function extractBraceBlock(source, headerRegex) {
  const match = headerRegex.exec(source);
  if (!match) return null;
  const start = source.indexOf('{', match.index);
  if (start === -1) return null;
  let depth = 0;
  for (let i = start; i < source.length; i++) {
    if (source[i] === '{') depth++;
    else if (source[i] === '}') {
      depth--;
      if (depth === 0) return source.slice(start + 1, i);
    }
  }
  return null;
}

function loadRatchetList(filePath, errors) {
  const map = new Map();
  if (!fs.existsSync(filePath)) return map;
  readLines(filePath).forEach((raw, idx) => {
    const line = raw.trim();
    if (!line || line.startsWith('#')) return;
    const match = line.match(/^(\d+)\s+(.+)$/);
    if (!match) {
      errors.push(`${path.basename(filePath)}:${idx + 1} invalid format "${line}"`);
      return;
    }
    map.set(match[2].trim().replace(/\\/g, '/'), Number(match[1]));
  });
  return map;
}

export function checkR01(rootDir) {
  const errors = [];
  const contractPath = path.join(rootDir, 'CONTRACT.md');
  if (!fs.existsSync(contractPath)) return ['Missing CONTRACT.md'];
  const lines = readLines(contractPath);
  if (lines.length > CONTRACT_LINE_CEILING) {
    errors.push(`CONTRACT.md has ${lines.length} lines (ceiling: ${CONTRACT_LINE_CEILING})`);
  }
  lines.forEach((line, idx) => {
    const m = line.match(FORBIDDEN_HARNESS_PATTERN);
    if (m) errors.push(`CONTRACT.md:${idx + 1} contains forbidden harness/agent term "${m[0]}"`);
  });
  return errors;
}

export function checkR02(rootDir) {
  const errors = [];
  const templates = [
    '.github/ISSUE_TEMPLATE/bug_report.md',
    '.github/ISSUE_TEMPLATE/feature_request.md',
    '.github/PULL_REQUEST_TEMPLATE.md',
  ];
  for (const rel of templates) {
    const full = path.join(rootDir, rel);
    if (!fs.existsSync(full)) {
      errors.push(`Missing template: ${rel}`);
      continue;
    }
    const content = fs.readFileSync(full, 'utf8');
    for (const heading of ['## What', '## Why', '## Where']) {
      if (!new RegExp(`^${heading}\\b`, 'm').test(content)) {
        errors.push(`${rel} is missing required heading "${heading}"`);
      }
    }
  }
  return errors;
}

export function checkR03(rootDir) {
  const errors = [];
  const licensePath = path.join(rootDir, 'LICENSE');
  if (!fs.existsSync(licensePath)) {
    errors.push('Missing LICENSE');
  } else if (!fs.readFileSync(licensePath, 'utf8').includes('Apache License')) {
    errors.push('LICENSE does not reference "Apache License"');
  }

  const noticePath = path.join(rootDir, 'NOTICE');
  if (!fs.existsSync(noticePath)) {
    errors.push('Missing NOTICE');
  } else {
    const notice = fs.readFileSync(noticePath, 'utf8');
    if (!notice.includes('SenseScan')) errors.push('NOTICE is missing "SenseScan" attribution');
    if (!notice.includes('Baldassarre')) errors.push('NOTICE is missing "Baldassarre" attribution');
  }
  return errors;
}

export function checkR04(rootDir) {
  const errors = [];
  if (fs.existsSync(path.join(rootDir, '.git'))) {
    try {
      const tracked = execFileSync('git', ['-C', rootDir, 'ls-files'], { encoding: 'utf8' });
      for (const file of tracked.split(/\r?\n/).filter(Boolean)) {
        if (TRACKED_SECRET_PATTERN.test(file)) {
          errors.push(`Tracked secret/credential file detected: ${file}`);
        }
      }
    } catch (err) {
      errors.push(`Failed to inspect tracked files via git: ${err.message}`);
    }
  }

  const uiGradle = path.join(rootDir, 'ui-android/build.gradle.kts');
  if (fs.existsSync(uiGradle)) {
    const releaseBlock = extractBraceBlock(fs.readFileSync(uiGradle, 'utf8'), /\brelease\s*\{/);
    if (!releaseBlock) {
      errors.push('ui-android/build.gradle.kts is missing a release { } block');
      return errors;
    }
    const keys = ['GS1AR_BASE_URL', 'GS1AR_USER', 'GS1AR_PASSWORD', 'GS1AR_PROXY_URL', 'GS1AR_PROXY_KEY'];
    for (const key of keys) {
      if (!releaseBlock.includes(`"${key}"`)) {
        errors.push(`ui-android/build.gradle.kts release block does not clear ${key}`);
      }
    }
    if (!/buildConfigField\s*\(\s*"String"\s*,\s*field\s*,\s*"\\"\\""\s*\)/.test(releaseBlock)) {
      errors.push('ui-android/build.gradle.kts release block must bind GS1 buildConfigFields to empty string ""');
    }
  }
  return errors;
}

export function checkR10(rootDir) {
  const errors = [];
  for (const rel of ['docs/architecture.md', 'docs/design-system.md', 'docs/roadmap.md']) {
    const full = path.join(rootDir, rel);
    if (!fs.existsSync(full) || fs.readFileSync(full, 'utf8').trim().length === 0) {
      errors.push(`Missing or empty canonical doc: ${rel}`);
    }
  }
  return errors;
}

export function checkR11(rootDir) {
  const errors = [];
  const allowlist = loadRatchetList(path.join(rootDir, 'tools/contract/doc-size-allowlist.txt'), errors);
  const mdFiles = walkFiles(rootDir, (full) => full.endsWith('.md'));
  const seen = new Set();

  for (const full of mdFiles) {
    const rel = relPosix(rootDir, full);
    const count = readLines(full).length;
    if (allowlist.has(rel)) {
      seen.add(rel);
      const maxLines = allowlist.get(rel);
      if (count > maxLines) {
        errors.push(`${rel} grew from allowlisted ${maxLines} lines to ${count} lines (decompose into Facade + sub-docs)`);
      } else if (count <= DOC_LINE_CEILING) {
        errors.push(`${rel} is now ${count} lines (<= ${DOC_LINE_CEILING}); remove stale entry from doc-size-allowlist.txt`);
      }
    } else if (count > DOC_LINE_CEILING) {
      errors.push(`${rel} has ${count} lines (ceiling: ${DOC_LINE_CEILING}; decompose into Facade + sub-docs)`);
    }
  }

  for (const rel of allowlist.keys()) {
    if (!seen.has(rel)) errors.push(`Stale doc allowlist entry (file missing or moved): ${rel}`);
  }
  return errors;
}
