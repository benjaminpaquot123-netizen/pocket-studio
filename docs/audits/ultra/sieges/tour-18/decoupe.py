#!/usr/bin/env python3
"""Round 18: the round folder of one discussion, from sieges-proposes.tsv, ready for the bench's factory.
    decoupe.py <packet 1-5> <discussion 1-5 or all> [<parent folder>]
Two lots (12 seats) per discussion: 1 = A B, 2 = C D, 3 = E F, 4 = G H, 5 = I J. Writes <parent>/p<packet>/d<discussion>/
with sieges-proposes.tsv and consignes-testeur.md: no file is shared between two discussions. Then, from the repository:
    python3 scripts/bench/fabrique-sieges.py <that folder> --tour tour-18-p<packet>
An existing folder is refused: its seats may have been played. Standard library only."""
import os
import shutil
import sys

import couverture

LOTS = {"1": "AB", "2": "CD", "3": "EF", "4": "GH", "5": "IJ"}


def main(argv):
    if len(argv) not in (2, 3) or argv[0] not in LOTS or argv[1] not in [*LOTS, "all"]:
        print(__doc__)
        return 2
    parent = argv[2] if len(argv) == 3 else os.path.relpath(couverture.HERE)
    for d in LOTS if argv[1] == "all" else [argv[1]]:
        folder = os.path.join(parent, f"p{argv[0]}", f"d{d}")
        if os.path.exists(folder):
            raise SystemExit(f"{folder} exists already: resume it, never cut it again")
        rows = [s["ligne"] for s in couverture.seats() if s["paquet"] == int(argv[0]) and s["lot"] in LOTS[d]]
        os.makedirs(folder)
        with open(os.path.join(folder, "sieges-proposes.tsv"), "w", encoding="utf-8") as f:
            f.write("\t".join(couverture.NAMES) + "\n" + "".join(rows))
        shutil.copyfile(os.path.join(couverture.HERE, "consignes-testeur.md"), os.path.join(folder, "consignes-testeur.md"))
        print(folder, len(rows), "sièges")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
