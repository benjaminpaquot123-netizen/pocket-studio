#!/usr/bin/env python3
"""Round 18: the 300 seats, from parcours.txt (written by hand) to sieges-proposes.tsv (the factory's 12 columns).
    generateur.py      # writes sieges-proposes.tsv: 5 packets of 60 rows, lots A to J of 6 seats in each packet
Same input, same output: nothing is drawn at random (a fixed seed only shuffles languages, phones and people).
Packets are filled greedily: each next seat is the one that brings the most functions not seen yet, the important ones
first, and a parcours gives one seat at most to a packet (its two levels are then judged by two different waves).
Standard library only."""
import collections
import os
import random
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "inventaire"))
import fonctions as F  # noqa: E402

ZONES = dict(A="ACC", M="MOR", Y="RYT", S="SYN", R="REM", L="LIV", T="TUT")
PACKETS, PER_PACKET, PER_LOT = 5, 60, 6
TUTO_LOTS = [1, 1, 1, 1, 2]   # lots of tutorials (250 gestures) in each packet: kept together, so the other lots stay short
STYLES = {
    "acid_house": "acid house", "acid_techno": "acid techno", "acidcore": "acidcore", "afro_house": "afro house",
    "afrobeats": "afrobeats", "amapiano": "amapiano", "boom_bap": "boom bap", "deep_house": "deep house",
    "detroit": "techno de Detroit", "disco": "disco", "dnb": "drum & bass", "drill": "drill", "dubstep": "dubstep",
    "gabber": "gabber", "grime": "grime", "hard_techno": "hard techno", "house": "house",
    "industrial_techno": "techno industrielle", "jersey_club": "jersey club", "jump_up": "jump up", "jungle": "jungle",
    "liquid_dnb": "liquid drum & bass", "lofi": "lofi", "minimal": "minimal", "neurofunk": "neurofunk",
    "phonk": "phonk", "pop": "pop", "reggaeton": "reggaeton", "retro_techno": "techno rétro", "riddim": "riddim",
    "speed_garage": "speed garage", "synthwave": "synthwave", "tech_house": "tech house", "techno": "techno",
    "trance": "trance", "trap": "trap", "uk_garage": "UK garage",
}
# Per packet of 60: the languages, the phones, the font sizes, the themes.
LANGS = {"fr": 18, **{l: 3 for l in "en nl es pt-BR de it pl tr id hi ar ja ko zh-CN".split()}}
DEVICES = dict(phone=22, phone360=10, phone411=10, phoneLand=4, tablet8=5, tablet11Land=4, foldable=5)
FONTS = {"100": 45, "130": 11, "200": 4}
THEMES = {"studio": 42, "night": 12, "daltonien": 6}
HANDS = {"": 50, "une": 6, "gauche": 4}
LEVELS = {
    "0": ("curieux, jamais fait de musique, abandonne vite", (12, 74)),
    "1": ("débutant motivé, a regardé deux vidéos, veut y arriver", (13, 66)),
    "2": ("niveau moyen, fait de la musique de temps en temps sur un téléphone", (16, 58)),
    "3": ("confirmé, connaît les pistes, les effets et le mixage", (18, 55)),
    "4": ("pro, vient d'un logiciel sur ordinateur, va vite et compare tout", (22, 60)),
}
LIVES = """travaille à l'hôpital|conduit un bus|enseigne en primaire|tient une boulangerie|répare des vélos|travaille de nuit dans un entrepôt
élève trois enfants|code des sites web|coiffe à domicile|cuisine dans un restaurant|livre des colis|garde des enfants
travaille à la banque|monte des vidéos|anime un club de danse|vend des fleurs|répond au téléphone toute la journée|pose du carrelage
étudie le droit|cherche du travail|travaille dans une ferme|joue au théâtre le week-end|entraîne une équipe de foot|tient un bar
dessine des bijoux|travaille dans un musée|conduit des trains|fait du son dans une petite salle|peint des façades|accueille les gens à l'hôtel""".replace("\n", "|").split("|")
YOUNG = "est au collège|est au lycée|passe ses soirées sur les jeux vidéo|chante dans la chorale de l'école|danse le mercredi".split("|")
OLD = "est à la retraite|chante dans une chorale|jardine et écoute la radio|garde ses petits-enfants|a joué de l'accordéon autrefois".split("|")
HABITS = """lit tout avant de toucher|ne lit presque rien et touche ce qui brille|a dix minutes devant soi|a de gros doigts et vise mal
revient toujours en arrière pour vérifier|râle dès qu'un mot est en anglais|a peur de tout effacer|compare avec l'appli de son frère
pose le téléphone sur la table|demande de l'aide dès que ça coince|essaie tout, même ce qui ne sert à rien|veut finir avant d'embellir
oublie où était le bouton|aime que ce soit rangé|s'énerve après deux essais ratés|prend son temps et note tout
a mal aux yeux le soir|cherche toujours un raccourci|n'aime pas les longues explications|veut entendre tout de suite
tape deux fois quand ça ne répond pas|cherche d'abord dans les menus|cherche d'abord sur l'écran, jamais dans les menus|veut épater ses amis
déteste perdre son travail|change d'avis souvent|suit les conseils à la lettre|refuse les conseils par principe
utilise surtout le pouce|fait autre chose en même temps""".replace("\n", "|").split("|")


