# Méthode rapide : le modèle de calcul (annexe de `METHODE-RAPIDE.md`)

Le calcul reprend le modèle du plan (`docs/audits/ultra/prep-reparations/simule.py`, non modifié) et lui ajoute des boutons. Il lit les fiches (`docs/lots/*.md`, « Durée prévue … min ») et les dépendances par `docs/audits/ultra/prep-reparations/verifie-fiches.py`. Ses résultats sont des prévisions.

Boutons ajoutés : `relay` (un lot s'ouvre quand ses précédents sont **finis**, pas entrés) ; `early` (minutes d'avance sur le « fini » du précédent : relais au dernier « vert ») ; `ahead` (minutes gagnées par lot enchaîné quand ses tests rouges sont écrits d'avance) ; `entry` et `fix` (durée de la porte et d'une boucle de correction) ; `red` (part de paquets rouges) ; `pair` (palier entre deux ouvertures) ; `lines` (nombre de guichets) ; `free` (guichets comptés à part des réparateurs).

Pour le rejouer : copier les deux blocs dans un même dossier sous les noms `rapide2.py` et `reste4.py`, puis `cd` dans ce dossier et `python3 reste4.py <racine du dépôt>`. Les 18 lots notés finis dans `reste4.py` sont ceux du 2026-12-22 à 07 h 00 UTC.

## `rapide2.py`

```python
#!/usr/bin/env python3
"""Forecast of the fast method: same model as docs/audits/ultra/prep-reparations/simule.py, with four dials.

Reads the same cards through the repository's own verifie-fiches.py (read only). Dials:
  entry   minutes a packet spends at the gate (simule.py: 90)
  red     share of packets needing one more round of `fix` minutes (simule.py: 0.35)
  pair    minutes between two openings of two lots (simule.py: 10; 0 = no pacing)
  relay   a lot opens once its predecessors are FINISHED (True) instead of ENTERED (False, simule.py)
  free    gate discussions are not taken off the repairers' total (the gate has its own seats)
Usage: python3 rapide.py /path/to/repo
"""
import importlib.util, os, re, sys

root = sys.argv[1]
here = os.path.join(root, "docs/audits/ultra/prep-reparations")
spec = importlib.util.spec_from_file_location("v", os.path.join(here, "verifie-fiches.py"))
v = importlib.util.module_from_spec(spec); spec.loader.exec_module(v)
folder = os.path.join(v.ROOT, "docs/lots")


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


def run(total, lines, d, dep, grave=(), entry=90, fix=90, pair=10, red=0.35, relay=False, free=False, size=3, early=0, ahead=0):
    n, tail = (total if free else total - lines), {}
    def chain(x):
        if x not in tail:
            tail[x] = (10 ** 6 if x in grave else 0) + d[x] + entry + max([chain(y) for y in d if x in dep[y]] or [0])
        return tail[x]
    todo = sorted(d, key=lambda x: -chain(x))
    now, busy, queue, packs, entered, last_end = 0, {}, [], [], {}, 0
    finished = set()
    count = peak = wait = 0
    debt, opened = 0.0, []
    while len(entered) < len(d):
        for x in [x for x, e in busy.items() if e <= now]:
            del busy[x]; queue.append((x, now)); finished.add(x)
        for p in [p for p in packs if p[0] <= now]:
            packs.remove(p)
            for x in p[1]:
                entered[x] = p[0]
        if queue and len(packs) < lines and (len(queue) >= size or not busy or now - queue[0][1] >= 30):
            queue.sort(key=lambda q: -chain(q[0]))
            take, queue = queue[:size], queue[size:]
            wait += sum(now - q[1] for q in take)
            debt += red
            late = fix if debt >= 1 else 0
            debt -= 1 if late else 0
            last_end = max(now + entry + late, last_end)
            packs.append((last_end, [q[0] for q in take])); count += 1
        if early:
            finished |= {x for x, e in busy.items() if e - early <= now}
        for x in list(todo):
            if len(busy) >= n:
                break
            done = finished if relay else set(entered)
            if dep[x] <= done and (pair == 0 or len([o for o in opened if o > now - pair]) < 2):
                busy[x] = now + d[x] - (ahead if dep[x] and x != 'REP-CAPTURES' else 0); opened.append(now); todo.remove(x)
        peak = max(peak, len(busy))
        now += 5
        if now > 20000:
            raise SystemExit("blocked")
    side = max(e for x, e in entered.items() if "TUTO-" not in x and x != "REP-CAPTURES")
    return now / 60, side / 60, count, peak, wait / len(d)


d, dep, grave = lots()
print(f"{len(d)} lots, {sum(d.values())/60:.0f} h de travail cumulé")
cases = [
    ("plan actuel (simule.py : 10 dont 2 à l'entrée, porte 90, rouge 35 %)", dict(total=10, lines=2)),
    ("+ relais seul", dict(total=10, lines=2, relay=True)),
    ("+ porte 45 seule", dict(total=10, lines=2, entry=45, fix=45)),
    ("+ porte 60 seule", dict(total=10, lines=2, entry=60, fix=60)),
    ("+ rouge 20 % seul", dict(total=10, lines=2, red=0.20)),
    ("+ ouvertures sans palier seules", dict(total=10, lines=2, pair=0)),
    ("+ 3 guichets seuls", dict(total=10, lines=3)),
    ("relais + porte 60", dict(total=10, lines=2, relay=True, entry=60, fix=60)),
    ("relais + porte 45", dict(total=10, lines=2, relay=True, entry=45, fix=45)),
    ("relais + porte 45 + rouge 20 %", dict(total=10, lines=2, relay=True, entry=45, fix=45, red=0.20)),
    ("relais + porte 45 + rouge 20 % + sans palier", dict(total=10, lines=2, relay=True, entry=45, fix=45, red=0.20, pair=0)),
    ("tout, 3 guichets (10 en tout)", dict(total=10, lines=3, relay=True, entry=45, fix=45, red=0.20, pair=0)),
    ("tout, 10 réparateurs + 2 guichets à part", dict(total=10, lines=2, relay=True, entry=45, fix=45, red=0.20, pair=0, free=True)),
    ("tout, 10 réparateurs + 3 guichets à part", dict(total=10, lines=3, relay=True, entry=45, fix=45, red=0.20, pair=0, free=True)),
    ("tout, 14 réparateurs + 3 guichets à part", dict(total=14, lines=3, relay=True, entry=45, fix=45, red=0.20, pair=0, free=True)),
    ("tout, 18 réparateurs + 4 guichets à part", dict(total=18, lines=4, relay=True, entry=45, fix=45, red=0.20, pair=0, free=True)),
    ("tout mais porte 60 et rouge 35 % (prudent)", dict(total=10, lines=2, relay=True, entry=60, fix=60, pair=0)),
]
for name, kw in cases:
    h, side, c, p, w = run(d=d, dep=dep, grave=grave, **kw)
    print(f"{h:5.1f} h tout | {side:5.1f} h hors tuto et captures | {c:2} paquets | {p:2} lots de front | attente {w:3.0f} min | {name}")

# longest chain of writing alone (lower bound with infinite seats and a free gate)
memo = {}
def depth(x):
    if x not in memo:
        memo[x] = d[x] + max([depth(y) for y in dep[x]] or [0])
    return memo[x]
print(f"plancher : plus longue chaîne d'écriture {max(depth(x) for x in d)/60:.1f} h (captures comprises), "
      f"{max(depth(x) for x in d if x != 'REP-CAPTURES')/60:.1f} h sans le lot des captures")
```

