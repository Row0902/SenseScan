/**
 * Pure lexical stripper for Kotlin source text (zero I/O).
 * Blanks line comments, nested block comments, raw/regular string literals, and char
 * literals while preserving exact newline positions so line numbers stay 1:1 accurate.
 */

export function stripKotlinCommentsAndStrings(source) {
  const out = [];
  const templateBraceStack = [];
  let i = 0;
  const n = source.length;

  const pushBlank = (ch) => {
    out.push(ch === '\n' ? '\n' : ' ');
  };

  while (i < n) {
    const ch = source[i];
    const next = source[i + 1];

    if (ch === '}' && templateBraceStack.length > 0) {
      const top = templateBraceStack[templateBraceStack.length - 1];
      if (top.depth === 0) {
        templateBraceStack.pop();
        i = consumeStringBody(source, i + 1, top.raw, out, templateBraceStack);
        continue;
      }
      top.depth--;
      out.push(ch);
      i++;
      continue;
    }

    if (ch === '{' && templateBraceStack.length > 0) {
      templateBraceStack[templateBraceStack.length - 1].depth++;
      out.push(ch);
      i++;
      continue;
    }

    if (ch === '/' && next === '/') {
      while (i < n && source[i] !== '\n') {
        out.push(' ');
        i++;
      }
      continue;
    }

    if (ch === '/' && next === '*') {
      let depth = 1;
      pushBlank(source[i++]);
      pushBlank(source[i++]);
      while (i < n && depth > 0) {
        if (source[i] === '/' && source[i + 1] === '*') {
          depth++;
          pushBlank(source[i++]);
          pushBlank(source[i++]);
        } else if (source[i] === '*' && source[i + 1] === '/') {
          depth--;
          pushBlank(source[i++]);
          pushBlank(source[i++]);
        } else {
          pushBlank(source[i++]);
        }
      }
      continue;
    }

    if (ch === '"' && source[i + 1] === '"' && source[i + 2] === '"') {
      out.push(' ', ' ', ' ');
      i = consumeStringBody(source, i + 3, true, out, templateBraceStack);
      continue;
    }

    if (ch === '"') {
      out.push(' ');
      i = consumeStringBody(source, i + 1, false, out, templateBraceStack);
      continue;
    }

    if (ch === "'") {
      pushBlank(source[i++]);
      while (i < n) {
        if (source[i] === '\\' && i + 1 < n) {
          pushBlank(source[i++]);
          pushBlank(source[i++]);
          continue;
        }
        const c = source[i++];
        pushBlank(c);
        if (c === "'") break;
      }
      continue;
    }

    if (ch === '`') {
      out.push(source[i++]);
      while (i < n && source[i] !== '`') {
        out.push(source[i++]);
      }
      if (i < n) out.push(source[i++]);
      continue;
    }

    out.push(ch);
    i++;
  }

  return out.join('');
}

function consumeStringBody(source, start, isRaw, out, templateBraceStack) {
  let i = start;
  const n = source.length;
  const pushBlank = (ch) => out.push(ch === '\n' ? '\n' : ' ');

  while (i < n) {
    const ch = source[i];
    if (!isRaw && ch === '\\' && i + 1 < n) {
      pushBlank(source[i++]);
      pushBlank(source[i++]);
      continue;
    }
    if (ch === '$' && source[i + 1] === '{') {
      pushBlank(source[i++]);
      pushBlank(source[i++]);
      templateBraceStack.push({ raw: isRaw, depth: 0 });
      return i;
    }
    if (isRaw && ch === '"' && source[i + 1] === '"' && source[i + 2] === '"') {
      while (i < n && source[i] === '"') {
        pushBlank(source[i++]);
      }
      return i;
    }
    if (!isRaw && ch === '"') {
      pushBlank(source[i++]);
      return i;
    }
    pushBlank(ch);
    i++;
  }
  return i;
}