def parcours():
    raw, kept, to = F.load()
    out = []
    with open(os.path.join(HERE, "parcours.txt"), encoding="utf-8") as f:
        for line in f:
            if line.startswith("#") or not line.strip():
                continue
            pid, levels, mode, mission, options, gestures, ids, wish, promises = line.rstrip("\n").split("|")
            ids = [to[f"{ZONES[t[0]]}-{int(t[1:]):03d}"] for t in ids.split()]
            out.append(dict(id=pid, levels=levels, mode=mode, mission=mission, options=options, gestures=int(gestures or 120),
                            ids=ids, wish=wish, promises=promises))
    return out, raw, kept


def modes(p):
    """level position -> mode; « SP » gives Simple to the lower half of its levels and Pro to the others."""
    if p["mode"] in "RSP" and len(p["mode"]) == 1:
        return [{"R": "-", "S": "simple", "P": "pro"}[p["mode"]]] * len(p["levels"])
    order = sorted(range(len(p["levels"])), key=lambda i: p["levels"][i])
    half = (len(order) + 1) // 2
    out = [""] * len(order)
    for n, i in enumerate(order):
        out[i] = "simple" if n < half else "pro"
    return out


def what_only(raw, r):
    """What a function does, for a brief: no path, no screen name (finding it is the test), no merged neighbour said twice."""
    out = []
    for i in [r["id"], *r["avec"]]:
        t = re.sub(r"\s*\([^)]*\)", "", raw[i]["nom"])
        short = re.sub(r",?\s+(depuis|dans l'onglet|dans la page|dans le menu|sur l'écran) .*$", "", t)
        t = (short if len(short) >= 12 else t).strip()
        t = t if not out else t[0].lower() + t[1:]
        if t.lower() not in [o.lower() for o in out]:
            out.append(t)
    return " + ".join(out[:3])


def with_style(wish, label):
    """« un morceau {style} » stays; « ton {style} » becomes « ton morceau techno »."""
    wish = re.sub(r"(?<!morceau )(?<!partie )(?<!rythme )(?<!parties )(?<!beat )(?<!set )(?<!cours )(?<!chanson )\{style\}", "morceau {style}", wish)
    return wish.replace("{style}", label)


def packets(all_seats, kept):
    """The seats in the order they are played: 5 packets, each the 60 seats that bring the most at that moment."""
    seen, levels, left, out = collections.Counter(), collections.defaultdict(set), list(all_seats), []
    worth = {"A": (12, 8, 4, 3, 3), "B": (4, 2), "C": (2, 1)}
    quota = collections.Counter(s["level"] for s in all_seats)
    copies = collections.Counter(s["p"]["id"] for s in left)

    def gain(s, used):
        g = 0.0
        for k in s["p"]["ids"]:
            w = worth[kept[k]["imp"]]
            g += w[seen[k]] if seen[k] < len(w) else 0
            if kept[k]["imp"] == "A" and len(levels[k]) == 1 and s["level"] not in levels[k]:
                g += 2
        return g - 3.0 * max(0, used[s["level"]] - quota[s["level"]] / PACKETS)

    for n in range(PACKETS):
        chosen, used, taken = [], collections.Counter(), set()
        want = {True: TUTO_LOTS[n] * PER_LOT, False: PER_PACKET - TUTO_LOTS[n] * PER_LOT}
        while len(chosen) < PER_PACKET:
            ok = [s for s in left if s["p"]["id"] not in taken and want[s["tuto"]] > 0]
            if not ok:
                raise SystemExit(f"packet {n + 1}: not enough parcours left for {want}")
            # A parcours with as many seats left as packets left must give one now.
            must = [s for s in ok if copies[s["p"]["id"]] >= PACKETS - n]
            best = max(must or ok, key=lambda s: (gain(s, used), s["p"]["id"], s["level"]))
            left.remove(best)
            copies[best["p"]["id"]] -= 1
            chosen.append(best)
            taken.add(best["p"]["id"])
            used[best["level"]] += 1
            want[best["tuto"]] -= 1
            for k in best["p"]["ids"]:
                seen[k] += 1
                levels[k].add(best["level"])
        out.append([s for s in chosen if not s["tuto"]] + [s for s in chosen if s["tuto"]])
    return out


