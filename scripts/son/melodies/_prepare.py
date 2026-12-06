"""rendre.sh helper: swap one column's melody sound into the recipes and regenerate StyleRecipes.kt.

Never edits scripts/packs/**: the recipes are copied to TMP with the column's lead sound (and lead fx)
swapped, the catalogues are copied to TMP with the named instruments opened to recipes, and the
converter (imported, not changed) writes StyleRecipes.kt from those copies. The pack ids found in
the packs folder are accepted as "pack:<id>:<kind>" for this run only (the sel_* selections).
Refuses (exit 3, nothing written) when a sampled sound of the column is not installed in the packs folder.
"""
import argparse, glob, json, os, shutil, sys

DEFAULT_KEYS = [36, 96]


def column_entry(spec):
    """A column cell: "<sound>" or {"sound", "fx"?, "keys"?, ...}."""
    if isinstance(spec, str):
        return {"sound": spec}
    if isinstance(spec, dict) and isinstance(spec.get("sound"), str):
        return spec
    raise SystemExit(f"rendre: bad cell {spec!r}")


def installed(packs, sound):
    """None when fine, else why the sampled sound cannot play from the packs folder."""
    body = sound.split("|")[0]
    if body.startswith("pack:") or body.startswith("lib:"):
        bits = body.split(":")
        if len(bits) != 3:
            return f"{sound}: <pack>:<son> attendu"
        pack, what = bits[1], bits[2]
        manifest = os.path.join(packs, pack, "pack.json")
        if not os.path.isfile(manifest):
            return f"{sound}: le pack {pack} n'est pas installé dans {packs}"
        m = json.load(open(manifest, encoding="utf-8"))
        if body.startswith("lib:"):
            return None if m.get("instrument") else f"{sound}: {pack} n'est pas un instrument"
        kinds = {s.get("kind") for s in m.get("sounds", [])}
        return None if what in kinds else f"{sound}: {pack} n'a aucun son « {what} »"
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", required=True)
    ap.add_argument("--lot", required=True)
    ap.add_argument("--column", required=True)
    ap.add_argument("--packs", required=True)
    ap.add_argument("--tmp", required=True)
    ap.add_argument("--out", required=True, help="the StyleRecipes.kt to write")
    a = ap.parse_args()
    lot = json.load(open(a.lot, encoding="utf-8"))
    styles = lot["styles"]
    src = os.path.join(a.root, "scripts", "packs")
    recipe_files = sorted(glob.glob(os.path.join(src, "recipes", "*.json")))
    recipes = {p: json.load(open(p, encoding="utf-8")) for p in recipe_files}
    by_id = {r["id"]: r for rs in recipes.values() for r in rs}

    problems, opened = [], {}
    for sid, cols in styles.items():
        if sid not in by_id:
            problems.append(f"{sid}: style inconnu")
            continue
        lead = by_id[sid].get("lead")
        if not lead:
            problems.append(f"{sid}: pas de mélodie dans la recette")
            continue
        if a.column not in cols:
            problems.append(f"{sid}: pas de colonne {a.column}")
            continue
        if a.column == "avant":
            sound = lead.get("sound", "")
        else:
            cell = column_entry(cols[a.column])
            sound = cell["sound"]
            if sound.startswith("lib:"):
                bits = sound.split("|")[0].split(":")
                if len(bits) != 3:
                    problems.append(f"{sid}: {sound}: lib:<pack>:<son> attendu")
                    continue
                pack, part = bits[1:3]
                opened.setdefault(pack, {})[part] = cell.get("keys", DEFAULT_KEYS)
            lead["sound"] = sound
            if "fx" in cell:
                fx = [f for f in by_id[sid].get("fx", []) if f.get("on") != "lead"]
                for f in cell["fx"]:
                    fx.append(dict(f, on="lead"))
                by_id[sid]["fx"] = fx
        why = installed(a.packs, sound)
        if why:
            problems.append(f"{sid} {a.column}: {why}")
    if problems:
        print("REFUS, rien n'est rendu :\n  " + "\n  ".join(problems), file=sys.stderr)
        sys.exit(3)

    # Recipes and catalogues copied to TMP; the instruments named by the column opened there only.
    rdir = os.path.join(a.tmp, "recipes")
    os.makedirs(rdir, exist_ok=True)
    paths = []
    for p, rs in recipes.items():
        dest = os.path.join(rdir, os.path.basename(p))
        json.dump(rs, open(dest, "w", encoding="utf-8"), ensure_ascii=False)
        paths.append(dest)
    cdir = os.path.join(a.tmp, "catalogues")
    os.makedirs(cdir, exist_ok=True)
    shutil.copy(os.path.join(src, "libraries.json"), cdir)
    inst = json.load(open(os.path.join(src, "instruments.json"), encoding="utf-8"))
    for item in inst["instruments"]:
        if item["id"] in opened:
            item["recipes"] = dict(item.get("recipes") or {}, **opened[item["id"]])
    json.dump(inst, open(os.path.join(cdir, "instruments.json"), "w", encoding="utf-8"), ensure_ascii=False)
    os.environ["PS_PACK_CATALOGUES"] = cdir

    sys.path.insert(0, src)
    import recipes_to_kotlin as conv  # reads PS_PACK_CATALOGUES at import
    extra = {d for d in os.listdir(a.packs) if os.path.isfile(os.path.join(a.packs, d, "pack.json"))
             and not json.load(open(os.path.join(a.packs, d, "pack.json"), encoding="utf-8")).get("instrument")}
    conv.PACKS |= extra
    conv.main(a.out, *paths)


if __name__ == "__main__":
    main()
