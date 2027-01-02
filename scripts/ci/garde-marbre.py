#!/usr/bin/env python3
"""Marble guard (Réglage 2, docs/REGLES-CHEF.md « Garde du marbre »): a push that removes or changes a line of
CLAUDE.md or docs/REGLES-CHEF.md must add, in the same push, a line to docs/DECISIONS.md that quotes the old text
(the whole line, or at least 30 characters of it). A pure addition needs nothing; a line moved word for word between
the two files is not a removal.
    python3 -I scripts/ci/garde-marbre.py [--base <commit>] [--head <commit>] [--integration <branch>]
The push is base..head. Base: --base, else $GARDE_MARBRE_BASE (CI: the pull request's base or the push's « before »),
else the merge base of head with origin/<integration> (a package branch: what it adds to the integration); when head is
the integration itself, its last commit (head^1..head).
Exit: 0 nothing to refuse (or nothing to check: a warning), 1 a line changed without its DECISIONS quote."""
import argparse
import difflib
import os
import re
import subprocess
import sys

MARBLE = ("CLAUDE.md", "docs/REGLES-CHEF.md")
DECISIONS = "docs/DECISIONS.md"
MIN_QUOTE = 30
NULL_SHA = re.compile(r"^0+$")


def git(*args):
    p = subprocess.run(["git", *args], capture_output=True, text=True)
    return p.returncode, p.stdout


def commit_exists(ref):
    return bool(ref) and not NULL_SHA.match(ref) and git("rev-parse", "-q", "--verify", f"{ref}^{{commit}}")[0] == 0


def norm(line):
    return " ".join(line.split())


def diff_lines(base, head, path):
    """(removed, added) non-blank lines of path between base and head, whitespace collapsed."""
    code, out = git("diff", "--no-color", "--no-renames", "--unified=0", f"{base}..{head}", "--", path)
    if code != 0:
        raise SystemExit(f"garde-marbre : git diff {base[:9]}..{head[:9]} -- {path} a échoué.")
    removed, added = [], []
    in_hunk = False     # the « --- a/… » / « +++ b/… » header comes before the first @@; a content line may start with « -- »
    for line in out.splitlines():
        if line.startswith("@@"):
            in_hunk = True
            continue
        if line.startswith("diff --git"):
            in_hunk = False
        if not in_hunk:
            continue
        if line.startswith("-") and norm(line[1:]):
            removed.append(norm(line[1:]))
        elif line.startswith("+") and norm(line[1:]):
            added.append(norm(line[1:]))
    return removed, added


def quoted(old, decisions):
    """True when one added DECISIONS line holds the whole old line or at least MIN_QUOTE characters of it in a row."""
    need = min(len(old), MIN_QUOTE)
    for line in decisions:
        if old in line:
            return True
        m = difflib.SequenceMatcher(None, old, line, autojunk=False).find_longest_match(0, len(old), 0, len(line))
        if m.size >= need:
            return True
    return False


def resolve_base(args, head):
    base = args.base or os.environ.get("GARDE_MARBRE_BASE", "")
    if commit_exists(base):
        return base, "base donnée"
    ref = f"refs/remotes/origin/{args.integration}"
    if commit_exists(ref):
        code, out = git("merge-base", head, ref)
        mb = out.strip()
        if code == 0 and mb:
            if mb != git("rev-parse", head)[1].strip():
                return mb, f"base commune avec origin/{args.integration}"
            if commit_exists(f"{head}^1"):
                return f"{head}^1", "dernier commit de l'intégration"
    return None, ""


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--base")
    ap.add_argument("--head", default="HEAD")
    ap.add_argument("--integration", default=os.environ.get("PS_INTEGRATION", "ccr-80af1a1b-mn0wec"))
    args = ap.parse_args()
    head = args.head
    base, why = resolve_base(args, head)
    if base is None:
        print("::warning::garde-marbre : aucune base pour la poussée (ni --base, ni GARDE_MARBRE_BASE, ni "
              f"origin/{args.integration}) : rien à vérifier.")
        return 0
    removed, added = {}, set()
    for path in MARBLE:
        r, a = diff_lines(base, head, path)
        removed[path] = r
        added.update(a)
    decisions = diff_lines(base, head, DECISIONS)[1]
    bad = []
    for path, lines in removed.items():
        for old in lines:
            if old in added:            # moved word for word (same file or the other one): not a removal
                continue
            if not quoted(old, decisions):
                bad.append((path, old))
    checked = sum(len(v) for v in removed.values())
    print(f"garde-marbre : {git('rev-parse', '--short=9', base)[1].strip()}..{git('rev-parse', '--short=9', head)[1].strip()} ({why}) : "
          f"{checked} ligne(s) retirée(s) ou changée(s), {len(decisions)} ligne(s) ajoutée(s) à {DECISIONS}.")
    for path, old in bad:
        shown = old if len(old) <= 160 else old[:157] + "…"
        print(f"::error title=Garde du marbre::{path} : ligne retirée ou changée sans ligne ajoutée à {DECISIONS} "
              f"qui cite l'ancien texte (au moins {MIN_QUOTE} signes) : « {shown} »")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