def deal(table, rng):
    deck = [k for k, n in table.items() for _ in range(n)]
    assert len(deck) == PER_PACKET, (len(deck), table)
    rng.shuffle(deck)
    return deck


def swap_until(deck, fine):
    """Exchanges cards until every seat's card is fine for it."""
    for i in range(len(deck)):
        if not fine(i, deck[i]):
            j = next((j for j in range(len(deck)) if fine(i, deck[j]) and fine(j, deck[i])), None)
            if j is None:
                raise SystemExit(f"no card for seat {i}")
            deck[i], deck[j] = deck[j], deck[i]
    return deck


def main():
    table, raw, kept = parcours()
    seats = [dict(p=p, level=l, mode=m, n=n, tuto="tuto" in p["mission"])
             for p in table for n, (l, m) in enumerate(zip(p["levels"], modes(p)))]
    if len(seats) != PACKETS * PER_PACKET:
        raise SystemExit(f"{len(seats)} seats, {PACKETS * PER_PACKET} wanted")
    rng = random.Random(18)
    langs_of, styles, people = collections.defaultdict(set), list(STYLES), set()
    rng.shuffle(styles)
    out = [
        "# Tour 18 : 300 sièges, écrits par generateur.py à partir de parcours.txt : ne pas modifier à la main.",
        "# 5 paquets de 60 lignes dans l'ordre ; dans chaque paquet, lots A à J de 6 sièges (a à f). decoupe.py en fait un dossier par paquet.",
        "\t".join("lot siege lang device font mode options mission gestes profil promesse niveau".split()),
    ]
    turn = 0
    for n, packet in enumerate(packets(seats, kept)):
        lang = swap_until(deal(LANGS, rng), lambda i, l: l not in langs_of[packet[i]["p"]["id"]])
        device = deal(DEVICES, rng)
        font = swap_until(deal(FONTS, rng), lambda i, f: not (f == "200" and device[i] == "phoneLand"))
        theme = deal(THEMES, rng)
        hand = swap_until(deal(HANDS, rng), lambda i, h: not h or device[i] in ("phone", "phone360", "phone411"))
        out.append(f"# paquet {n + 1}")
        for i, s in enumerate(packet):
            p, level = s["p"], s["level"]
            langs_of[p["id"]].add(lang[i])
            words, (young, old) = LEVELS[level]
            while True:
                age = rng.randint(young, old)
                life = rng.choice(YOUNG if age < 18 else OLD if age > 63 else LIVES)
                habit = rng.choice(HABITS)
                if (life, habit) not in people:
                    people.add((life, habit))
                    break
            style, turn = styles[turn % len(styles)], turn + 1
            wish = with_style(p["wish"], STYLES[style])
            what = " ; ".join(f"{k} = {what_only(raw, kept[k])}" for k in p["ids"])
            mission = p["mission"] if p["mission"] != "tuto" else "tuto-facile" if s["mode"] == "simple" else "tuto-pro"
            options = [o for o in p["options"].split(";") if o]
            if s["mode"] == "-":
                options.append("fresh=reel")
            elif theme[i] != "studio":
                options.append(f"theme={theme[i]}")
            if hand[i]:
                options.append(f"main={hand[i]}")
            profile = f"{age} ans, {life} ; {words} ; {habit}. Création : {wish} Fonctions : {what}"
            profile = re.sub(r"\s+", " ", profile)
            out.append("\t".join([chr(65 + i // PER_LOT), "abcdef"[i % PER_LOT], lang[i], device[i], font[i], s["mode"],
                                  ";".join(options) or "-", mission, str(p["gestures"]), profile, p["promises"], level]))
    with open(os.path.join(HERE, "sieges-proposes.tsv"), "w", encoding="utf-8") as f:
        f.write("\n".join(out) + "\n")
    print(len(seats), "sièges,", sum(s["p"]["gestures"] for s in seats), "gestes")


if __name__ == "__main__":
    main()
