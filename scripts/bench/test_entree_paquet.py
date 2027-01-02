#!/usr/bin/env python3
"""Tests of scripts/bench/entree-paquet.sh (Réglage 3: a packet's entry check by ONE command) and of the wait it
uses (scripts/bench/ci-attente.sh). GitHub is a fake gh that keeps its state in a folder; the repository is the toy
one of test_portail3.py.
Run: python3 -I scripts/bench/test_entree_paquet.py"""
import importlib.util
import json
import os
import re
import stat
import subprocess
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("test_portail3", os.path.join(HERE, "test_portail3.py"))
p3 = importlib.util.module_from_spec(spec)
spec.loader.exec_module(p3)
git, write, read, script = p3.git, p3.write, p3.read, p3.script
BUILD, SMOKE = p3.BUILD, p3.SMOKE
REPO = "jouet/depot"
BRANCH = "eq/paquet-jouet"

# A gh that keeps GitHub's state in $FAKE_GH_DIR/etat.json:
#   heads     {branch: sha}, what a dispatch on a branch runs on
#   runs      the « CI » runs: id, run_number, head_sha, event, attempt, « polls » (how many more readings of the
#             runs it stays in progress), « plan » (the conclusions of its attempts, in order), « light » (a run that
#             skips the required jobs), « narrow » (a « tests » run: the emulator is skipped)
#   plan      the conclusions of the attempts of a run a dispatch creates
#   nights    the « Nightly real use » runs of the integration
# Every call is written in appels.txt.
STATE_GH = r'''#!/usr/bin/env python3
import json, os, re, subprocess, sys
d = os.environ["FAKE_GH_DIR"]
args = sys.argv[1:]
with open(os.path.join(d, "appels.txt"), "a") as f:
    f.write(" ".join(args) + "\n")
if not args or args[0] != "api":
    sys.exit(2)
path_state = os.path.join(d, "etat.json")
state = json.load(open(path_state))
post = "POST" in args
path = [a for a in args[1:] if a.startswith("repos/")][0]
fields = dict(a.split("=", 1) for a in args if "=" in a and not a.startswith("repos/"))
repo_dir = os.environ["FAKE_GH_REPO"]
BUILD, SMOKE = "Build, unit tests, screenshots", "Emulator smoke test"
LOG = ("2026-11-13T10:00:00.0000000Z ##[group]Run python3 -I scripts/screenshot-diff.py\n"
       "2026-11-13T10:00:01.0000000Z Captures : 310 au total, 0 différentes, 0 sans référence.\n")


def save():
    json.dump(state, open(path_state, "w"))


def git(*a):
    return subprocess.run(["git", "-C", repo_dir, *a], capture_output=True, text=True).stdout


def conclusion(r):
    return r["plan"][min(r["attempt"], len(r["plan"])) - 1]


def shown(r, tick):
    running = r["polls"] > 0
    if running and tick:
        r["polls"] -= 1
    return {"id": r["id"], "name": "CI", "run_number": r["run_number"], "head_sha": r["head_sha"], "event": r["event"],
            "run_attempt": r["attempt"], "status": "in_progress" if running else "completed",
            "conclusion": None if running else conclusion(r)}


def jobs(r):
    running = r["polls"] > 0
    c = None if running else conclusion(r)
    def job(i, name, concl):
        return {"id": r["id"] * 10 + i, "name": name, "status": "in_progress" if running else "completed", "conclusion": concl}
    if r.get("light"):
        return [job(1, "Quick checks (seconds)", c), job(2, BUILD, "skipped"), job(3, SMOKE, "skipped")]
    if r.get("narrow"):  # a « tests » run: the app's tests ran, the emulator was not asked for
        return [job(1, "Quick checks (seconds)", None if running else "success"), job(2, BUILD, c), job(3, SMOKE, "skipped")]
    return [job(1, "Quick checks (seconds)", None if running else "success"), job(2, BUILD, None if running else "success"),
            job(3, SMOKE, c)]


m = re.search(r"actions/runs\?head_sha=([0-9a-f]+)", path)
if m:
    out = {"workflow_runs": [shown(r, True) for r in state["runs"] if r["head_sha"] == m.group(1)]}
    save()
    print(json.dumps(out)); sys.exit(0)
m = re.search(r"actions/runs/(\d+)/jobs", path)
if m:
    r = [r for r in state["runs"] if r["id"] == int(m.group(1))][0]
    print(json.dumps({"jobs": jobs(r)})); sys.exit(0)
m = re.search(r"actions/jobs/(\d+)/logs", path)
if m:
    sys.stdout.write(LOG); sys.exit(0)
m = re.search(r"actions/runs/(\d+)/rerun-failed-jobs", path)
if m and post:
    r = [r for r in state["runs"] if r["id"] == int(m.group(1))][0]
    r["attempt"] += 1
    r["polls"] = state.get("polls", 1)
    save(); sys.exit(0)
m = re.search(r"actions/runs/(\d+)/cancel", path)
if m and post:
    r = [r for r in state["runs"] if r["id"] == int(m.group(1))][0]
    r["polls"], r["plan"], r["attempt"] = 0, ["cancelled"], 1
    save(); sys.exit(0)
m = re.search(r"actions/runs/(\d+)$", path)
if m:
    r = [r for r in state["runs"] if r["id"] == int(m.group(1))][0]
    print(json.dumps(shown(r, False))); sys.exit(0)
if "workflows/ci.yml/dispatches" in path and post:
    n = 500 + len(state["runs"])
    state["runs"].append({"id": n, "run_number": n, "head_sha": state["heads"][fields["ref"]], "event": "workflow_dispatch",
                          "attempt": 1, "polls": state.get("polls", 1), "plan": state.get("plan", ["success"])})
    save(); sys.exit(0)
if "workflows/nightly.yml/dispatches" in path and post:
    sys.exit(0)
if "workflows/nightly.yml/runs" in path:
    print(json.dumps({"workflow_runs": state.get("nights", [])})); sys.exit(0)
m = re.search(r"/commits\?sha=([0-9a-f]+)&per_page=(\d+)", path)
if m:
    shas = git("rev-list", "-n", m.group(2), m.group(1)).split()
    print(json.dumps([{"sha": s, "commit": {"message": git("log", "-1", "--format=%B", s)}} for s in shas])); sys.exit(0)
m = re.search(r"/compare/([0-9a-f]+)\.\.\.([0-9a-f]+)", path)
if m:
    a, b = m.groups()
    behind = len(git("rev-list", f"{b}..{a}").split())
    names = git("diff", "--name-only", "--no-renames", a, b).split()
    print(json.dumps({"status": "ahead" if not behind else "diverged", "behind_by": behind, "files": [{"filename": n} for n in names]}))
    sys.exit(0)
sys.stderr.write("HTTP 404 " + path + "\n")
sys.exit(1)
'''


