#!/usr/bin/env python3
"""Lightweight static anti-slop checker with text and JSON reporting."""

from __future__ import annotations

import argparse
import json
from pathlib import Path
import re

MAX_FILE_LINES = 400
SOURCE_EXTENSIONS = {".ts", ".tsx", ".rs", ".py", ".kt"}
SLOP_RULES: list[tuple[str, re.Pattern[str]]] = [
    ("todo_fixme", re.compile(r"\b(?:TODO|FIXME)\b", re.IGNORECASE)),
    ("bare_except_pass", re.compile(r"except\s*:\s*pass")),
    ("console_log", re.compile(r"\bconsole\.log\(")),
    ("empty_catch_block", re.compile(r"catch\s*(?:\([^)]*\))?\s*\{\s*\}")),
]


def audit_file(path: Path) -> list[dict[str, object]]:
    findings: list[dict[str, object]] = []
    lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
    if len(lines) > MAX_FILE_LINES:
        findings.append(
            {
                "file": str(path),
                "line": 1,
                "rule": "file_line_budget",
                "severity": "major",
                "message": f"{len(lines)} lines exceeds {MAX_FILE_LINES}-line budget",
            }
        )
    for line_no, line in enumerate(lines, start=1):
        for rule_name, pattern in SLOP_RULES:
            if not pattern.search(line):
                continue
            findings.append(
                {
                    "file": str(path),
                    "line": line_no,
                    "rule": rule_name,
                    "severity": "blocker" if rule_name == "bare_except_pass" else "major",
                    "message": f"matches {pattern.pattern}",
                }
            )
    return findings


def collect_files(targets: list[Path], excludes: set[str]) -> list[Path]:
    resolved: list[Path] = []
    for target in targets:
        if not target.exists():
            continue
        candidates = (
            [target]
            if target.is_file()
            else [p for p in target.rglob("*") if p.is_file() and p.suffix in SOURCE_EXTENSIONS]
        )
        for path in candidates:
            path_str = str(path)
            if any(part in excludes or part in path_str for part in excludes):
                continue
            resolved.append(path)
    return sorted(set(resolved))


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Audit source files for AI slop and size budgets.")
    parser.add_argument("paths", nargs="*", default=["."], help="Files or directories to audit")
    parser.add_argument("--json", action="store_true", dest="as_json", help="Emit JSON report")
    parser.add_argument(
        "--exclude",
        action="append",
        default=[],
        help="Path substring or directory name to skip (repeatable)",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    files = collect_files([Path(p) for p in args.paths], set(args.exclude))
    findings: list[dict[str, object]] = []
    for file_path in files:
        findings.extend(audit_file(file_path))

    if args.as_json:
        payload = {
            "audited_files": len(files),
            "issue_count": len(findings),
            "findings": findings,
        }
        print(json.dumps(payload, indent=2))
    else:
        for item in findings:
            print(f"{item['file']}:{item['line']}: [{item['rule']}] {item['message']}")

    return 1 if findings else 0


if __name__ == "__main__":
    raise SystemExit(main())
