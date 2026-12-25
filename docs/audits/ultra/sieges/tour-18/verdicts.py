#!/usr/bin/env python3
"""Round 18: each function's verdict from the seats' reports, by the rules of GRILLE.md.
    verdicts.py <folder> [<folder> ...]   # reads every rapport.md below; prints a TSV
    verdicts.py --selftest
Standard library only."""
import glob
import os
import re
import statistics
import sys

LINE = re.compile(r"^\s*-\s*fonction\s*:\s*([A-Z]{3}-\d{3})\b(.*)$")
SOLO, HELP, NO = "seul", "aide", "non"


def parse(text):
    """[(id, {field: value})] of a report's « - fonction: » lines."""
    out = []
    for raw in text.splitlines():
        m = LINE.match(raw)
        if m:
            f = {}
            for part in m.group(2).split("|"):
                if ":" in part:
                    k, v = part.split(":", 1)
                    f[k.strip().lower()] = v.strip()
            out.append((m.group(1), f))
    return out


def mark(value):
    m = re.match(r"^([0-5])(?:\s*/\s*5)?$", value or "")
    return int(m.group(1)) if m else None


def counts(f):
    """A mark counts with a proof, unless the bench alone kept the tester from judging a function that was found."""
    return bool(re.search(r"#\d+", f.get("preuve", ""))) and not (
        f.get("marche", "").startswith("pas jug") and f.get("trouvee") != NO)


def verdict(notes):
    """(verdict, reasons) of the marks of one function."""
    notes = [n for n in notes if counts(n)]
    if len(notes) < 2:
        return "pas jugée", ""
    found = [n for n in notes if n.get("trouvee") in (SOLO, HELP)]
    broken = sum(n.get("marche") == "non" for n in found)
    partly = sum(n.get("marche") == "en partie" for n in found)
    if broken >= 2 or (found and broken * 2 >= len(found)):
        return "cassée", "marche"
    easy = [m for m in (mark(n.get("facile")) for n in notes) if m is not None]
    made = [m for m in (mark(n.get("faite")) for n in found) if m is not None]
    why = []
    if 3 * sum(n.get("trouvee") == SOLO for n in notes) < 2 * len(notes) or not easy or statistics.median(easy) < 4:
        why.append("accès")
    if found and (not made or statistics.median(made) < 4):
        why.append("façon")
    if broken or 4 * partly > len(found):
        why.append("marche")
    return ("à améliorer", ", ".join(why)) if why else ("bonne", "")


def main(argv):
    if argv == ["--selftest"]:
        return selftest()
    if not argv:
        print(__doc__)
        return 2
    by = {}
    for folder in argv:
        for path in sorted(glob.glob(os.path.join(folder, "**", "rapport.md"), recursive=True)):
            with open(path, encoding="utf-8") as f:
                for fid, note in parse(f.read()):
                    by.setdefault(fid, []).append(note)
    print("fonction\tnotes\tverdict\tpourquoi")
    for fid in sorted(by):
        v, why = verdict(by[fid])
        print(f"{fid}\t{sum(map(counts, by[fid]))}\t{v}\t{why}")
    return 0


def selftest():
    def n(found, works, easy, made, proof="#12"):
        return parse(f"- fonction: ACC-001 | trouvee: {found} | gestes: 3 | marche: {works} | facile: {easy} | "
                     f"faite: {made} | preuve: {proof} | pourquoi: x")[0][1]
    good, broken = n("seul", "oui", 5, 4), n("seul", "non", 4, 0)
    lost = n("non", "pas jugé", 0, "-")
    cases = [
        ([good], "pas jugée"), ([good, n("seul", "oui", 5, 5, "-")], "pas jugée"),
        ([good, n("seul", "pas jugé", "-", "-")], "pas jugée"),
        ([good, good], "bonne"), ([good, good, n("aide", "oui", 2, 4)], "bonne"),
        ([good, broken], "cassée"), ([good, good, good, broken], "à améliorer"),
        ([good, good, good, broken, broken], "cassée"), ([lost, lost], "à améliorer"),
        ([good, n("aide", "oui", 2, 4)], "à améliorer"), ([good, good, n("seul", "en partie", 4, 3)], "à améliorer"),
    ]
    bad = [(i, verdict(c), want) for i, (c, want) in enumerate(cases) if verdict(c)[0] != want]
    print("verdicts.py:", f"{len(cases) - len(bad)}/{len(cases)}", bad or "ok")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
