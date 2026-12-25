#!/usr/bin/env python3
"""Validate measured test coverage against 80% min, 90% optimal, and 95% target tiers."""

from __future__ import annotations

import argparse
import json
import sys

MIN_FLOOR = 80.0
OPTIMAL_TIER = 90.0
PERFECT_TIER = 95.0


def classify(coverage: float) -> tuple[str, int]:
    if coverage < MIN_FLOOR:
        return ("below_minimum", 1)
    if coverage < OPTIMAL_TIER:
        return ("minimum_pass", 0)
    if coverage < PERFECT_TIER:
        return ("optimal", 0)
    return ("perfect", 0)


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Check coverage against 80/90/95 thresholds.")
    parser.add_argument("--coverage", type=float, required=True, help="Measured coverage percentage (0-100)")
    parser.add_argument("--json", action="store_true", dest="as_json", help="Emit JSON result")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    if not (0.0 <= args.coverage <= 100.0):
        print("coverage must be between 0 and 100", file=sys.stderr)
        return 2

    tier, exit_code = classify(args.coverage)
    payload = {
        "coverage": args.coverage,
        "minimum_floor": MIN_FLOOR,
        "optimal_tier": OPTIMAL_TIER,
        "perfect_tier": PERFECT_TIER,
        "tier": tier,
        "passed": exit_code == 0,
    }
    if args.as_json:
        print(json.dumps(payload, indent=2))
    else:
        print(f"{tier}: {args.coverage:.2f}% (floor={MIN_FLOOR}%, optimal={OPTIMAL_TIER}%, target={PERFECT_TIER}%)")
    return exit_code


if __name__ == "__main__":
    raise SystemExit(main())