class Toy(unittest.TestCase):
    """The toy repository of test_portail3.py, with a packet branch pushed on top of the integration, and a fake GitHub."""
    setUp0, tearDown, path, trace, ledger, head = (p3.Batch.setUp, p3.Batch.tearDown, p3.Batch.path, p3.Batch.trace,
                                                   p3.Batch.ledger, p3.Batch.head)

    def setUp(self):
        self.setUp0()
        git(self.repo, "add", "scripts/bench/portail-paquets.tsv")
        git(self.repo, "commit", "-q", "-m", "docs: the ledger")
        self.base = self.head()
        git(self.repo, "update-ref", "refs/remotes/origin/integration", self.base)
        git(self.repo, "checkout", "-q", "-b", BRANCH)
        write(self.path("app/Ecran.kt"), "val a = 1\n")
        git(self.repo, "add", "app/Ecran.kt")
        git(self.repo, "commit", "-q", "-m", "Merge team jouet of tour-9 (audit ultra)")
        self.packet = self.head()
        git(self.repo, "update-ref", f"refs/remotes/origin/{BRANCH}", self.packet)
        self.gh_dir = os.path.join(self.tmp, "gh")
        gh = os.path.join(self.gh_dir, "gh")
        write(gh, STATE_GH)
        os.chmod(gh, os.stat(gh).st_mode | stat.S_IXUSR)
        self.state = {"heads": {BRANCH: self.packet, "integration": self.base}, "runs": [], "plan": ["success"], "polls": 2,
                      "nights": []}
        self.ci_run(400, self.base, event="pull_request")
        self.env = {"PS_PAQUET_GH": gh, "FAKE_GH_DIR": self.gh_dir, "FAKE_GH_REPO": self.repo, "PS_PAQUET_RACINE": self.repo,
                    "PS_PAQUET_CI_JSON": "", "PS_PAQUET_DATE": "2026-11-13", "PS_CI_ATTENTE_PAUSE": "0", "PS_INTEGRATION": "integration",
                    "PS_ENTREE_SANS_FETCH": "1", "PS_ENTREE_PREVOL": f"echo joué >> '{self.tmp}/prevol.txt'"}

    def ci_run(self, number, sha, plan=("success",), polls=0, event="workflow_dispatch", **more):
        self.state["runs"].append(dict({"id": number, "run_number": number, "head_sha": sha, "event": event, "attempt": 1,
                                        "polls": polls, "plan": list(plan)}, **more))

    def enter(self, *args, **env):
        write(os.path.join(self.gh_dir, "etat.json"), json.dumps(self.state))
        full = dict(self.env)
        full.update(env)
        code, out, err = script("entree-paquet.sh", *(args or (BRANCH,)), env=full)
        return code, out + err

    def calls(self, needle):
        p = os.path.join(self.gh_dir, "appels.txt")
        return [line for line in (read(p).splitlines() if os.path.isfile(p) else []) if needle in line]

    def preflight_played(self):
        return os.path.isfile(os.path.join(self.tmp, "prevol.txt"))


