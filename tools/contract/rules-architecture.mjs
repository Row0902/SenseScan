import fs from 'node:fs';
import path from 'node:path';
import { readLines, walkFiles, relPosix } from './rules-governance.mjs';

const SOURCE_FILE_CEILING = 400;
const RAW_COLOR_HEX_PATTERN = /\bColor\s*\(\s*0x[0-9A-Fa-f]{6,8}\s*\)/;
const XML_ALL_CAPS_PATTERN = /android:textAllCaps\s*=\s*"true"|name\s*=\s*"(?:android:)?textAllCaps"\s*>\s*true\s*</i;

const FORBIDDEN_DS_GRADLE_REFS = [
  ':guidance-core',
  ':core:domain',
  ':core:scanner',
  ':core:feedback',
  ':scanner-android',
  ':feedback-android',
  ':ui-android',
  ':app',
  'camera-',
  'mlkit',
  'zxing',
  'litert',
  'tensorflow',
];

const FORBIDDEN_DS_IMPORT_PATTERNS = [
  /^import\s+com\.sensescan\.guidance\b/,
  /^import\s+com\.sensescan\.scanner\b/,
  /^import\s+com\.sensescan\.feedback\b/,
  /^import\s+com\.sensescan\.ui\b/,
  /^import\s+(?:com\.ariadna|io\.github\.row0902\.ariadna)\.(?:domain|scanner|feedback|ui)\b/,
  /^import\s+androidx\.lifecycle\.ViewModel\b/,
  /^import\s+androidx\.camera\b/,
  /^import\s+com\.google\.mlkit\b/,
  /^import\s+com\.google\.zxing\b/,
  /^import\s+.*\blitert\b/i,
  /^import\s+.*\btensorflow\b/i,
];

function relativeLuminance(hex) {
  const num = parseInt(hex.replace('#', ''), 16);
  const channels = [(num >> 16) & 255, (num >> 8) & 255, num & 255].map((c) => {
    const s = c / 255;
    return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
  });
  return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2];
}

function contrastRatio(hexA, hexB) {
  const l1 = relativeLuminance(hexA);
  const l2 = relativeLuminance(hexB);
  return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
}

