#!/usr/bin/env python3
"""Compares 4, 6, 8 and 10 discussions on the REP cards: python3 docs/audits/ultra/prep-reparations/simule.py

A forecast, not a measure. Assumptions (declared in PLAN-REPARATIONS.md): each lot lasts the time written on its
card; lots open two by two, 10 min apart; a lot opens once every lot of an earlier wave that holds one of its files
has ENTERED (order read by verifie-fiches.py), lots holding a "grave" first, then the longest remaining chain; each
packet being checked keeps one discussion busy (the chef does no work itself), taken off the total; a packet takes up to 3 finished
lots and ENTRY minutes; `files` packets are checked side by side, stacked, and enter in order; RED of them, spread
evenly, need one more round of FIX minutes. Time 0 = the tour-17 wave is over and REP-TEXTES-0 has entered.
"""
import importlib.util, os, re, sys

here = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("v", os.path.join(here, "verifie-fiches.py"))
v = importlib.util.module_from_spec(spec); spec.loader.exec_module(v)
folder = os.path.join(v.ROOT, "docs/lots")
ENTRY, FIX, PAIR = 90, 90, 10
RED = 0.35  # share of packets not green at the first CI


def lots():
    cards, order, _, _ = v.check(folder, plan=False)
    d, grave = {}, set()
    for c in cards:
        if c["name"] in ("REP-TEXTES-0",):
            continue
        t = open(os.path.join(folder, c["name"] + ".md"), encoding="utf-8").read()
        if "** (grave" in t:
            grave.add(c["name"])
        d[c["name"]] = int(re.search(r"Durée prévue (\d+) min", t)[1])
    dep = {n: set(order.get(n, {})) - {"REP-TEXTES-0"} for n in d}
    dep["REP-CAPTURES"] = set(d) - {"REP-CAPTURES"}
    return d, dep, grave


def run(total, lines, d, dep, grave=(), red=RED):
    n, tail = total - lines, {}
    def chain(x):
        if x not in tail:
            tail[x] = (10 ** 6 if x in grave else 0) + d[x] + ENTRY + max([chain(y) for y in d if x in dep[y]] or [0])
        return tail[x]
    todo = sorted(d, key=lambda x: -chain(x))
    now, busy, queue, packs, entered, last_end = 0, {}, [], [], {}, 0
    count = peak = wait = 0
    debt, opened = 0.0, []
    while len(entered) < len(d):
        for x in [x for x, e in busy.items() if e <= now]:
            del busy[x]; queue.append((x, now))
        for p in [p for p in packs if p[0] <= now]:
            packs.remove(p)
            for x in p[1]:
                entered[x] = p[0]
        if queue and len(packs) < lines and (len(queue) >= 3 or not busy or now - queue[0][1] >= 30):
            queue.sort(key=lambda q: -chain(q[0]))
            take, queue = queue[:3], queue[3:]
            wait += sum(now - q[1] for q in take)
            debt += red
            late = FIX if debt >= 1 else 0
            debt -= 1 if late else 0
            last_end = max(now + ENTRY + late, last_end)
            packs.append((last_end, [q[0] for q in take])); count += 1
        for x in list(todo):
            if len(busy) >= n:
                break
            if dep[x] <= set(entered) and len([o for o in opened if o > now - PAIR]) < 2:
                busy[x] = now + d[x]; opened.append(now); todo.remove(x)
        peak = max(peak, len(busy))
        now += 5
        if now > 20000:
            raise SystemExit("blocked")
    side = max(e for x, e in entered.items() if "TUTO-" not in x and x != "REP-CAPTURES")
    return now / 60, side / 60, count, peak, wait / len(d), entered


def show(title, d, dep, grave):
    print(f"{title} : {len(d)} lots, {sum(d.values())/60:.0f} h de travail cumulé")
    for lines in (1, 2):
        for n in (4, 6, 8, 10):
            h, side, c, p, w, _ = run(n, lines, d, dep, grave)
            print(f"  {n:2} discussions dont {lines} à l'entrée : tout {h:4.1f} h, hors tuto et captures {side:4.1f} h, {c} paquets, {p} lots au plus, attente à l'entrée {w:3.0f} min")


if __name__ == "__main__":
    d, dep, grave = lots()
    show("Lots REP", d, dep, grave)
    for i in range(6):  # six lots of the tour-17 triage, on their own files, behind the first entries
        d[f"T17-{i}"], dep[f"T17-{i}"] = 100, {"REP-MIX"}
        dep["REP-CAPTURES"].add(f"T17-{i}")
    show("Avec 6 lots du tour 17", d, dep, grave)
    d, dep, grave = lots()
    e = run(10, 2, d, dep, grave)[-1]
    print("Ordre d'entrée prévu à 10 discussions :")
    for t in sorted(set(e.values())):
        print(f"  {t/60:4.1f} h : " + ", ".join(sorted(x for x in e if e[x] == t)))
