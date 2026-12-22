#!/usr/bin/env python3
"""Checks the REP repair cards: python3 docs/audits/ultra/prep-reparations/verifie-fiches.py [cards dir]

Proves that no file sits in two lots of the same wave, that each hot file has one lot per wave
(one lot at all for the six shared ones, unless the plan's paragraph « Un seul propriétaire pour chaque
fichier… » names every lot that shares it, with its wave), that paths exist, that a card holds in 40 lines, that a
defect is in one lot only, that a lot outside the tuto holds no tuto text, that the test classes
and the pre-flight call named by the card are right, and that the plan (lot, length, price) and the
cards agree. Prints, for a rolling
opening, which lot must have entered before which other. `selftest` plants faults and must see them.
"""
import fnmatch, glob, os, re, sys, shutil, subprocess, tempfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../../.."))
PLAN = os.path.join(ROOT, "docs/audits/ultra/PLAN-REPARATIONS.md")
HOT = ["app/ui/AppRoot.kt", "app/ui/AppSpaces.kt", "TopBar.kt", "Spaces.kt", "RhythmViewModel.kt", "i18n/I18n.kt"]
# Written by the red commits the card asks to cherry-pick.
TO_COME = {"BoardAnswerInSightTest.kt", "BenchShareMenuPicksTest.kt"}


def braces(p):
    m = re.search(r"\{([^{}]*)\}", p)
    return [p] if not m else [q for x in m[1].split(",") for q in braces(p[:m.start()] + x + p[m.end():])]


def card(path):
    text = open(path, encoding="utf-8").read()
    name = os.path.basename(path)[:-3]
    wave = re.search(r"Vague (\d)", text)
    # Up to the forbidden ones, whether they have their own heading or follow in the same paragraph (« Interdits : »).
    zone = re.split(r"^## |\bInterdits? ?:", text.split("## Fichiers permis\n", 1)[1], maxsplit=1, flags=re.M)[0]
    old, new = (zone.split("\nNeufs :", 1) + [""])[:2]
    pats = [q for t in re.findall(r"`([^`]+/[^`]+)`", old) for q in braces(t)]
    fresh = [q for t in re.findall(r"`([^`]+/[^`]+)`", new) for q in braces(t)]
    fresh += re.findall(r"`(Rep\w+\*Test\.kt)`", new)
    ids = re.findall(r"^\d+\. \*\*([^*]+)\*\*", text, re.M)
    end = "\n".join(l for l in text.split("\n") if l.startswith(("Fin :", "Puis :", "`scripts/bench/")))
    size = re.search(r"Durée prévue (\d+) min, prix prévu (\d+) \$", text)
    return dict(name=name, end=end, size=size.groups() if size else None, wave=int(wave[1]) if wave else 0, old=pats, new=fresh, ids=ids,
                lines=text.count("\n") + (not text.endswith("\n")))


def files(pats):
    out = set()
    for p in pats:
        out |= {os.path.relpath(f, ROOT) for f in glob.glob(os.path.join(ROOT, p), recursive=True) if os.path.isfile(f)} or {p}
    return out


def shared(a, b):
    both = a["files"] & b["files"]
    for p in a["old"] + a["new"]:
        for q in b["old"] + b["new"]:
            if p == q or fnmatch.fnmatch(p, q) or fnmatch.fnmatch(q, p):
                both.add(p)
    return both


def admitted():
    """{file name: {lot: its wave, or None when not written}}: the sharing the plan writes, in its paragraph on the
    files everybody touches (« `AppRoot.kt` = T17-REPRISE (1), APPROOT (3) ; … »; « REP- » may be left out)."""
    doc = open(PLAN, encoding="utf-8").read()
    para = re.search(r"^Un seul propriétaire pour chaque fichier.*$", doc, re.M)
    out = {}
    for names, lots in re.findall(r"((?:`[^`]+`(?:, | et )?)+) = ([^;`]+)", para[0] if para else ""):
        for lot, wave in re.findall(r"\b([A-Z][A-Z0-9]*(?:-[A-Z0-9]+)*)\b(?: \((\d)\))?", lots):
            for f in re.findall(r"`([^`]+)`", names):
                known = out.setdefault(os.path.basename(f), {})
                lot = "REP-" + lot.removeprefix("REP-")
                known[lot] = int(wave) if wave else known.get(lot)
    return out


