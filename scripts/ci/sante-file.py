#!/usr/bin/env python3
"""The queue's health meter (lot « file-rapide »): the wait before a repair enters, measured instead of audited.
    python3 -I scripts/ci/sante-file.py [--court] [--repo owner/name]
Reads the last runs of the « CI » workflow and says, in one line:
  - how long a green full CI takes (median of the last ones, first attempts only; a light run, a « tests » run and
    a rerun are not a full CI);
  - how many of the last packets (branches eq/paquet-*) were green on their first pass;
  - how many full runs were played again on a code already green, in the last seven days.
Above a threshold the line starts with « FILE LENTE » and names what is slow, and the exit code is 1: the night
(.github/workflows/nightly.yml, job « Queue health ») is red, and a red night is read at the start of every session.
--court: the same line, exit 0 whatever it says (scripts/bench/entree-paquet.sh prints it with each packet's verdict).
Exit: 0 healthy, or too few runs to measure; 1 slow; 4 GitHub could not be read.
The thresholds are the ones of Réglage 5 (docs/REGLES-CHEF.md): a green CI under 25 minutes is the aim, 30 rings.
Tests: scripts/ci/test_sante_file.py.
"""
import argparse
import datetime
import importlib.util
import os
import re
import statistics
import subprocess
import sys

WORKFLOW = "CI"
REQUIRED = ("Build, unit tests, screenshots", "Emulator smoke test")
RED = ("failure", "timed_out", "startup_failure")
LONG_MIN = 8  # minutes: no full run ends sooner (the emulator job alone is longer), a light run always does
MEDIAN_OF = 7  # green full runs in the median: four faster runs are enough to stop the bell
MEDIAN_MAX = 30  # minutes
PACKETS = 10  # last packet heads read
FIRST_PASS_MIN = 0.5  # share of them green on their first pass, once PACKETS_MIN are known
PACKETS_MIN = 6
REPLAY_DAYS = 7
REPLAY_MAX = 3
PAGES = 3  # of 100 runs
JOB_READS_MAX = 60
REMEDY = "docs/audits/ultra/tour-9-file-rapide-rapport.md"


def when(stamp):
    return datetime.datetime.strptime(stamp, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=datetime.timezone.utc)


def minutes(run):
    try:
        return (when(run["updated_at"]) - when(run.get("run_started_at") or run["created_at"])).total_seconds() / 60
    except (KeyError, TypeError, ValueError):
        return 0.0


class Reader:
    def __init__(self, api, repo):
        self.api, self.repo, self.jobs, self.reads = api, repo, {}, 0

    def runs(self):
        out = []
        for page in range(1, PAGES + 1):
            got = self.api(f"repos/{self.repo}/actions/runs?per_page=100&page={page}").get("workflow_runs", [])
            out += [r for r in got if r.get("name") == WORKFLOW and r.get("status") == "completed"
                    and r.get("conclusion") != "cancelled"]
            if len(got) < 100:
                break
        return sorted(out, key=lambda r: -(r.get("run_number") or 0))

    def full_green(self, run):
        """A first-attempt green run whose two required jobs really ran. None when the budget of readings is spent."""
        if run.get("conclusion") != "success" or (run.get("run_attempt") or 1) != 1 or minutes(run) < LONG_MIN:
            return False
        rid = run["id"]
        if rid not in self.jobs:
            if self.reads >= JOB_READS_MAX:
                return None
            self.reads += 1
            jobs = self.api(f"repos/{self.repo}/actions/runs/{rid}/jobs?per_page=100").get("jobs", [])
            ok = {j.get("name") for j in jobs if j.get("conclusion") == "success"}
            self.jobs[rid] = all(name in ok for name in REQUIRED)
        return self.jobs[rid]