class Entry(Toy):
    # -- refused in seconds, before anything long ------------------------------------------------------------------------

    def test_a_packet_that_does_not_hold_the_integration_head_is_refused(self):
        git(self.repo, "checkout", "-q", "integration")
        write(self.path("docs/NOTE.md"), "note\n")
        git(self.repo, "add", "docs/NOTE.md")
        git(self.repo, "commit", "-q", "-m", "docs: note")
        git(self.repo, "update-ref", "refs/remotes/origin/integration", self.head())
        git(self.repo, "checkout", "-q", BRANCH)
        code, out = self.enter()
        self.assertEqual(code, 2, out)
        self.assertIn("REFUSÉ", out)
        self.assertIn("tête de l'intégration", out)
        self.assertEqual(self.calls("dispatches"), [])
        self.assertFalse(self.preflight_played())

    def test_a_red_base_is_refused_before_the_preflight(self):
        self.state["runs"][0]["plan"] = ["failure"]
        code, out = self.enter()
        self.assertEqual(code, 2, out)
        self.assertIn("base rouge", out)
        self.assertIn("CI 400", out)
        self.assertEqual(self.calls("dispatches"), [])
        self.assertFalse(self.preflight_played())

    def test_a_workshop_that_is_not_on_the_pushed_head_is_refused(self):
        write(self.path("app/Ecran.kt"), "val a = 2\n")
        git(self.repo, "add", "app/Ecran.kt")
        git(self.repo, "commit", "-q", "-m", "not pushed")
        code, out = self.enter()
        self.assertEqual(code, 2, out)
        self.assertIn("tête poussée", out)
        self.assertEqual(self.calls("dispatches"), [])

    def test_a_branch_that_is_not_pushed_is_refused(self):
        code, out = self.enter("eq/paquet-inconnu")
        self.assertEqual(code, 2, out)
        self.assertIn("REFUSÉ", out)

    def test_no_branch_is_a_usage_error(self):
        code, out = self.enter("--ensemble")
        self.assertEqual(code, 2, out)
        self.assertIn("usage", out)

    def test_github_that_cannot_be_read_launches_nothing(self):
        code, out = self.enter(PS_PAQUET_GH="/nonexistent/gh")
        self.assertEqual(code, 4, out)
        self.assertIn("GitHub illisible", out)
        self.assertFalse(self.preflight_played())

    # -- the pre-flight, then the CI --------------------------------------------------------------------------------------

    def test_a_red_preflight_launches_no_ci(self):
        code, out = self.enter(PS_ENTREE_PREVOL="echo 'ROUGE ScreenScanTest'; exit 1")
        self.assertEqual(code, 1, out)
        self.assertIn("pré-vol rouge", out)
        self.assertIn("ROUGE ScreenScanTest", out)
        self.assertEqual(self.calls("dispatches"), [])

    def test_green_at_once_the_ci_is_launched_once_waited_for_and_the_verdict_is_the_packets(self):
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertTrue(self.preflight_played())
        self.assertEqual(len(self.calls("workflows/ci.yml/dispatches")), 1, out)
        self.assertIn(f"ref={BRANCH}", self.calls("workflows/ci.yml/dispatches")[0])
        self.assertIn("paquet 2 : CI 501 verte", out)
        self.assertIn("VERT", out)
        # the merge line the integration's guard accepts without a pardon (scripts/bench/garde-integration.sh)
        self.assertIn(f'git merge --no-ff -m "Merge package {BRANCH} {self.packet[:9]} (CI 501 green) into integration [skip ci]" {self.packet[:9]}', out)
        self.assertEqual(self.calls("rerun-failed-jobs"), [])
        self.assertGreaterEqual(len(self.calls(f"actions/runs?head_sha={self.packet}")), 3, "it waits while the run is in progress")

    def test_a_ci_already_running_on_the_head_is_not_launched_twice(self):
        self.ci_run(450, self.packet, polls=2)
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertEqual(self.calls("workflows/ci.yml/dispatches"), [])
        self.assertIn("CI 450 verte", out)

    def test_a_light_run_on_the_head_is_not_the_packets_ci(self):
        self.ci_run(450, self.packet, light=True)
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertEqual(len(self.calls("workflows/ci.yml/dispatches")), 1, out)
        self.assertIn("CI 502 verte", out)

    def test_a_red_tests_run_on_the_head_is_not_the_packets_ci(self):
        """Review of the lot: a team's « tests » run that ended red says nothing of the packet (its emulator was never
        asked for). The full CI is launched, and its verdict is the packet's."""
        self.ci_run(450, self.packet, plan=("failure",), narrow=True)
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertEqual(len(self.calls("workflows/ci.yml/dispatches")), 1, out)
        self.assertEqual(self.calls("rerun-failed-jobs"), [], out)
        self.assertIn("CI 502 verte", out)

    def test_a_run_whose_quick_checks_are_red_is_the_packets_red(self):
        """Quick checks run in every scope: red there, the head is red whatever the run was meant to play."""
        self.ci_run(450, self.packet, plan=("failure", "failure"), light=True)
        code, out = self.enter()
        self.assertNotEqual(code, 0, out)
        self.assertEqual(self.calls("workflows/ci.yml/dispatches"), [], out)

    def test_a_cancelled_run_on_the_head_is_not_the_packets_ci(self):
        self.ci_run(450, self.packet, plan=("cancelled",))
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertEqual(len(self.calls("workflows/ci.yml/dispatches")), 1, out)

    # -- red: one rerun of the red jobs, never two ------------------------------------------------------------------------

    def test_a_first_red_is_rerun_once_and_a_green_rerun_is_an_unstable_test(self):
        self.state["plan"] = ["failure", "success"]
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertEqual(len(self.calls("rerun-failed-jobs")), 1, out)
        self.assertIn("verte à la relance", out)
        self.assertIn("INSTABLES.md", out)
        self.assertIn(SMOKE, out)

    def test_a_red_that_stays_red_is_rerun_only_once_and_names_the_job(self):
        self.state["plan"] = ["failure", "failure", "success"]
        code, out = self.enter()
        self.assertEqual(code, 1, out)
        self.assertEqual(len(self.calls("rerun-failed-jobs")), 1, out)
        self.assertIn(f"rouge ({SMOKE})", out)
        self.assertIn("ROUGE", out)

    def test_a_run_already_rerun_before_is_not_rerun_again(self):
        self.ci_run(450, self.packet, plan=("failure", "failure", "success"), attempt=2)
        code, out = self.enter()
        self.assertEqual(code, 1, out)
        self.assertEqual(self.calls("rerun-failed-jobs"), [])
        self.assertEqual(self.calls("workflows/ci.yml/dispatches"), [])

    def test_a_ci_that_never_ends_stops_with_a_sentence(self):
        self.state["polls"] = 100000
        code, out = self.enter(PS_CI_ATTENTE_MAX="0")
        self.assertEqual(code, 3, out)
        self.assertIn("toujours en cours", out)

    # -- « --ensemble »: the CI beside the pre-flight ---------------------------------------------------------------------

    def test_together_the_ci_is_launched_before_the_preflight_ends(self):
        seen = os.path.join(self.tmp, "vu.txt")
        code, out = self.enter("--ensemble", BRANCH, PS_ENTREE_PREVOL=f"grep -c dispatches '{self.gh_dir}/appels.txt' > '{seen}'")
        self.assertEqual(code, 0, out)
        self.assertEqual(read(seen).strip(), "1", "the CI must already be launched when the pre-flight runs")
        self.assertEqual(len(self.calls("workflows/ci.yml/dispatches")), 1)

    def test_together_a_red_preflight_cancels_the_ci_it_launched(self):
        self.state["polls"] = 100000
        code, out = self.enter("--ensemble", BRANCH, PS_ENTREE_PREVOL="exit 1")
        self.assertEqual(code, 1, out)
        self.assertIn("pré-vol rouge", out)
        self.assertEqual(len(self.calls("actions/runs/501/cancel")), 1, out)

    # -- the night's real use on the integration, once a day at most -----------------------------------------------------

    def night(self, number, day, conclusion="success", status="completed", sha=None):
        return {"id": number, "run_number": number, "name": "Nightly real use", "head_sha": sha or "1" * 40, "status": status,
                "conclusion": conclusion, "created_at": f"{day}T02:17:00Z"}

    def test_the_night_is_launched_on_the_integration_when_none_ran_today(self):
        self.state["nights"] = [self.night(31, "2026-11-12")]
        code, out = self.enter("--nuit")
        self.assertEqual(code, 0, out)
        launched = self.calls("workflows/nightly.yml/dispatches")
        self.assertEqual(len(launched), 1, out)
        self.assertIn("ref=integration", launched[0])
        self.assertIn("nuit", out)

    def test_the_night_is_not_launched_twice_a_day(self):
        self.state["nights"] = [self.night(32, "2026-11-13", status="in_progress", conclusion=None), self.night(31, "2026-11-12")]
        code, out = self.enter("--nuit")
        self.assertEqual(code, 0, out)
        self.assertEqual(self.calls("workflows/nightly.yml/dispatches"), [])

    def test_the_night_is_not_launched_again_on_a_head_it_already_played(self):
        self.state["nights"] = [self.night(31, "2026-11-10", sha=self.base)]
        code, out = self.enter("--nuit")
        self.assertEqual(code, 0, out)
        self.assertEqual(self.calls("workflows/nightly.yml/dispatches"), [])
        self.assertIn("nuit verte", out)

    def test_a_red_night_is_said_for_ce_qui_n_est_pas_vert(self):
        self.state["nights"] = [self.night(32, "2026-11-13", conclusion="failure")]
        code, out = self.enter("--nuit")
        self.assertEqual(code, 1, out)
        self.assertIn("nuit ROUGE", out)
        self.assertIn("Ce qui n'est pas vert", out)

    def test_a_packets_entry_ends_with_the_night_and_a_red_night_does_not_change_its_verdict(self):
        self.state["nights"] = [self.night(31, "2026-11-12", conclusion="failure")]
        code, out = self.enter()
        self.assertEqual(code, 0, out)
        self.assertIn("nuit ROUGE", out)
        self.assertEqual(len(self.calls("workflows/nightly.yml/dispatches")), 1, out)


