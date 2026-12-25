#!/usr/bin/env python3
"""page.py <lot> <dossier MP3> [--out page.html]: the listening page of a melody lot.

Per style: « avant », « A », « B », each with an honest three-word label (where the sound comes from),
its MP3 (<style>-<col>.mp3 next to the page), three buttons « garder », « bof », « non » and a note.
On top: « À écouter d'abord » and « Copier mes notes » (the text of every choice, built from the page's
own state, so it works with no storage at all). Choices are kept in the page's data (db collection
« choix », document <style>-<colonne>) when the viewer can write, and in localStorage as a fallback.
"""
import argparse
import html
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
COLS = [("avant", "Avant"), ("a", "A"), ("b", "B")]


def family_names():
    sys.path.insert(0, str(ROOT / "scripts" / "packs"))
    try:
        import recipes_to_kotlin as conv
        return {sid: label for sid, (label, _fam) in conv.NAMES.items()}
    except Exception:  # noqa: BLE001 - names are a nicety; ids still work
        return {}


def label_of(cell):
    """Three words or fewer saying where the sound comes from."""
    if isinstance(cell, dict) and cell.get("etiquette"):
        return " ".join(str(cell["etiquette"]).split()[:3])
    sound = (cell.get("sound") if isinstance(cell, dict) else cell) or ""
    sound = sound.split("|")[0]
    kind, _, rest = sound.partition(":")
    if kind == "pack":
        return f"échantillon {rest.split(':')[-1]}"
    if kind == "lib":
        return f"{rest.split(':')[-1]} multi-notes"
    if kind == "gm":
        return "instrument General MIDI"
    if kind == "kit":
        return "kit de batterie"
    return "synthé maison"


def load_lot(path):
    p = Path(path)
    if not p.exists():
        p = ROOT / "docs" / "sons" / "melodies" / f"{path}.json"
    return json.loads(p.read_text()), p.stem


def build(lot, lot_name, mp3_dir):
    names = family_names()
    mp3_dir = Path(mp3_dir)
    styles = []
    for sid, cells in lot["styles"].items():
        entries = []
        for col, title in COLS:
            if col not in cells:
                continue
            mp3 = f"{sid}-{col}.mp3"
            entries.append({"col": col, "titre": title, "etiquette": label_of(cells[col]),
                            "mp3": mp3, "present": (mp3_dir / mp3).exists()})
        styles.append({"id": sid, "nom": names.get(sid, sid), "sons": entries})
    first = lot.get("d_abord") or [styles[0]["id"]] if styles else []
    return {"lot": lot.get("lot", lot_name), "d_abord": first, "styles": styles}


TEMPLATE = Path(HERE / "page_template.html")


def render(data):
    blob = json.dumps(data, ensure_ascii=False).replace("<", "\\u003c")
    page = TEMPLATE.read_text()
    return page.replace("__TITLE__", html.escape(f"Écoute {data['lot']}")).replace("__DATA__", blob)


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("lot")
    ap.add_argument("mp3_dir")
    ap.add_argument("--out", help="page file (default: <dossier MP3>/page.html)")
    a = ap.parse_args()
    lot, name = load_lot(a.lot)
    data = build(lot, name, a.mp3_dir)
    missing = [s["mp3"] for st in data["styles"] for s in st["sons"] if not s["present"]]
    out = Path(a.out or Path(a.mp3_dir) / "page.html")
    out.write_text(render(data))
    print(out)
    if missing:
        print("MP3 absents : " + ", ".join(missing), file=sys.stderr)


if __name__ == "__main__":
    main()
