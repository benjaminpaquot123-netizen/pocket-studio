#!/usr/bin/env python3
"""Round 18: price and duration of the wave, from the real costs and stamps of rounds 15 and 16.
    prix.py            # reads sieges-proposes.tsv beside this file, prints Markdown
Every assumption is a named constant below. Standard library only."""
import couverture

# Real points: one discussion each (gestures played, dollars, seats). Round 15 A, round 15 B, round 16.
# Round 18, wave 1, discussions d1, d2, d3: dollars estimated from counted tokens (no price shown any more), cut seats
# included. Discussions d4 and d5 are left out: their ETAT.md only gives this very line's own estimate (49 $ and 61 $).
# d3 was first written 88 $ at an assumed price; the real cost read later was 47.07 $ (p3/d3/ETAT.md).
# Wave 2: p2 d2, p2 d4, p3 d1, p3 d5, dollars estimated from counted tokens at the public price. The six others are left
# out: p2 d1, p2 d5, p3 d2, p3 d4 only give this line's own estimate, p2 d3 and p3 d3 used the assumed price above.
REAL = [(454, 27.72, 8), (733, 38.07, 8), (2305, 84.43, 12), (1188, 43.0, 12), (1217, 75.0, 12), (1249, 47.07, 12),
        (1050, 50.0, 12), (1014, 53.0, 12), (1025, 53.0, 12), (1451, 64.0, 12)]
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


def lot_minutes(budgets):
    """One lot: its self-test, then its seats three by three; the slowest seat of three sets the pace."""
    waves = [budgets[i:i + 3] for i in range(0, len(budgets), 3)]
    return SELFTEST_MIN + sum(max(w) * USED * SECONDS_PER_GESTURE / 60 + SEAT_EDGE_MIN for w in waves) + LOT_EDGE_MIN


def price(gestures, discussions):
    return discussions * FIXED + gestures * USED * PER_GESTURE


def together(discussions, machines):
    """Minutes of these discussions (each a list of lots) on that many machines, opened two by two."""
    free = [STAGGER_MIN * (i // 2) for i in range(min(machines, len(discussions)))]
    for lots in sorted(discussions, key=lambda d: -sum(map(lot_minutes, d))):
        i = free.index(min(free))
        free[i] += OPENING_MIN + sum(map(lot_minutes, lots))
    return max(free)


def read_packets():
    """packets[p] = its ten lots, each the list of its seats' gesture budgets."""
    packets = {}
    for s in couverture.seats():
        packets.setdefault(s["paquet"], {}).setdefault(s["lot"], []).append(int(s["gestes"]))
    return {p: list(lots.values()) for p, lots in packets.items()}


def main():
    packets = read_packets()
    total = sum(sum(map(sum, lots)) for lots in packets.values())
    seats = sum(len(lot) for lots in packets.values() for lot in lots)
    per = PER_DISCUSSION // SEATS_PER_LOT
    pairs = {p: [lots[i:i + per] for i in range(0, len(lots), per)] for p, lots in packets.items()}
    alone = {p: [[lot] for lot in lots] for p, lots in packets.items()}
    print(f"Droite des coûts réels : {FIXED:.2f} $ par discussion + {PER_GESTURE * 100:.2f} c par geste joué "
          f"(écarts : {', '.join(f'{FIXED + PER_GESTURE * g - d:+.2f} $' for g, d, _ in REAL)})\n")
    print("| Paquet | Sièges | Gestes (budget) | Discussions | Prix | Par siège | Durée sur 5 machines |\n|---|---|---|---|---|---|---|")
    for p, lots in packets.items():
        g, n = sum(map(sum, lots)), sum(map(len, lots))
        c = price(g, len(pairs[p]))
        print(f"| {p} | {n} | {g} | {len(pairs[p])} | {c:.0f} $ | {c / n:.2f} $ | {together(pairs[p], 5) / 60:.1f} h |")
    plans = [("1 machine", [pairs[p] for p in packets], 1),
             ("5 machines, paquet par paquet", [pairs[p] for p in packets], 5),
             ("10 machines, paquet par paquet (6 sièges par machine)", [alone[p] for p in packets], 10),
             ("5 machines pour le paquet 1, puis 10 pour 2+3, puis 10 pour 4+5", [pairs[1], pairs[2] + pairs[3], pairs[4] + pairs[5]], 10)]
    print(f"\nTotal : {seats} sièges, {total} gestes de budget, {total / seats:.0f} par siège, {total * USED:.0f} joués au rythme du tour 16. "
          f"Si tous les budgets sont joués jusqu'au bout : {price(total / USED, sum(map(len, pairs.values()))):.0f} $.\n")
    print("| Plan | Discussions | Durée des sièges | Prix | Surcoût par heure gagnée, contre 1 machine | Contre 5 machines | Ratio |\n|---|---|---|---|---|---|---|")
    res = []
    for name, waves, machines in plans:
        d = sum(map(len, waves))
        res.append((name, sum(together(w, machines) for w in waves) / 60, price(total, d), d))
    for i, (name, h, c, d) in enumerate(res):
        def against(ref):
            saved, extra = ref[1] - h, c - ref[2]
            return f"{extra / saved:.0f} $", extra / saved <= RATIO and extra <= CAP * ref[2]
        a, oka = against(res[0]) if i else ("-", True)
        b, okb = against(res[1]) if i > 1 else ("-", True)
        print(f"| {name} | {d} | {h:.1f} h | {c:.0f} $ | {a} | {b} | {'tenu' if oka and okb else 'dépassé'} |")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
