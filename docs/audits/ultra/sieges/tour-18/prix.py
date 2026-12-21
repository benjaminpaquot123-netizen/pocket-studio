#!/usr/bin/env python3
"""Round 18: price and duration of the wave, from the real costs and stamps of rounds 15 and 16.
    prix.py            # reads sieges-proposes.tsv beside this file, prints Markdown
Every assumption is a named constant below. Standard library only."""
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))
# Real points: one discussion each (gestures played, dollars, seats). Round 15 A, round 15 B, round 16.
REAL = [(454, 27.72, 8), (733, 38.07, 8), (2305, 84.43, 12)]
PER_DISCUSSION = 12          # seats one discussion can hold (200 k memory rule; round 16 held 12)
SEATS_PER_LOT = 6            # seats a to f on one self-test, played 3 by 3
SELFTEST_MIN = 20            # rounds 15 and 16: 18 to 25 min
SECONDS_PER_GESTURE = 3.7    # round 16: 12 to 14 min for 200 to 230 gestures, three seats side by side
SEAT_EDGE_MIN = 2            # start of a seat and writing of its report (assumed)
LOT_EDGE_MIN = 3             # metrics, commit, push (assumed)
OPENING_MIN = 15             # clone, reading, first build of a new machine (assumed)
STAGGER_MIN = 5              # two discussions opened every 5 min (Maven Central answers 429 beyond)
USED = 0.82                  # share of the gesture budget really played (round 16, cut seat left out: 2242 / 2750)
RATIO, CAP = 10.0, 0.5       # Benjamin: 10 $ more per hour saved at most, +50 % of the price at most


def fit(points):
    n = len(points)
    mx, my = sum(p[0] for p in points) / n, sum(p[1] for p in points) / n
    slope = sum((p[0] - mx) * (p[1] - my) for p in points) / sum((p[0] - mx) ** 2 for p in points)
    return my - slope * mx, slope


FIXED, PER_GESTURE = fit(REAL)


def lot_minutes(budget):
    waves = SEATS_PER_LOT / 3
    return SELFTEST_MIN + waves * (budget * USED * SECONDS_PER_GESTURE / 60 + SEAT_EDGE_MIN) + LOT_EDGE_MIN


def price(seats, gestures, discussions):
    return discussions * FIXED + gestures * USED * PER_GESTURE


def group(seats, budget, machines):
    """(minutes, discussions) of seats played together on that many machines, 12 seats a discussion at most."""
    lots = math.ceil(seats / SEATS_PER_LOT)
    per_disc = PER_DISCUSSION // SEATS_PER_LOT
    discussions = max(math.ceil(lots / per_disc), min(machines, lots))
    rounds = math.ceil(discussions / machines)
    each = math.ceil(lots / discussions)
    stagger = STAGGER_MIN * (math.ceil(min(machines, discussions) / 2) - 1)
    return rounds * (OPENING_MIN + each * lot_minutes(budget)) + stagger, discussions


def read_seats():
    rows = []
    with open(os.path.join(HERE, "sieges-proposes.tsv"), encoding="utf-8") as f:
        for line in f:
            if line.strip() and not line.startswith(("#", "lot\t")):
                rows.append(line.rstrip("\n").split("\t"))
    return rows


def main():
    rows = read_seats()
    packets = {}
    for i, r in enumerate(rows):
        packets.setdefault(i // 60 + 1, []).append(int(r[8]))
    total = sum(map(sum, packets.values()))
    mean = total / len(rows)
    print(f"Droite des coûts réels : {FIXED:.2f} $ par discussion + {PER_GESTURE * 100:.2f} c par geste joué "
          f"(écarts : {', '.join(f'{FIXED + PER_GESTURE * g - d:+.2f} $' for g, d, _ in REAL)})\n")
    print("| Paquet | Sièges | Gestes (budget) | Discussions | Prix | Par siège | Durée sur 5 machines |\n|---|---|---|---|---|---|---|")
    for p, g in packets.items():
        minutes, d = group(len(g), sum(g) / len(g), 5)
        c = price(len(g), sum(g), d)
        print(f"| {p} | {len(g)} | {sum(g)} | {d} | {c:.0f} $ | {c / len(g):.2f} $ | {minutes / 60:.1f} h |")
    plans = [("1 machine, paquet par paquet", 1, [60] * 5), ("5 machines, paquet par paquet", 5, [60] * 5),
             ("10 machines, paquet par paquet", 10, [60] * 5), ("10 machines, paquets 1, puis 2+3, puis 4+5", 10, [60, 120, 120])]
    res = []
    for name, m, groups in plans:
        # A lone packet of 60 needs 5 discussions: the grouped plan plays it on 5 machines.
        got = [group(s, mean, 5 if len(groups) == 3 and s == 60 else m) for s in groups]
        res.append((name, sum(x[0] for x in got) / 60, price(len(rows), total, sum(x[1] for x in got)), sum(x[1] for x in got)))
    print(f"\nTotal : {len(rows)} sièges, {total} gestes de budget, {mean:.0f} par siège, "
          f"{total * USED:.0f} joués au rythme du tour 16.\n")
    print("| Plan | Discussions | Durée | Prix | Contre 1 machine | Contre 5 machines | Ratio |\n|---|---|---|---|---|---|---|")
    base = res[0]
    for i, (name, h, c, d) in enumerate(res):
        def against(ref):
            if ref[0] == name:
                return "-", True
            saved, extra = ref[1] - h, c - ref[2]
            if saved <= 0:
                return "plus lent", False
            return f"{extra / saved:.0f} $ par heure gagnée", extra / saved <= RATIO and extra <= CAP * ref[2]
        a, oka = against(base)
        b, okb = against(res[1]) if i > 1 else ("-", True)
        print(f"| {name} | {d} | {h:.1f} h | {c:.0f} $ | {a} | {b} | {'tenu' if oka and okb else 'dépassé'} |")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
