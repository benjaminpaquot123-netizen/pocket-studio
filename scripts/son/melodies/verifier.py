#!/usr/bin/env python3
"""Check the melody lots (docs/sons/melodies/*.json, or the files given).

Rules: a proposed melody sound (any column but "avant") serves 2 styles at most over all the lots,
never two styles of the same app family (NAMES of scripts/packs/recipes_to_kotlin.py), never twice in
one file; A and B of a style come from two different "pistes". Exit 1 with the reasons, else 0.
A sound is its writing without the "|fallback", plus its fx when it has some (the house synth dressed
with other effects is another proposal).
"""
import glob, json, os, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))


def families():
    sys.path.insert(0, os.path.join(ROOT, "scripts", "packs"))
    import recipes_to_kotlin as conv
    return {sid: fam for sid, (_, fam) in conv.NAMES.items()}


def key(cell):
    if isinstance(cell, str):
        cell = {"sound": cell}
    k = cell["sound"].split("|")[0].strip()
    if cell.get("fx"):
        k += " +fx " + json.dumps(cell["fx"], sort_keys=True, ensure_ascii=False)
    return k


def check(paths, fam):
    errors, uses = [], {}
    for path in paths:
        name = os.path.basename(path)
        try:
            lot = json.load(open(path, encoding="utf-8"))
            styles = lot["styles"]
        except Exception as e:  # noqa: BLE001 - any unreadable lot is an error to report
            errors.append(f"{name}: illisible ({e})")
            continue
        seen = {}
        for sid, cols in styles.items():
            if sid not in fam:
                errors.append(f"{name}: style inconnu {sid}")
            pistes = {}
            for col, cell in cols.items():
                if col == "avant":
                    continue
                k = key(cell)
                if k in seen:
                    errors.append(f"{name}: {k} sert deux fois dans le fichier ({seen[k]} et {sid} {col})")
                seen[k] = f"{sid} {col}"
                uses.setdefault(k, []).append((name, sid, col))
                if col in ("a", "b"):
                    piste = cell.get("piste") if isinstance(cell, dict) else None
                    pistes[col] = None if piste is None else str(piste).strip()
            if "a" in pistes and "b" in pistes:
                if pistes["a"] is None or pistes["b"] is None:
                    errors.append(f"{name}: {sid}: la piste de A et de B doit être écrite")
                elif pistes["a"] == pistes["b"]:
                    errors.append(f"{name}: {sid}: A et B viennent de la même piste ({pistes['a']})")
                if pistes.get("a") == "5":
                    errors.append(f"{name}: {sid}: A ne vient jamais de la piste 5")
    for k, where in uses.items():
        chosen = where  # every proposal column (avant is never counted)
        styles = sorted({w[1] for w in chosen})
        if len(styles) > 2:
            errors.append(f"{k} sert à {len(styles)} styles (2 au plus) : {', '.join(styles)}")
        by_fam = {}
        for s in styles:
            by_fam.setdefault(fam.get(s), []).append(s)
        for f, ss in by_fam.items():
            if len(ss) > 1:
                errors.append(f"{k} sert à deux styles de la famille {f} : {', '.join(ss)}")
    return errors


def main(argv):
    paths = argv or sorted(p for p in glob.glob(os.path.join(ROOT, "docs", "sons", "melodies", "*.json")))
    errors = check(paths, families())
    for e in errors:
        print("NON", e)
    print(f"verifier: {len(paths)} fichier(s), {len(errors)} problème(s)")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
