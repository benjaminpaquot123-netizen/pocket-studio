#!/usr/bin/env python3
"""The tests rerun once by the CI (Réglage 2, -Ptest.retry), and the attempts of a rerun job (lot REP-BANC-RELANCE).

  tests-relances.py liste <xml dir> --out <file> [--source <test root>]…
        In each shard, after the tests: names every test red then green on its only rerun, one « class#method<TAB>first
        message » per line. Fails (exit 1) when the rerun hides something: a test red then skipped, or a test skipped
        without its reason that no @Ignore of the source explains (« shards.py check » would go blind on new @Ignore).

  tests-relances.py reprise <dir> --shards N --essai A --out <file>
        In the job « build », once the artifacts tests-shard-<k>-essai-<a> are in <dir>: moves each shard's last attempt
        up to A to <dir>/<k>, where « shards.py check » reads it (« rerun failed jobs » replays the red shards only: a
        green one keeps its first attempt; a shard dead before its artifact stays red by needs.tests.result). Writes the
        list of the whole run: the tests rerun in the attempts read, and those of an older attempt, red or rerun
        there, that are green in the one read. Fails (exit 1) when a red of an older attempt is skipped or absent in
        the one read: nothing says it is flaky.

Nothing is pushed: the lines enter docs/audits/ultra/INSTABLES.md at the packet's entry commit.
"""
import argparse
import glob
import importlib.util
import os
import re
import sys
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("shards", os.path.join(HERE, "shards.py"))
shards = importlib.util.module_from_spec(spec)
spec.loader.exec_module(shards)
RELANCES = os.path.join("build", "shard", "relances.txt")


def cases(xml_dir):
    """Every <testcase> of a folder's TEST-*.xml, with its « class#method »."""
    for path in sorted(glob.glob(os.path.join(xml_dir, "TEST-*.xml"))):
        for case in ET.parse(path).getroot().iter("testcase"):
            yield f"{case.get('classname')}#{case.get('name')}", case


def shard_cases(shard_dir):
    """The app's cases, and :project-model:test's (shard 1; never rerun in the job)."""
    for xml_dir in (shards.XML_DIR, shards.MODEL_XML_DIR):
        yield from cases(os.path.join(shard_dir, xml_dir))


def first_message(case):
    for kind in ("flakyFailure", "flakyError"):
        node = case.find(kind)
        if node is not None:
            return " ".join((node.get("message") or "").split())[:200]
    return None


def is_red(case):
    return case.find("failure") is not None or case.find("error") is not None


def replays(test, kept):
    """What became, in the attempt read, of a test red in an older one: « vert », « rouge », or None (skipped, absent).
    A red of the class itself (its set-up, its loading, its machine) has no testcase once it plays: its tests answer."""
    if test in kept:
        return kept[test]
    owner, _, method = test.partition("#")
    if owner.startswith("Gradle Test "):  # name = the class, or « failed to execute tests » (the test machine died)
        verdicts = {v for t, v in kept.items() if t.split("#")[0] == method or t.split("#")[0].endswith("." + method)}
        if not verdicts:  # no class to look at: a class without a result is refused by « shards.py check »
            verdicts = set(kept.values()) if " " in method else set()
    elif method in ("classMethod", "initializationError", "executionError"):
        verdicts = {v for t, v in kept.items() if t.split("#")[0] == owner}
    else:
        return None
    return "rouge" if "rouge" in verdicts else "vert" if "vert" in verdicts else None


def write(path, rows):
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write("".join(r + "\n" for r in rows))


def cmd_liste(args):
    rows, problems = [], []
    for test, case in cases(args.dir):
        message = first_message(case)
        if message is None or is_red(case):
            continue
        if case.find("skipped") is not None:
            problems.append(f"{test} est tombé puis s'est sauté à sa relance : un rouge ({message})")
        else:
            rows.append(f"{test}\t{message}")
    bare = {}   # top-level class -> its skips without an assumption's reason
    for name, _tests, _skipped, _red, _seconds, ignored in shards.read_suites(args.dir):
        if ignored:
            bare[shards.top_level(name)] = bare.get(shards.top_level(name), 0) + ignored
    declared = shards.source_ignores(args.source, bare)
    for cls, count in sorted(bare.items()):
        if count > declared.get(cls, 0):
            problems.append(f"{cls} saute {count} test(s) sans raison dans le XML pour {declared.get(cls, 0)} @Ignore dans "
                            "la source : la relance a perdu la raison d'un « assume » (KeepAssumptionReason, app/build.gradle.kts)")
    write(args.out, rows)
    print(f"{len(rows)} test(s) rerun once and green on the rerun")
    for r in rows:
        print("::warning title=Test relancé (instable)::" + r.replace("\t", " : "))
    for p in problems:
        print(f"::error title=Relance::{p}")
    return 1 if problems else 0


def cmd_reprise(args):
    rows, lost = [], []
    for k in range(1, args.shards + 1):
        found = {}
        for path in glob.glob(os.path.join(args.dir, f"tests-shard-{k}-essai-*")):
            m = re.fullmatch(r"tests-shard-\d+-essai-(\d+)", os.path.basename(path))
            if m and int(m.group(1)) <= args.essai:
                found[int(m.group(1))] = path
        if not found:
            print(f"shard {k}/{args.shards} : aucun artefact")
            continue
        last = max(found)
        print(f"shard {k}/{args.shards} : tentative {last}" + ("" if last == args.essai else f" (rien de la tentative {args.essai})"))
        kept = {test: "rouge" if is_red(case) else None if case.find("skipped") is not None else "vert"
                for test, case in shard_cases(found[last])}
        lines = {}
        for attempt, path in sorted(found.items()):
            relances = os.path.join(path, RELANCES)
            for line in shards.lines_of(relances) if os.path.exists(relances) else []:
                test, _, message = line.partition("\t")
                if attempt == last:
                    lines[test] = message
                elif kept.get(test) == "vert":
                    lines[test] = f"(relancé à la tentative {attempt}) {message}"
            if attempt == last:
                continue
            for test, case in shard_cases(path):
                half = first_message(case) if case.find("skipped") is not None else None  # red, then skipped: « liste »
                if not is_red(case) and half is None:
                    continue
                now = replays(test, kept)
                if now is None:
                    lost.append(f"{test} est rouge à la tentative {attempt}, puis sauté ou absent à la tentative {last} : "
                                "toujours un rouge")
                elif now == "vert":
                    node = case.find("failure") if case.find("failure") is not None else case.find("error")
                    message = half if node is None else " ".join((node.get("message") or "").split())[:200]
                    lines[test] = f"(rouge à la tentative {attempt}) {message}"
        rows.extend(f"{test}\t{message}" for test, message in lines.items())
        os.rename(found[last], os.path.join(args.dir, str(k)))
    write(args.out, sorted(rows))
    for p in lost:
        print(f"::error title=Relance::{p}")
    return 1 if lost else 0


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    p = sub.add_parser("liste")
    p.add_argument("dir")
    p.add_argument("--out", required=True)
    p.add_argument("--source", action="append", default=[])
    p.set_defaults(run=cmd_liste)
    p = sub.add_parser("reprise")
    p.add_argument("dir")
    p.add_argument("--shards", type=int, required=True)
    p.add_argument("--essai", type=int, required=True)
    p.add_argument("--out", required=True)
    p.set_defaults(run=cmd_reprise)
    args = parser.parse_args()
    return args.run(args)


if __name__ == "__main__":
    sys.exit(main())
