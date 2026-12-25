/**
 * Structural analyzer for Kotlin source files (zero I/O).
 * Delegates comment/string stripping to kotlin-stripper.mjs and reports top-level types,
 * public method counts, function line spans, control-flow nesting depth, and else-if lines.
 */
import { stripKotlinCommentsAndStrings } from './kotlin-stripper.mjs';

export { stripKotlinCommentsAndStrings };

const CONTROL_KEYWORDS = new Set([
  'if',
  'else',
  'for',
  'while',
  'do',
  'when',
  'try',
  'catch',
  'finally',
]);

const NON_PUBLIC_MODIFIERS = /\b(private|protected|internal)\b/;

function countLineNumber(text, index) {
  let line = 1;
  for (let i = 0; i < index; i++) {
    if (text[i] === '\n') line++;
  }
  return line;
}

function parseTopLevelTypeHeader(header) {
  const cleaned = header.replace(/\s+/g, ' ').trim();
  if (!cleaned) return null;
  if (/\bcompanion\s+object\b/.test(cleaned)) return null;
  if (/\bobject\s*:/.test(cleaned)) return null;
  const match = cleaned.match(/\b(class|interface|object)\s+([A-Za-z_][A-Za-z0-9_]*)\b/);
  if (!match) return null;
  const idx = cleaned.indexOf(match[0]);
  if (cleaned.slice(0, idx).includes('=')) return null;
  return { kind: match[1], name: match[2] };
}

function parseFunctionHeader(header) {
  const cleaned = header.replace(/\s+/g, ' ').trim();
  if (!cleaned) return null;
  const match = cleaned.match(
    /\bfun\s+(?:<[^>]*>\s+)?(?:[A-Za-z_][A-Za-z0-9_?.<>*,\s]*\.)?(`[^`]+`|[A-Za-z_][A-Za-z0-9_]*)\s*\(/,
  );
  if (!match) return null;
  const rawName = match[1].replace(/`/g, '');
  const prefix = cleaned.slice(0, cleaned.indexOf('fun'));
  const isPublic = !NON_PUBLIC_MODIFIERS.test(prefix);
  const isOverride = /\boverride\b/.test(prefix);
  return { name: rawName, isPublic, isOverride };
}

function isControlBlockHeader(header) {
  const cleaned = header.replace(/\s+/g, ' ').trim();
  if (!cleaned) return false;
  const stripped = cleaned.replace(/^}\s*/, '').trim();
  if (/^else\s+if\b/.test(stripped)) return 'else-if';
  const lead = stripped.match(/^([a-z]+)\b/);
  if (lead && CONTROL_KEYWORDS.has(lead[1])) return lead[1];
  if (/(?:=|return|throw)\s+(if|when|try)\b/.test(stripped)) return 'expr-control';
  return false;
}