function parseDesignSystemPalette(markdown) {
  const sectionIdx = markdown.indexOf('### 2.2 ');
  if (sectionIdx === -1) return null;
  const rest = markdown.slice(sectionIdx);
  const nextIdx = rest.indexOf('\n### ', 1);
  const section = nextIdx === -1 ? rest : rest.slice(0, nextIdx);

  const tokens = { light: {}, dark: {} };
  for (const line of section.split(/\r?\n/)) {
    if (!line.trim().startsWith('|')) continue;
    const cols = line.split('|').map((c) => c.trim());
    if (cols.length < 6) continue;
    const names = [...cols[1].matchAll(/`([^`]+)`/g)].map((m) => m[1]);
    const lightHexes = [...cols[2].matchAll(/#[0-9A-Fa-f]{6}\b/g)].map((m) => m[0].toUpperCase());
    const darkHexes = [...cols[4].matchAll(/#[0-9A-Fa-f]{6}\b/g)].map((m) => m[0].toUpperCase());
    names.forEach((name, idx) => {
      if (lightHexes[idx]) tokens.light[name] = lightHexes[idx];
      if (darkHexes[idx]) tokens.dark[name] = darkHexes[idx];
    });
  }
  return tokens;
}

export function checkR05(rootDir) {
  const errors = [];
  const allowlistPath = path.join(rootDir, 'tools/contract/file-size-allowlist.txt');
  const allowlist = new Map();
  if (fs.existsSync(allowlistPath)) {
    readLines(allowlistPath).forEach((raw, idx) => {
      const line = raw.trim();
      if (!line || line.startsWith('#')) return;
      const match = line.match(/^(\d+)\s+(.+)$/);
      if (!match) {
        errors.push(`file-size-allowlist.txt:${idx + 1} invalid format "${line}"`);
        return;
      }
      allowlist.set(match[2].trim().replace(/\\/g, '/'), Number(match[1]));
    });
  }

  const mainKtFiles = walkFiles(rootDir, (full) => {
    const rel = relPosix(rootDir, full);
    return rel.endsWith('.kt') && /\/src\/[^/]*[Mm]ain\/kotlin\//.test(`/${rel}`);
  });

  const seen = new Set();
  for (const full of mainKtFiles) {
    const rel = relPosix(rootDir, full);
    const count = readLines(full).length;
    if (allowlist.has(rel)) {
      seen.add(rel);
      const recorded = allowlist.get(rel);
      if (count > recorded) {
        errors.push(`${rel} grew from allowlisted ${recorded} lines to ${count} lines`);
      } else if (count <= SOURCE_FILE_CEILING) {
        errors.push(`${rel} is now ${count} lines (<= ${SOURCE_FILE_CEILING}); remove stale entry from file-size-allowlist.txt`);
      }
    } else if (count > SOURCE_FILE_CEILING) {
      errors.push(`${rel} has ${count} lines (ceiling: ${SOURCE_FILE_CEILING}; decompose into Facade + collaborators)`);
    }
  }

  for (const rel of allowlist.keys()) {
    if (!seen.has(rel)) errors.push(`Stale allowlist entry (file missing or moved): ${rel}`);
  }
  return errors;
}

export function checkR06(rootDir) {
  const errors = [];
  const dsDirs = ['core/design-system', 'design-system']
    .map((rel) => ({ rel, full: path.join(rootDir, rel) }))
    .filter((entry) => fs.existsSync(entry.full));

  for (const { rel: dsRel, full: dsDir } of dsDirs) {
    const dsGradle = path.join(dsDir, 'build.gradle.kts');
    if (fs.existsSync(dsGradle)) {
      const content = fs.readFileSync(dsGradle, 'utf8');
      for (const forbidden of FORBIDDEN_DS_GRADLE_REFS) {
        if (content.includes(forbidden)) {
          errors.push(`${dsRel}/build.gradle.kts must not depend on "${forbidden}"`);
        }
      }
    }

    const dsKtFiles = walkFiles(path.join(dsDir, 'src'), (full) => {
      const rel = relPosix(rootDir, full);
      return rel.endsWith('.kt') && /\/src\/[^/]*[Mm]ain\/kotlin\//.test(`/${rel}`);
    });
    for (const full of dsKtFiles) {
      const rel = relPosix(rootDir, full);
      readLines(full).forEach((line, idx) => {
        const trimmed = line.trim();
        for (const pat of FORBIDDEN_DS_IMPORT_PATTERNS) {
          if (pat.test(trimmed)) {
            errors.push(`${rel}:${idx + 1} forbidden dependency import in :core:design-system: "${trimmed}"`);
          }
        }
      });
    }
  }
  return errors;
}

export function checkR07(rootDir) {
  const errors = [];
  const mainKtFiles = walkFiles(rootDir, (full) => {
    const rel = relPosix(rootDir, full);
    return rel.endsWith('.kt') && /\/src\/[^/]*[Mm]ain\/kotlin\//.test(`/${rel}`);
  });

  for (const full of mainKtFiles) {
    const rel = relPosix(rootDir, full);
    const isTokenPrimitiveFile =
      (rel.startsWith('core/design-system/') || rel.startsWith('design-system/')) &&
      rel.includes('/tokens/');
    const lines = readLines(full);
    const isComposable = lines.some((l) => l.includes('@Composable'));
    lines.forEach((line, idx) => {
      if (!isTokenPrimitiveFile && RAW_COLOR_HEX_PATTERN.test(line)) {
        errors.push(`${rel}:${idx + 1} raw Compose hex color literal found; use AriadnaTheme tokens`);
      }
      if (!isComposable) return;
      if (line.includes('announceForAccessibility(')) {
        errors.push(`${rel}:${idx + 1} deprecated announceForAccessibility() inside @Composable file; use LiveRegionMode`);
      }
      if (line.includes('Thread.sleep(')) {
        errors.push(`${rel}:${idx + 1} blocking Thread.sleep() inside @Composable file`);
      }
      if (/\brunBlocking\b/.test(line)) {
        errors.push(`${rel}:${idx + 1} blocking runBlocking inside @Composable file`);
      }
    });
  }

  const xmlFiles = walkFiles(rootDir, (full) => {
    const rel = relPosix(rootDir, full);
    return rel.endsWith('.xml') && /\/src\/main\/res\//.test(`/${rel}`);
  });
  for (const full of xmlFiles) {
    const rel = relPosix(rootDir, full);
    readLines(full).forEach((line, idx) => {
      if (XML_ALL_CAPS_PATTERN.test(line)) {
        errors.push(`${rel}:${idx + 1} sets textAllCaps=true (distorts screen-reader pronunciation)`);
      }
    });
  }
  return errors;
}

export function checkR08(rootDir) {
  const errors = [];
  const dsDoc = path.join(rootDir, 'docs/design-system.md');
  if (!fs.existsSync(dsDoc)) return ['Missing docs/design-system.md'];
  const palette = parseDesignSystemPalette(fs.readFileSync(dsDoc, 'utf8'));
  if (!palette) return ['Could not locate section "### 2.2 " in docs/design-system.md'];

  const checks = [
    ['light', 'primary', 'onPrimary', 4.5],
    ['light', 'primary', 'canvas', 4.5],
    ['light', 'primary', 'surfaceCard', 4.5],
    ['light', 'inkPrimary', 'canvas', 4.5],
    ['light', 'inkPrimary', 'surfaceCard', 4.5],
    ['light', 'inkSecondary', 'canvas', 4.5],
    ['light', 'inkSecondary', 'surfaceCard', 4.5],
    ['light', 'accentFocus', 'canvas', 4.5],
    ['light', 'accentFocus', 'surfaceCard', 4.5],
    ['light', 'switchTrackOff', 'canvas', 3.0],
    ['light', 'thumb', 'switchTrackOff', 3.0],
    ['light', 'danger', 'surfaceCard', 4.5],
    ['light', 'success', 'surfaceCard', 4.5],
    ['dark', 'primary', 'onPrimary', 4.5],
    ['dark', 'primary', 'canvas', 4.5],
    ['dark', 'primary', 'surfaceCard', 4.5],
    ['dark', 'primary', 'surfaceDialog', 4.5],
    ['dark', 'inkPrimary', 'canvas', 4.5],
    ['dark', 'inkPrimary', 'surfaceCard', 4.5],
    ['dark', 'inkSecondary', 'canvas', 4.5],
    ['dark', 'inkSecondary', 'surfaceCard', 4.5],
    ['dark', 'accentFocus', 'canvas', 4.5],
    ['dark', 'accentFocus', 'surfaceCard', 4.5],
    ['dark', 'accentFocus', 'surfaceDialog', 4.5],
    ['dark', 'switchTrackOff', 'canvas', 3.0],
    ['dark', 'thumb', 'switchTrackOff', 3.0],
    ['dark', 'danger', 'surfaceDialog', 4.5],
    ['dark', 'success', 'surfaceDialog', 4.5],
  ];

  for (const [mode, fgKey, bgKey, minRatio] of checks) {
    const fg = palette[mode][fgKey];
    const bg = palette[mode][bgKey];
    if (!fg || !bg) {
      errors.push(`Missing ${mode} token hex in docs/design-system.md (${fgKey}=${fg ?? 'MISSING'}, ${bgKey}=${bg ?? 'MISSING'})`);
      continue;
    }
    const ratio = contrastRatio(fg, bg);
    if (ratio < minRatio) {
      errors.push(`WCAG contrast failure [${mode}] ${fgKey} (${fg}) vs ${bgKey} (${bg}) = ${ratio.toFixed(2)}:1 (< ${minRatio.toFixed(1)}:1)`);
    }
  }
  return errors;
}

export function checkR09(rootDir) {
  const errors = [];
  const scanResultPath = path.join(rootDir, 'ui-android/src/main/kotlin/com/sensescan/ui/ScanResult.kt');
  if (!fs.existsSync(scanResultPath)) return errors;
  const content = fs.readFileSync(scanResultPath, 'utf8');
  if (!/override\s+fun\s+toString\s*\(\s*\)\s*:\s*String\s*=\s*"[^"]*redacted[^"]*"/i.test(content)) {
    errors.push('ui-android/src/main/kotlin/com/sensescan/ui/ScanResult.kt must override toString() with a redacted value');
  }
  return errors;
}