## `reste4.py`

```python
import sys, runpy, io, contextlib
root = sys.argv[1]
sys.argv = ["rapide2.py", root]
with contextlib.redirect_stdout(io.StringIO()):
    g = runpy.run_path("rapide2.py")
d, dep, grave, run = dict(g["d"]), g["dep"], g["grave"], g["run"]
done = ["REP-T17-TEXTES-0", "REP-PLANCHE", "REP-MIX", "REP-T17-REPRISE", "REP-GUIDE", "REP-COUPE", "REP-BANC-SIEGES",
        "REP-TUTO-1", "REP-PARTAGE", "REP-PADLIVE", "REP-ECOUTE", "REP-RVM", "REP-ASSISTANT", "REP-ROBOT",
        "REP-TUTO-PARTIES", "REP-BANC-SCRIPTS", "REP-MORCEAU", "REP-TESTS"]
for x in done:
    d[x] = 5
left = [x for x in d if x not in done]
print(len(left), "lots restants,", round(sum(d[x] for x in left) / 60, 1), "h d'écriture")
B = dict(total=10, lines=2)
cases = [
    ("A  hier, porte un par un mesurée (330 min le paquet)", dict(B, entry=330, fix=90)),
    ("B  hier, porte par trois mesurée (135 min le paquet)", dict(B, entry=135, fix=90)),
    ("B' hier, porte du plan (90 min, jamais tenue cette nuit)", dict(B, entry=90, fix=90)),
    ("C  B + relais", dict(B, entry=135, fix=90, relay=True)),
    ("D  relais + un seul self-test pour tous les rejeux (porte 90)", dict(B, entry=90, fix=90, relay=True)),
    ("E  relais + pré-vol à côté (porte 60)", dict(B, entry=60, fix=60, relay=True)),
    ("F  relais + tous les contrôles côte à côte (porte 45), rouge 20 %, sans palier", dict(B, entry=45, fix=45, relay=True, red=0.20, pair=0)),
    ("G  F + relais au dernier vert (40 min plus tôt)", dict(B, entry=45, fix=45, relay=True, red=0.20, pair=0, early=40)),
    ("H  G + rouges écrits d'avance (25 min par lot enchaîné)", dict(B, entry=45, fix=45, relay=True, red=0.20, pair=0, early=40, ahead=25)),
    ("I  H, guichets en plus des dix (3 guichets)", dict(B, entry=45, fix=45, relay=True, red=0.20, pair=0, early=40, ahead=25, lines=3, free=True)),
    ("J  porte 45 sans relais (la porte seule)", dict(B, entry=45, fix=45, red=0.20, pair=0)),
    ("K  porte 90 sans relais", dict(B, entry=90, fix=90)),
    ("L  prudent : relais + porte 90, rouge 35 %", dict(B, entry=90, fix=90, relay=True)),
    ("M  prudent + relais au dernier vert", dict(B, entry=90, fix=90, relay=True, early=40)),
    ("N  relais + porte 135, 14 réparateurs + 3 guichets à part", dict(total=14, lines=3, free=True, entry=135, fix=90, relay=True)),
    ("O  F avec 14 réparateurs + 3 guichets à part", dict(total=14, lines=3, free=True, entry=45, fix=45, relay=True, red=0.20, pair=0)),
]
for name, kw in cases:
    h, side, c, p, w = run(d=d, dep=dep, grave=grave, **kw)
    print(f"{h:5.1f} h tout | {side:5.1f} h hors tuto et captures | {c:2} paquets | {p:2} de front | attente moy. {w:4.0f} min | {name}")
```