export function analyzeKotlinFile(source) {
  const stripped = stripKotlinCommentsAndStrings(source.replace(/\r\n/g, '\n'));
  const lines = stripped.split('\n');

  const elseIfLines = [];
  lines.forEach((line, idx) => {
    if (/\belse\s+if\s*\(/.test(line)) elseIfLines.push(idx + 1);
  });

  const topLevelTypes = [];
  const functions = [];
  const fnOccurrences = new Map();
  const stack = [];
  let buffer = '';
  let parenDepth = 0;
  let lineNum = 1;
  let bufferStartLine = 1;

  const currentType = () => {
    for (let i = stack.length - 1; i >= 0; i--) {
      if (stack[i].kind === 'type') return stack[i].info;
    }
    return null;
  };

  const currentFunc = () => {
    for (let i = stack.length - 1; i >= 0; i--) {
      if (stack[i].kind === 'func') return stack[i].info;
    }
    return null;
  };

  const currentControlDepth = () => {
    let depth = 0;
    for (let i = stack.length - 1; i >= 0; i--) {
      if (stack[i].kind === 'func') break;
      if (stack[i].kind === 'control') depth++;
    }
    return depth;
  };

  const recordMethodOnOwner = (fnInfo) => {
    if (!fnInfo.isPublic) return;
    const immediate = stack[stack.length - 1];
    const owner = immediate?.kind === 'type' ? immediate.info : immediate?.kind === 'companion' ? currentType() : null;
    if (owner) owner.publicMethods++;
  };

  for (let i = 0; i < stripped.length; i++) {
    const ch = stripped[i];
    if (ch === '\n') {
      lineNum++;
      if (buffer.trim().length === 0) bufferStartLine = lineNum;
      buffer += '\n';
      continue;
    }

    if (ch === '(') {
      parenDepth++;
      buffer += ch;
      continue;
    }
    if (ch === ')') {
      if (parenDepth > 0) parenDepth--;
      buffer += ch;
      continue;
    }

    if (ch === ';' && parenDepth === 0) {
      const fnHeader = parseFunctionHeader(buffer);
      if (fnHeader) recordMethodOnOwner(fnHeader);
      buffer = '';
      bufferStartLine = lineNum;
      continue;
    }

    if (ch === '{' && parenDepth === 0) {
      const trimmed = buffer.trim();
      const topDepth = stack.length === 0;
      const ownerFrame = stack[stack.length - 1];

      if (topDepth) {
        const typeInfo = parseTopLevelTypeHeader(trimmed);
        if (typeInfo) {
          const info = { ...typeInfo, line: bufferStartLine, publicMethods: 0 };
          topLevelTypes.push(info);
          stack.push({ kind: 'type', info });
          buffer = '';
          bufferStartLine = lineNum;
          continue;
        }
      }

      if (ownerFrame?.kind === 'type' && /\bcompanion\s+object\b/.test(trimmed)) {
        stack.push({ kind: 'companion' });
        buffer = '';
        bufferStartLine = lineNum;
        continue;
      }

      const hasEqualsBeforeBrace = /(^|[^=!<>])=([^=>]|$)/.test(trimmed);
      const fnInfo = !hasEqualsBeforeBrace ? parseFunctionHeader(trimmed) : null;
      if (fnInfo && (topDepth || ownerFrame?.kind === 'type' || ownerFrame?.kind === 'companion')) {
        recordMethodOnOwner(fnInfo);
        const occ = (fnOccurrences.get(fnInfo.name) || 0) + 1;
        fnOccurrences.set(fnInfo.name, occ);
        const key = occ === 1 ? fnInfo.name : `${fnInfo.name}#${occ}`;
        const funcObj = {
          name: fnInfo.name,
          key,
          startLine: bufferStartLine,
          endLine: lineNum,
          lineCount: 1,
          maxControlNesting: 0,
        };
        functions.push(funcObj);
        stack.push({ kind: 'func', info: funcObj });
        buffer = '';
        bufferStartLine = lineNum;
        continue;
      }

      const enclosingFunc = currentFunc();
      if (enclosingFunc) {
        const control = isControlBlockHeader(trimmed);
        if (control && control !== 'else-if') {
          stack.push({ kind: 'control', tag: control });
          const depth = currentControlDepth();
          if (depth > enclosingFunc.maxControlNesting) {
            enclosingFunc.maxControlNesting = depth;
          }
          buffer = '';
          bufferStartLine = lineNum;
          continue;
        }
      }

      if (hasEqualsBeforeBrace && (ownerFrame?.kind === 'type' || ownerFrame?.kind === 'companion')) {
        const eqIdx = trimmed.indexOf('=');
        const exprFn = parseFunctionHeader(trimmed.slice(0, eqIdx));
        if (exprFn) recordMethodOnOwner(exprFn);
      }

      stack.push({ kind: 'other' });
      buffer = '';
      bufferStartLine = lineNum;
      continue;
    }

    if (ch === '}' && parenDepth === 0) {
      const ownerFrame = stack[stack.length - 1];
      if ((ownerFrame?.kind === 'type' || ownerFrame?.kind === 'companion') && buffer.includes('fun ')) {
        for (const bl of buffer.split('\n')) {
          const exprFn = parseFunctionHeader(bl.includes('=') ? bl.slice(0, bl.indexOf('=')) : bl);
          if (exprFn) recordMethodOnOwner(exprFn);
        }
      }
      const popped = stack.pop();
      if (popped?.kind === 'func') {
        popped.info.endLine = lineNum;
        popped.info.lineCount = popped.info.endLine - popped.info.startLine + 1;
      }
      buffer = '';
      bufferStartLine = lineNum;
      continue;
    }

    if (buffer.trim().length === 0 && ch.trim().length > 0) {
      bufferStartLine = lineNum;
    }
    buffer += ch;

    if (parenDepth === 0 && ch === '=' && stripped[i + 1] !== '=' && stripped[i - 1] !== '!' && stripped[i - 1] !== '<' && stripped[i - 1] !== '>') {
      const ownerFrame = stack[stack.length - 1];
      if (ownerFrame?.kind === 'type' || ownerFrame?.kind === 'companion') {
        const exprFn = parseFunctionHeader(buffer.slice(0, -1));
        if (exprFn) {
          recordMethodOnOwner(exprFn);
          buffer = '';
        }
      }
    }
  }

  return {
    topLevelTypes,
    functions,
    elseIfLines,
    lineCount: countLineNumber(stripped, stripped.length),
  };
}
