#!/usr/bin/env python3
"""Round 18: proof that the 300 seats see every function that can be played.
    couverture.py            # writes COUVERTURE.md and couverture.tsv from sieges-proposes.tsv and inventaire/
    couverture.py --check    # writes nothing; exit 1 if a rule is broken
Rules (docs/lots/PREP-TOUR-18.md): 2 seats at least for each function, 5 seats and 2 levels for the essential ones.
Standard library only."""
import collections
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "inventaire"))
import fonctions as F  # noqa: E402

NAMES = "lot siege lang device font mode options mission gestes profil promesse niveau".split()
IMPORTANCE = {"A": "essentielle", "B": "courante", "C": "avancée"}


def seats(path=os.path.join(HERE, "sieges-proposes.tsv")):
    """The rows of the file, with their packet number and the ids of their functions."""
    out, packet = [], 0
    for line in open(path, encoding="utf-8"):
        if line.startswith("# paquet"):
            packet = int(re.search(r"\d+", line).group())
        elif line.strip() and not line.startswith(("#", "lot\t")):
            r = dict(zip(NAMES, line.rstrip("\n").split("\t")))
            r["paquet"], r["ligne"] = packet, line
            r["fonctions"] = re.findall(r"\b([A-Z]{3}-\d{3}) = ", r["profil"])
            out.append(r)
    return out


def main(argv):
    raw, kept, _ = F.load()
    rows = seats()
    play = {i: r for i, r in kept.items() if r["banc"] != "non"}
    seen = {i: [s for s in rows if i in s["fonctions"]] for i in play}
    levels = {i: sorted({s["niveau"] for s in v}) for i, v in seen.items()}
    top = [i for i in play if play[i]["imp"] == "A"]
    bad = [f"{i}: vue par {len(seen[i])} siège(s)" for i in play if len(seen[i]) < 2]
    bad += [f"{i}: essentielle, {len(seen[i])} sièges, niveaux {levels[i]}" for i in top if len(seen[i]) < 5 or len(levels[i]) < 2]
    bad += [f"{i}: absente de l'inventaire jouable" for i in sorted({f for s in rows for f in s["fonctions"]} - set(play))]
    bad += [f"paquet {s['paquet']} {s['lot']}{s['siege']}: {len(s['fonctions'])} fonctions" for s in rows if not 3 <= len(s["fonctions"]) <= 6]
    if len(rows) != 300:
        bad.append(f"{len(rows)} sièges au lieu de 300")
    print(f"{len(rows)} sièges, {len(play)} fonctions jouables, {len(bad)} règle(s) cassée(s)")
    print("\n".join(bad))
    if "--check" in argv:
        return 1 if bad else 0

    md = ["# Tour 18 : preuve de la couverture", "",
          "Écrit par `couverture.py` ; ne pas retoucher à la main. Le détail, fonction par fonction : `couverture.tsv`.", "",
          "| Règle | Demandé | Obtenu |", "|---|---|---|",
          f"| Fonctions jouables vues | toutes ({len(play)}) | {sum(len(v) > 0 for v in seen.values())} |",
          f"| Sièges par fonction | 2 au moins | {min(map(len, seen.values()))} au moins, {sum(map(len, seen.values())) / len(play):.1f} en moyenne |",
          f"| Sièges par fonction essentielle ({len(top)}) | 5 au moins | {min(len(seen[i]) for i in top)} au moins |",
          f"| Niveaux par fonction essentielle | 2 au moins | {min(len(levels[i]) for i in top)} au moins |",
          f"| Fonctions par siège | 3 à 6 | {min(len(s['fonctions']) for s in rows)} à {max(len(s['fonctions']) for s in rows)} |",
          "", f"Pas jouables au banc : {len(kept) - len(play)} fonctions, listées à la fin de `FONCTIONS.md` pour le téléphone de Benjamin.",
          "", "## Ce que chaque paquet apporte", "",
          "« Notée » = vue par 2 sièges au moins depuis le premier paquet : `verdicts.py` peut alors rendre son verdict.", "",
          "| Après le paquet | Sièges | Gestes | Fonctions vues | Fonctions notées | Essentielles notées | Essentielles à 5 sièges |",
          "|---|---|---|---|---|---|---|"]
    for n in range(1, max(s["paquet"] for s in rows) + 1):
        c = collections.Counter(f for s in rows if s["paquet"] <= n for f in s["fonctions"])
        upto = [s for s in rows if s["paquet"] <= n]
        two = sum(c[i] > 1 for i in play)
        md.append(f"| {n} | {len(upto)} | {sum(int(s['gestes']) for s in upto)} | {sum(c[i] > 0 for i in play)} | {two} ({100 * two // len(play)} %) | "
                  f"{sum(c[i] > 1 for i in top)} sur {len(top)} | {sum(c[i] > 4 for i in top)} |")
    md += ["", "## Le mélange", "", "| Paquet | " + " | ".join(["Niveau 0", "1", "2", "3", "4", "Simple", "Pro", "Premier lancement", "Langues", "Appareils"]) + " |", "|---" * 11 + "|"]
    for n in range(1, max(s["paquet"] for s in rows) + 1):
        p = [s for s in rows if s["paquet"] == n]
        lv, mo = collections.Counter(s["niveau"] for s in p), collections.Counter(s["mode"] for s in p)
        md.append(f"| {n} | " + " | ".join(str(lv[x]) for x in "01234") + f" | {mo['simple']} | {mo['pro']} | {mo['-']} | "
                  f"{len({s['lang'] for s in p})} | {len({s['device'] for s in p})} |")
    md += ["", "Langues sur les 300 : " + ", ".join(f"{k} {v}" for k, v in collections.Counter(s["lang"] for s in rows).most_common()) + ".",
           "", "Appareils : " + ", ".join(f"{k} {v}" for k, v in collections.Counter(s["device"] for s in rows).most_common()) + ".",
           "", "Police du téléphone : " + ", ".join(f"{k} % {v}" for k, v in collections.Counter(s["font"] for s in rows).most_common()) + ".", ""]
    if bad:
        md += ["## Règles cassées", ""] + [f"- {b}" for b in bad] + [""]
    with open(os.path.join(HERE, "COUVERTURE.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(md))
    with open(os.path.join(HERE, "couverture.tsv"), "w", encoding="utf-8") as f:
        f.write("fonction\tnom\timportance\tsieges\tniveaux\tou (paquet-lot-siège)\n")
        for i in sorted(play):
            f.write("\t".join([i, play[i]["nom"], IMPORTANCE[play[i]["imp"]], str(len(seen[i])), " ".join(levels[i]),
                               " ".join(f"{s['paquet']}-{s['lot']}{s['siege']}" for s in seen[i])]) + "\n")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
