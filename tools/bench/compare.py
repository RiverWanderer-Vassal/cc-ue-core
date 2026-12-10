#!/usr/bin/env python3
"""Responsiveness benchmark: a run's result.json against the baseline. Exit 1 if it is noticeably worse.
   compare.py <baseline.json> <result.json> [tolerance, default 0.25]
A figure is worse when it is above baseline x (1 + tolerance) and also more than its slack above it (small figures
wander from run to run). The game must also have come out the same on every client."""
import sys, json
CHECKS = [  # (name, path, slack)
  ("screen-thread CPU per step, median client (ms)", ("screen_cpu_ms_per_step", "median_client"), 5),
  ("screen-thread CPU per step, worst client (ms)",  ("screen_cpu_ms_per_step", "worst_client"), 5),
  ("click to shown, 90% (ms)",                       ("click_to_shown_ms", "all", "p90"), 100),
  ("click to shown, late game 90% (ms)",             ("click_to_shown_ms", "late_400_600", "p90"), 100),
  ("reaches every seat, 90% (ms)",                   ("reaches_every_seat_ms", "all", "p90"), 150),
  ("time frozen, median client (%)",                 ("frozen_pct", "median_client"), 3),
  ("worst freeze (ms)",                              ("worst_freeze_ms",), 300),
]
def get(d, p):
    for k in p:
        if d is None: return None
        d = d.get(k)
    return d
b, r = json.load(open(sys.argv[1])), json.load(open(sys.argv[2])); tol = float(sys.argv[3]) if len(sys.argv) > 3 else 0.25
bad = []
print("%-48s %10s %10s" % ("", b.get("label", "baseline"), r.get("label", "this run")))
for name, path, slack in CHECKS:
    x, y = get(b, path), get(r, path)
    if x is None or y is None: print("%-48s %10s %10s" % (name, x, y)); continue
    worse = y > x * (1 + tol) and y - x > slack
    print("%-48s %10s %10s%s" % (name, x, y, "   WORSE" if worse else ""))
    if worse: bad.append(name)
if not r.get("all_same_game"): bad.append("the game differed between clients"); print("the game differed between clients: FAIL")
print("RESULT " + ("FAIL: " + "; ".join(bad) if bad else "OK"))
sys.exit(1 if bad else 0)
