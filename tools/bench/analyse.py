#!/usr/bin/env python3
"""Responsiveness benchmark: the figures of one run folder (ev-*.tsv), as JSON and a short table.
   analyse.py <run dir> [label]  ->  <run dir>/result.json"""
import sys, os, json, glob, statistics as st

def pct(v, q):
    if not v: return None
    v = sorted(v); return v[min(len(v) - 1, max(0, int(round(q * (len(v) - 1)))))]

def load(f):
    ev = {"act": {}, "land": {}, "free": [], "freeze": [], "start": None, "end": None, "resets": 0, "fails": [], "auto": 0, "refused": 0}
    for l in open(f, encoding="utf-8"):
        p = l.rstrip("\n").split("\t")
        k = p[0]
        if k == "ACT": ev["act"][int(p[1])] = (int(p[2]), int(p[3]), int(p[4])); ev["refused"] += len(p) > 5
        elif k == "LAND": ev["land"].setdefault(int(p[1]), int(p[2]))
        elif k == "FREE": ev["free"].append((int(p[1]), int(p[2]), int(p[3])))
        elif k == "FREEZE": ev["freeze"].append((int(p[1]), int(p[2])))
        elif k == "START": ev["start"] = (int(p[1]), int(p[2]))
        elif k == "END": ev["end"] = (int(p[1]), int(p[2]), int(p[3]), p[4])
        elif k == "RESET": ev["resets"] += 1
        elif k == "FAIL": ev["fails"].append(p[1])
        elif k == "AUTO": ev["auto"] += 1
    ev["free"].sort()
    return ev

def free_at(ev, i):
    for last, t, cpu in ev["free"]:
        if last >= i: return t
    return None

def main():
    d = sys.argv[1]; label = sys.argv[2] if len(sys.argv) > 2 else os.path.basename(d.rstrip("/"))
    cl = {os.path.basename(f)[3:-4].replace("_", ":"): load(f) for f in glob.glob(os.path.join(d, "ev-*.tsv"))}
    shown, reach, rows = {}, {}, []
    for seat, ev in cl.items():
        for i, (t0, t1, cpu) in ev["act"].items():
            fa = free_at(ev, i)
            if fa is not None: shown[i] = fa - t0
            others = [free_at(e, i) for s, e in cl.items() if s != seat]
            if others and all(o is not None for o in others): reach[i] = max(others) - t0
    def band(dct, lo, hi): return [v for i, v in dct.items() if lo <= i <= hi]
    def summ(v): return None if not v else {"n": len(v), "median": pct(v, .5), "p90": pct(v, .9), "worst": max(v)}
    clients = {}
    for seat, ev in sorted(cl.items()):
        if not ev["start"] or not ev["end"]: clients[seat] = {"incomplete": True, "fails": ev["fails"]}; continue
        dur = ev["end"][0] - ev["start"][0]; cpu = (ev["end"][1] - ev["start"][1]) / 1e6
        fz = [x[1] for x in ev["freeze"] if ev["start"][0] <= x[0] <= ev["end"][0]]
        clients[seat] = {"screen_cpu_ms": round(cpu), "screen_cpu_ms_per_step": round(cpu / max(1, ev["end"][2]), 1),
                         "frozen_ms": sum(fz), "frozen_pct": round(100 * sum(fz) / max(1, dur), 1), "worst_freeze_ms": max(fz) if fz else 0,
                         "freezes_over_500ms": sum(1 for x in fz if x > 500), "resets": ev["resets"], "refused": ev["refused"], "auto": ev["auto"],
                         "steps": ev["end"][2], "hash": ev["end"][3], "fails": ev["fails"]}
    ok = [c for c in clients.values() if not c.get("incomplete")]
    hashes = {c["hash"] for c in ok}
    res = {"label": label, "clients": len(cl), "steps_acted": len(shown),
           "click_to_shown_ms": {"all": summ(list(shown.values())), "early_1_100": summ(band(shown, 1, 100)), "late_400_600": summ(band(shown, 400, 600))},
           "reaches_every_seat_ms": {"all": summ(list(reach.values())), "early_1_100": summ(band(reach, 1, 100)), "late_400_600": summ(band(reach, 400, 600))},
           "screen_cpu_ms_per_step": {"median_client": pct([c["screen_cpu_ms_per_step"] for c in ok], .5), "worst_client": max([c["screen_cpu_ms_per_step"] for c in ok], default=None)},
           "frozen_pct": {"median_client": pct([c["frozen_pct"] for c in ok], .5), "worst_client": max([c["frozen_pct"] for c in ok], default=None)},
           "worst_freeze_ms": max([c["worst_freeze_ms"] for c in ok], default=None),
           "resets": sum(c["resets"] for c in ok), "all_same_game": len(hashes) == 1 and len(ok) == len(cl), "per_client": clients}
    json.dump(res, open(os.path.join(d, "result.json"), "w"), indent=1)
    c, r = res["click_to_shown_ms"], res["reaches_every_seat_ms"]
    f = lambda s: "-" if not s else "%d / %d / %d" % (s["median"], s["p90"], s["worst"])
    print("%s: %d clients, %d steps acted, same game everywhere: %s" % (label, res["clients"], res["steps_acted"], res["all_same_game"]))
    print("  click to shown   (median / 90%% / worst ms): all %s | early %s | late %s" % (f(c["all"]), f(c["early_1_100"]), f(c["late_400_600"])))
    print("  reaches every seat                       : all %s | early %s | late %s" % (f(r["all"]), f(r["early_1_100"]), f(r["late_400_600"])))
    print("  screen thread CPU per step: median client %s ms, worst %s ms; frozen: median %s%%, worst %s%%; worst freeze %s ms; resets %d" % (
        res["screen_cpu_ms_per_step"]["median_client"], res["screen_cpu_ms_per_step"]["worst_client"], res["frozen_pct"]["median_client"], res["frozen_pct"]["worst_client"], res["worst_freeze_ms"], res["resets"]))
main()
