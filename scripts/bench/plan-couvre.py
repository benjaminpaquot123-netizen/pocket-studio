#!/usr/bin/env python3
"""Does the plan of a tour cover everything still open? (PLAN-TOUR-10 § 9.2, G13; played by the reader-sorter.)

    scripts/bench/plan-couvre.py <plan> [--racine <depot>]

Refused (exit 1, one French sentence per gap):
  - an open retour of docs/RETOURS.md (top-level « - [ ] » line n) that the plan names neither « Rn »,
    « RETOURS.md:n » nor inside a range « Ra à Rb » / « Ra-Rb »;
  - a @KnownDefect("ID", …) of app/src or engine/ whose ID the plan does not name;
  - a « pas pris » of the last tour of docs/audits/ultra/corrections.tsv whose item (or its last id, F078 in
    t9-L5b-F078) the plan does not name;
  - a scripts/… path cited by a decision of the tour (docs/decisions/tour-N-*.md, N read in the plan's file name)
    that does not exist.
The plan's « Hors plan » section is part of the plan: naming an item there covers it. Exit 0: covered; 2: usage.
"""
import argparse
import csv
import glob
import os
import re
import sys

RANGE = re.compile(r"\bR(\d+)\s*(?:à|-|–)\s*R(\d+)\b")
PATH = re.compile(r"scripts/[A-Za-z0-9_./-]*[A-Za-z0-9_]")
KNOWN = re.compile(r'@KnownDefect\(\s*"([^"]+)"')


def read(path):
    with open(path, encoding="utf-8", errors="replace") as f:
        return f.read()


def names(plan, ident):
    return re.search(r"(?<![\w-])" + re.escape(ident) + r"(?![\w-])", plan) is not None


def open_retours(root, plan):
    path = os.path.join(root, "docs/RETOURS.md")
    if not os.path.isfile(path):
        return []
    ranges = [(int(a), int(b)) for a, b in RANGE.findall(plan)]
    gaps = []
    for n, line in enumerate(read(path).splitlines(), 1):
        if not line.startswith("- [ ]"):
            continue
        if names(plan, f"R{n}") or f"RETOURS.md:{n}" in plan or any(a <= n <= b for a, b in ranges):
            continue
        gaps.append(f"retour non fait absent du plan : docs/RETOURS.md:{n} ({line[6:70].strip()}…) : "
                    f"le nommer R{n} dans le plan ou dans son « Hors plan »")
    return gaps


def known_defects(root, plan):
    gaps = []
    for top in ("app/src", "engine"):
        for path in sorted(glob.glob(os.path.join(root, top, "**", "*.kt"), recursive=True)):
            for ident in KNOWN.findall(read(path)):
                if not names(plan, ident):
                    gaps.append(f"@KnownDefect « {ident} » ({os.path.relpath(path, root)}) absent du plan : "
                                f"le nommer dans le plan ou dans son « Hors plan »")
    return gaps


def pas_pris(root, plan):
    path = os.path.join(root, "docs/audits/ultra/corrections.tsv")
    if not os.path.isfile(path):
        return []
    with open(path, encoding="utf-8", newline="") as f:
        rows = [r for r in csv.DictReader(f, delimiter="\t") if r.get("tour", "").startswith("tour-")]
    if not rows:
        return []
    last = max(rows, key=lambda r: int(re.sub(r"\D", "", r["tour"]) or 0))["tour"]
    gaps = []
    for r in rows:
        if r["tour"] != last or (r.get("etat") or "").strip() != "pas pris":
            continue
        item = (r.get("item") or "").strip()
        if not item:
            continue
        short = item.rsplit("-", 1)[-1]
        if names(plan, item) or (re.fullmatch(r"[A-Z]+\d+", short) and names(plan, short)):
            continue
        gaps.append(f"« pas pris » du {last} absent du plan : {item} : le nommer dans le plan ou dans son « Hors plan »")
    return gaps


def decision_paths(root, plan_path):
    m = re.search(r"TOUR-(\d+)", os.path.basename(plan_path), re.IGNORECASE)
    if not m:
        return []
    gaps = []
    for path in sorted(glob.glob(os.path.join(root, f"docs/decisions/tour-{m.group(1)}-*.md"))):
        for cited in sorted(set(PATH.findall(read(path)))):
            if not os.path.exists(os.path.join(root, cited)):
                gaps.append(f"{os.path.relpath(path, root)} cite « {cited} », qui n'existe pas : "
                            f"l'écrire, ou corriger la décision")
    return gaps


def main():
    ap = argparse.ArgumentParser(description="Le plan couvre-t-il tout ce qui reste ouvert ?")
    ap.add_argument("plan")
    ap.add_argument("--racine", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
    a = ap.parse_args()
    root = os.path.abspath(a.racine)
    plan_path = a.plan if os.path.isabs(a.plan) else os.path.join(root, a.plan)
    if not os.path.isfile(plan_path):
        print(f"plan-couvre : plan introuvable : {a.plan}", file=sys.stderr)
        return 2
    plan = read(plan_path)
    gaps = open_retours(root, plan) + known_defects(root, plan) + pas_pris(root, plan) + decision_paths(root, plan_path)
    for g in gaps:
        print(f"plan-couvre : {g}")
    if gaps:
        print(f"plan-couvre : {len(gaps)} trou(s) dans {a.plan}")
        return 1
    print(f"plan-couvre : le plan couvre les retours ouverts, les @KnownDefect, les « pas pris » et les chemins cités ({a.plan})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