def check(folder, plan=True):
    bad = []
    tree = subprocess.run(["git", "-C", ROOT, "ls-files", "*.kt"], capture_output=True, text=True, check=True).stdout
    known = {os.path.basename(f)[:-3] for f in tree.split()} | {f[:-3] for f in TO_COME}
    cards = [card(p) for p in sorted(glob.glob(os.path.join(folder, "REP-*.md")))]
    for c in cards:
        c["files"] = files(c["old"])
        if c["lines"] > 40:
            bad.append(f"{c['name']} : {c['lines']} lignes")
        if not c["old"]:
            bad.append(f"{c['name']} : aucun fichier lu")
        bad += [f"{c['name']} : fichier introuvable {f}" for f in c["files"]
                if not os.path.exists(os.path.join(ROOT, f)) and os.path.basename(f) not in TO_COME]
        if "TUTO-" not in c["name"]:
            bad += [f"{c['name']} : texte du tuto {f}" for f in sorted(c["files"])
                    if re.search(r"/i18n/[^/]+/tuto[^/]*\.json$|/resources/tutos/", f)]
        bad += [f"{c['name']} : classe de test introuvable {t}"
                for t in sorted(set(re.findall(r"(?<![\w*-])[A-Z]\w+Test\b(?!\*)", c["end"])) - known)]
        if "« fichiers:" not in c["end"]:
            bad.append(f"{c['name']} : ligne « fichiers: » du rapport non demandée")
        if f"pre-vol.sh rep {c['name'][4:].lower()}`" not in c["end"]:
            bad.append(f"{c['name']} : appel du pré-vol absent ou faux")
    order = {}
    for i, a in enumerate(cards):
        for b in cards[i + 1:]:
            both = shared(a, b)
            if both and a["wave"] == b["wave"]:
                bad += [f"vague {a['wave']} : {f} dans {a['name']} et {b['name']}" for f in sorted(both)]
            elif both:
                x, y = sorted((a, b), key=lambda c: c["wave"])
                order.setdefault(y["name"], {})[x["name"]] = sorted(os.path.basename(f) for f in both)
    written = admitted()
    for h in HOT:
        own = [c for c in cards if any(f.endswith("/" + h) for f in c["files"])]
        lots = written.get(os.path.basename(h), {})
        stray = [c["name"] for c in own if c["name"] not in lots]
        if len(own) > 1 and stray:
            bad.append(f"{h} : {len(own)} lots ({', '.join(c['name'] for c in own)}), non écrit dans le plan : {', '.join(stray)}")
        elif len(own) > 1:
            bad += [f"{h} : {c['name']} écrit en vague {lots[c['name']]}, sa fiche dit {c['wave']}" for c in own
                    if lots[c["name"]] not in (None, c["wave"])]
    for w in {c["wave"] for c in cards}:
        t = [c["name"] for c in cards if c["wave"] == w and "TUTO-" in c["name"]]
        if len(t) > 1:
            bad.append(f"vague {w} : plusieurs lots tuto ({', '.join(t)})")
    place = {}
    for c in cards:
        for d in c["ids"]:
            if d in place:
                bad.append(f"{d} : dans {place[d]} et {c['name']}")
            place[d] = c["name"]
    if plan:
        doc = open(PLAN, encoding="utf-8").read()
        table = dict(re.findall(r"^\| ([A-Za-z0-9+-]+) \| ouvert[^|]*\|[^|]*\| (REP-[A-Z0-9-]+) \|", doc, re.M))
        size = {n: (d, p) for n, d, p in re.findall(r"^\| \d \| \[(REP-[A-Z0-9-]+)\].*?\| (\d+) min \| (\d+) \$ \|", doc, re.M)}
        bad += [f"{c['name']} : durée ou prix, plan {size.get(c['name'])}, fiche {c['size']}" for c in cards if size.get(c["name"]) != c["size"]]
        bad += [f"{d} : plan {table.get(d)}, fiche {place.get(d)}" for d in sorted(set(table) | set(place)) if table.get(d) != place.get(d)]
    return cards, order, bad, place


def selftest():
    src = os.path.join(ROOT, "docs/lots")
    faults = {
        "conflit de fichier": ("REP-MIX", "## Fichiers permis\n", "## Fichiers permis\n`app/src/main/java/com/pocketstudio/app/remix/{CutScreen,StemBoardScreen}.kt` ; "),
        "conflit par motif": ("REP-MIX", "/rep_mix.json", "/rep_*.json"),
        "fichier introuvable": ("REP-MIX", "## Fichiers permis\n", "## Fichiers permis\n`app/src/Nulle.kt` ; "),
        "défaut en double": ("REP-MIX", "1. **", "1. **T12-51** x\n2. **"),
        "trop long": ("REP-MIX", "## Interdits", "\n" * 30 + "## Interdits"),
        "texte du tuto hors tuto": ("REP-MOTS", "/ar/{nav,", "/ar/{tuto,nav,"),
        "classe de test absente": ("REP-PLANCHE", "et : BoardAnswerInSightTest", "et : NullePartTest"),
        "pré-vol faux": ("REP-MIX", "pre-vol.sh rep mix`", "pre-vol.sh`"),
        "rapport sans fichiers": ("REP-MIX", "« fichiers: <ceux de la fiche> », ", ""),
        "durée changée": ("REP-MIX", "Durée prévue 1", "Durée prévue 9"),
    }
    ok = True
    base = set(check(src)[2])
    for what, (lot, a, b) in faults.items():
        with tempfile.TemporaryDirectory() as d:
            for p in glob.glob(os.path.join(src, "REP-*.md")):
                shutil.copy(p, d)
            p = os.path.join(d, lot + ".md")
            t = open(p, encoding="utf-8").read()
            assert a in t, (what, a)
            open(p, "w", encoding="utf-8").write(t.replace(a, b, 1))
            seen = [b for b in check(d)[2] if b not in base]
            print(f"{'vu' if seen else 'PAS VU'} : {what} ({seen[0] if seen else '-'})")
            ok &= bool(seen)
    return ok


if __name__ == "__main__":
    if sys.argv[1:] == ["selftest"]:
        sys.exit(0 if selftest() else 1)
    cards, order, bad, place = check(sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "docs/lots"))
    for w in sorted({c["wave"] for c in cards}):
        print(f"vague {w} : " + ", ".join(c["name"] for c in cards if c["wave"] == w))
    print("Ordre imposé par un fichier commun (ouverture en continu) :")
    for lot, before in sorted(order.items()):
        print(f"  {lot} après " + " ; ".join(f"{k} ({', '.join(v[:3])}{'…' if len(v) > 3 else ''})" for k, v in sorted(before.items())))
    print(f"{len(cards)} fiches, {len(place)} défauts, {len(bad)} faute(s)")
    print("\n".join("FAUTE " + b for b in bad))
    sys.exit(1 if bad else 0)
