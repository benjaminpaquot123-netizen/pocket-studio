#!/usr/bin/env python3
"""Load the raw inventory, apply the merges and the A list. `python3 fonctions.py` rewrites ../FONCTIONS.md."""
import collections, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ZONES = {"ACC": "Accueil, projets, lecture, réglages, retours", "MOR": "Le morceau : parties, ligne du temps, Mix, effets, courbes, master",
         "RYT": "Rythme : batterie, 303, sons et packs", "SYN": "Clavier, notes, sons, voix, prises, MIDI",
         "REM": "Remix d'une chanson, partage, export, vidéo", "LIV": "Live, Pad Live, défis", "TUT": "Tutos, assistant, Guide, fiche de piste"}
COLS = "id nom ecran mode chemin touches banc pourquoi imp test source".split()


def lines(name):
    with open(os.path.join(HERE, name), encoding="utf-8") as f:
        return [l.rstrip("\n") for l in f if l.strip() and not l.startswith("#")]


def load():
    """Returns (raw rows by id, kept rows by id in order, merged id -> kept id)."""
    raw = collections.OrderedDict()
    for z in ZONES:
        for l in lines(z + ".tsv"):
            r = dict(zip(COLS, l.split("\t")))
            assert r["id"] not in raw, r["id"]
            raw[r["id"]] = r
    to = {}
    for l in lines("fusions.txt"):
        ids = l.split()
        for i in ids:
            assert i in raw, f"unknown id {i}"
            assert i not in to, f"{i} merged twice"
            assert raw[i]["banc"] != "non" or len(ids) == 1, f"{i} cannot be played, do not merge it"
            to[i] = ids[0]
    top = " ".join(lines("essentielles.txt")).split()
    assert len(top) == len(set(top))
    kept = collections.OrderedDict()
    for i, r in raw.items():
        k = to.setdefault(i, i)
        if k != i:
            continue
        with_ = [m for m, t in to.items() if t == i and m != i]
        r = dict(r, avec=with_)
        r["imp"] = "A" if i in top else ("B" if r["imp"] == "A" else r["imp"])
        modes = {raw[m]["mode"] for m in with_ + [i]}
        r["mode"] = modes.pop() if len(modes) == 1 else "SP"
        kept[i] = r
    bad = [i for i in top if i not in kept or kept[i]["banc"] == "non"]
    assert not bad, f"A list: {bad}"
    return raw, kept, to


def text(raw, r):
    """What the function does, merged neighbours included; never the path."""
    return r["nom"] + "".join(" + " + raw[m]["nom"][0].lower() + raw[m]["nom"][1:] for m in r["avec"])


MODE = {"S": "Simple", "P": "Pro", "SP": "les deux"}


def main():
    raw, kept, to = load()
    play = [r for r in kept.values() if r["banc"] != "non"]
    no = [r for r in kept.values() if r["banc"] == "non"]
    n = collections.Counter(r["imp"] for r in play)
    b = collections.Counter(r["banc"] for r in play)
    short = lambda t: "aucun" if t == "aucun" else t.replace(".kt", "")
    out = [f"""# Tour 18 : toutes les fonctions que l'utilisateur peut toucher

Fichier écrit par `inventaire/fonctions.py` : ne pas le modifier à la main. Tiré du code, zone par zone ; les chemins et le nombre de touches sont lus dans le code, **jamais joués** (c'est le travail des testeurs).

- **{len(raw)} fonctions** relevées (les sept fichiers `inventaire/*.tsv`, avec le fichier et la ligne du code).
- Regroupées en **{len(kept)}** pour les notes : le même geste vu depuis deux écrans, ou des gestes voisins qui se notent ensemble (`inventaire/fusions.txt`). La colonne « Avec » dit lesquelles : rien n'est perdu.
- **{len(play)} jouables au banc** ({b['oui']} en entier, {b['partie']} en partie : l'écran se juge, pas le son, le micro ni le vrai téléphone) ; **{len(no)} non jouables**, listées à la fin pour Benjamin.
- Importance : **{n['A']} A** (5 sièges et deux niveaux au moins), {n['B']} B et {n['C']} C (2 sièges au moins).
- {sum(r['test'] == 'aucun' for r in kept.values())} n'ont **aucun test automatique** : un défaut y passerait sans alarme.

Colonnes : mode (Simple, Pro, les deux) ; chemin le plus court et nombre de touches depuis l'accueil ou un morceau ouvert ; banc (oui, partie : pourquoi) ; imp. (A, B, C) ; test automatique qui la couvre déjà.
"""]
    for z, title in ZONES.items():
        rows = [r for r in play if r["id"].startswith(z)]
        out.append(f"\n## {z} : {title} ({len(rows)})\n\n| Id | Fonction | Écran | Mode | Chemin | Touches | Banc | Imp. | Test | Avec |\n|---|---|---|---|---|---|---|---|---|---|")
        for r in rows:
            banc = "oui" if r["banc"] == "oui" else "partie : " + r["pourquoi"]
            c = [r["id"], r["nom"], r["ecran"], MODE[r["mode"]], r["chemin"], r["touches"], banc, r["imp"], short(r["test"]), ", ".join(r["avec"])]
            out.append("| " + " | ".join(x.replace("|", "/") for x in c) + " |")
    out.append(f"\n## À faire par Benjamin sur son téléphone ({len(no)})\n\nLe banc ne peut pas les jouer. Une ligne chacune : faire le geste, dire « oui » ou « non ».\n")
    out += [f"- [ ] **{r['id']}** {r['nom']}. Chemin : {r['chemin']}. (Banc : {r['pourquoi'].rstrip('.')}.)" for r in no]
    with open(os.path.join(HERE, "..", "FONCTIONS.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(out) + "\n")
    print(f"raw {len(raw)} kept {len(kept)} playable {len(play)} {dict(n)} {dict(b)} not playable {len(no)} slots {n['A']*5+(n['B']+n['C'])*2}")


if __name__ == "__main__":
    sys.exit(main())