def measure(api, repo, now):
    """(slow reasons, measures), both lists of French phrases."""
    reader = Reader(api, repo)
    runs = reader.runs()
    slow, said = [], []

    # 1. how long a green full CI takes
    times = []
    for r in runs:
        if len(times) >= MEDIAN_OF:
            break
        if reader.full_green(r):
            times.append(minutes(r))
    if len(times) < 3:
        said.append(f"mesure trop courte ({len(times)} CI complète(s) verte(s) du premier coup dans les {len(runs)} dernières)")
    else:
        median = round(statistics.median(times))
        said.append(f"CI complète verte en {median} min (médiane de {len(times)}, seuil {MEDIAN_MAX})")
        if median > MEDIAN_MAX:
            slow.append(f"la CI complète verte prend {median} min, au-dessus de {MEDIAN_MAX}")

    # 2. packets green on their first pass
    heads = {}
    for r in runs:
        if (r.get("head_branch") or "").startswith("eq/paquet-"):
            heads.setdefault(r.get("head_sha"), []).append(r)
    verdicts = []
    for sha, group in heads.items():  # newest head first: runs are sorted
        if len(verdicts) >= PACKETS:
            break
        if any(r.get("conclusion") in RED or (r.get("run_attempt") or 1) > 1 for r in group):
            verdicts.append(False)
        elif any(reader.full_green(r) for r in group):
            verdicts.append(True)
    if verdicts:
        green = sum(verdicts)
        said.append(f"paquets verts du premier coup : {green} sur {len(verdicts)}")
        if len(verdicts) >= PACKETS_MIN and green / len(verdicts) < FIRST_PASS_MIN:
            slow.append(f"{len(verdicts) - green} des {len(verdicts)} derniers paquets rouges au premier passage "
                        "(le pré-vol local laisse passer ce que la CI refuse)")

    # 3. full runs played again on a code already green
    since = now - datetime.timedelta(days=REPLAY_DAYS)
    trees = {}
    for r in runs:
        tree = (r.get("head_commit") or {}).get("tree_id")
        try:
            recent = when(r["created_at"]) >= since
        except (KeyError, TypeError, ValueError):
            recent = False
        if tree and recent and r.get("conclusion") == "success" and (r.get("run_attempt") or 1) == 1 and minutes(r) >= LONG_MIN:
            trees.setdefault(tree, []).append(r)
    replays = sum(max(0, sum(1 for r in group if reader.full_green(r)) - 1) for group in trees.values() if len(group) > 1)
    said.append(f"CI complètes rejouées sur le même code en {REPLAY_DAYS} jours : {replays} (seuil {REPLAY_MAX})")
    if replays > REPLAY_MAX:
        slow.append(f"{replays} CI complètes rejouées sur le même code en {REPLAY_DAYS} jours")
    return slow, said


def line(slow, said):
    if slow:
        return (f"FILE LENTE : {' ; '.join(slow)} : à écrire dans « Ce qui n'est pas vert », remèdes dans {REMEDY}"
                f" | mesures : {' ; '.join(said)}")
    return f"file : {' ; '.join(said)}"


def door():
    spec = importlib.util.spec_from_file_location("etendue", os.path.join(os.path.dirname(os.path.abspath(__file__)), "etendue.py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    token = os.environ.get("GITHUB_TOKEN", "")
    return mod.github_api(token) if token else mod.gh_api(os.environ.get("PS_PAQUET_GH") or "gh")


def repository():
    r = subprocess.run(["git", "remote", "get-url", "origin"], capture_output=True, text=True)
    return re.sub(r"\.git$", "", re.sub(r".*github\.com[:/]", "", r.stdout.strip())) if r.returncode == 0 else ""


def main(argv=None, api=None):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--court", action="store_true", help="inform only: exit 0 whatever the line says")
    parser.add_argument("--repo", default=os.environ.get("GITHUB_REPOSITORY", ""))
    parser.add_argument("--now", default="", help="for the tests: 2026-12-15T12:00:00Z")
    args = parser.parse_args(argv)
    now = when(args.now) if args.now else datetime.datetime.now(datetime.timezone.utc)
    try:
        repo = args.repo or repository()
        if not repo:
            raise OSError("pas de dépôt GitHub (--repo)")
        slow, said = measure(api or door(), repo, now)
    except Exception as e:  # the network, a malformed answer: never a green by accident, never a crash in --court
        print(f"file : GitHub illisible ({e}) : rien n'est mesuré")
        return 0 if args.court else 4
    print(line(slow, said))
    return 0 if args.court or not slow else 1


if __name__ == "__main__":
    sys.exit(main())