class WaitWithALightRun(Toy):
    """ci-attente.sh: a light run that ends first, on the same head, is not the end of the wait."""

    def test_the_wait_goes_on_while_the_full_run_is_in_progress(self):
        self.ci_run(450, self.packet, polls=3)
        self.ci_run(451, self.packet, light=True, event="pull_request")
        write(os.path.join(self.gh_dir, "etat.json"), json.dumps(self.state))
        code, out, err = script("ci-attente.sh", self.packet, env=self.env)
        self.assertEqual(code, 0, out + err)
        self.assertIn("CI 450 verte", out)


class TheWideGate(unittest.TestCase):
    """test_porte_large.py, one process per class: the quick checks play this file, so they play that one too."""

    def test_every_class_of_test_porte_large_is_green(self):
        path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "test_porte_large.py")
        with open(path, encoding="utf-8") as f:
            names = re.findall(r"^class (\w+)\(Wide\):", f.read(), re.M)
        self.assertGreaterEqual(len(names), 7)
        runs = [(n, subprocess.Popen([sys.executable, "-I", path, n], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True))
                for n in names]
        said = [(n, r.communicate()[0], r.returncode) for n, r in runs]
        for name, out, code in said:
            self.assertEqual(code, 0, name + "\n" + out)
            self.assertRegex(out, r"Ran [1-9]\d* tests? in", name)


if __name__ == "__main__":
    unittest.main()
