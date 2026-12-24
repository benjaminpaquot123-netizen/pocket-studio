"""Lot REP-BANC-FUSION, ROUGE-RELANCE: scripts/bench/ci-rouge.sh tells a test red then green when it was played again
from a true red, inside its job (merged reports of -Ptest.retry) or by a later attempt (« Rerun failed jobs »).
Lot REP-BANC-RESTES, CI-SONS: and the reds that are not in the app's reports: the jobs « Sound benches (…) », read in
their log, and :project-model:test, whose results sit in the first shard's own artifact; what it cannot read, it says.

    python3 -I scripts/bench/test_ci_rouge_relances.py      (toy JUnit reports and a stand-in gh: no network, seconds)
"""
import json
import os
import subprocess
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
TOOL = os.path.join(HERE, "ci-rouge.sh")
XML = "app/build/test-results/testDebugUnitTest"    # in a shard's artifact
MERGED = "test-results/testDebugUnitTest/shard-{}"  # in the job « build »'s
RED = '<failure message="{0}" type="java.lang.AssertionError">{0}</failure>'
FLAKY = '<flakyFailure message="{0}" type="java.lang.AssertionError">{0}</flakyFailure>'
SKIP = "<skipped/>"

# `gh run download <run> -R <repo> (-n <name> | -p <glob>)… -D <dir>` as gh does it: one name alone is unzipped in <dir>,
# a pattern gives one folder per artifact. `gh api …/runs/<run> --jq .run_attempt` answers $GH_ATTEMPTS; `…/jobs?…&page=N`
# the jobs of $GH_STORE/../jobs.json (100 a page), refused without that file; `…/jobs/<id>/logs` the text of log-<id>.txt.
GH = r"""#!/usr/bin/env python3
import fnmatch, json, os, shutil, sys
args = sys.argv[1:]
store = os.environ["GH_STORE"]
if args[0] == "api" and "/jobs" in args[1]:
    beside = os.path.dirname(store)
    try:
        if args[1].endswith("/logs"):
            print(open(os.path.join(beside, "log-%s.txt" % args[1].split("/")[-2]), encoding="utf-8").read()); sys.exit(0)
        jobs = json.load(open(os.path.join(beside, "jobs.json")))
    except OSError:
        print("gh: Not Found (HTTP 404)", file=sys.stderr); sys.exit(1)
    page = int(args[1].split("page=")[-1])
    print(json.dumps({"total_count": len(jobs), "jobs": jobs[100 * page - 100:100 * page]})); sys.exit(0)
if args[0] == "api":
    print(os.environ.get("GH_ATTEMPTS", "1")); sys.exit(0)
names = [args[i + 1] for i, a in enumerate(args) if a == "-n"]
globs = [args[i + 1] for i, a in enumerate(args) if a == "-p"]
out = args[args.index("-D") + 1]
if globs and os.environ.get("GH_DOWN"):
    print("error connecting to api.github.com", file=sys.stderr); sys.exit(1)
found = [a for a in sorted(os.listdir(store)) if a in names or any(fnmatch.fnmatch(a, g) for g in globs)]
if not found:
    print("no artifact matches any of the names or patterns provided", file=sys.stderr); sys.exit(1)
for a in found:
    shutil.copytree(os.path.join(store, a), out if len(names) == 1 and not globs else os.path.join(out, a), dirs_exist_ok=True)
"""


class RelancesTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.store = os.path.join(self.tmp.name, "store")
        self.bin = os.path.join(self.tmp.name, "bin")
        os.makedirs(self.store)
        os.makedirs(self.bin)
        with open(os.path.join(self.bin, "gh"), "w") as f:
            f.write(GH)
        os.chmod(os.path.join(self.bin, "gh"), 0o755)

    def report(self, folder, name, **cases):
        """A TEST-*.xml under [folder]: each case is « green » (""), or what its <testcase> holds."""
        os.makedirs(os.path.join(self.store, folder), exist_ok=True)
        body = "".join(f'<testcase name="{m}" classname="{name}" time="0.5">{inner}</testcase>' for m, inner in cases.items())
        with open(os.path.join(self.store, folder, f"TEST-{name}.xml"), "w") as f:
            f.write(f'<testsuite name="{name}" timestamp="2026-12-20T10:00:00.000Z" time="1.0">{body}</testsuite>')

    def attempt(self, n, shard, name, red_run, **cases):
        """One class in the shard's artifact of attempt [n], and in the job « build »'s when that attempt was red."""
        self.report(f"tests-shard-{shard}-essai-{n}/{XML}", name, **cases)
        if red_run:
            for artifact in (f"unit-test-reports-essai-{n}", "unit-test-reports"):
                self.report(f"{artifact}/{MERGED.format(shard)}", name, **cases)

    def job(self, name, conclusion, attempt=1, step=None, log=None):
        """One job of the run, its red step, and its log (the lines of that step), as GitHub's API gives them."""
        self.jobs = getattr(self, "jobs", [])
        steps = [{"name": "Set up job", "conclusion": "success"}] + ([{"name": step, "conclusion": conclusion}] if step else [])
        self.jobs.append({"id": len(self.jobs) + 1, "name": name, "run_attempt": attempt, "conclusion": conclusion,
                          "status": "completed" if conclusion else "in_progress", "steps": steps})
        with open(os.path.join(self.tmp.name, "jobs.json"), "w") as f:
            json.dump(self.jobs, f)
        if log is not None:
            lines = ["##[group]Run actions/checkout", "warning: FLAG of another step", "##[group]Run ./bench.sh", "##[endgroup]",
                     *log, "##[error]Process completed with exit code 1.", "##[group]Run actions/upload-artifact", "after"]
            with open(os.path.join(self.tmp.name, f"log-{len(self.jobs)}.txt"), "w") as f:
                f.write("".join(f"2026-12-20T10:00:00.0000000Z {line}\n" for line in lines))

    def read(self, *args, **env):
        path = self.bin + os.pathsep + os.environ.get("PATH", "")
        r = subprocess.run(["bash", TOOL, *(args or ("123",))], capture_output=True, text=True, timeout=60,
                           env=dict(os.environ, PATH=path, GH_STORE=self.store, **env))
        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        return r.stdout

    def test_red_then_green_at_the_second_attempt(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("boom"), u="")
        self.attempt(2, 3, "a.One", False, t="", u="")
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("INSTABLE a.One#t", out)
        self.assertIn("rouge puis vert à la relance (tentative 2)", out)
        self.assertIn("message : boom", out)
        self.assertNotIn("ROUGE a.One", out)
        self.assertIn("0 test(s) rouge(s), 1 classes lues", out)

    def test_red_then_green_inside_its_job(self):
        self.attempt(1, 3, "a.One", True, t=FLAKY.format("late"), v=RED.format("true one"))
        out = self.read()
        self.assertIn("INSTABLE a.One#t", out)
        self.assertIn("rouge puis vert à la relance (dans le même job)", out)
        self.assertIn("ROUGE a.One#v", out)
        self.assertIn("1 test(s) rouge(s)", out)

    def test_red_at_both_attempts_is_a_true_red_told_once(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("first"))
        self.attempt(2, 3, "a.One", True, t=RED.format("second"))
        out = self.read(GH_ATTEMPTS="2")
        self.assertEqual(out.count("ROUGE a.One#t"), 1, out)
        self.assertIn("message : second", out)
        self.assertNotIn("INSTABLE", out)

    def test_red_then_absent_or_skipped_stays_red(self):
        self.attempt(1, 3, "a.One", True, gone=RED.format("g"), skipped=RED.format("s"), ok="")
        self.attempt(2, 3, "a.One", True, skipped=SKIP, ok="")
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("ROUGE a.One#gone", out)
        self.assertIn("ROUGE a.One#skipped", out)
        self.assertIn("sauté ou absent à la tentative 2 : toujours un rouge", out)
        self.assertIn("2 test(s) rouge(s)", out)

    def test_a_green_rerun_in_between_does_not_clear_an_older_red(self):
        for last in ({"u": ""}, {"u": "", "t": SKIP}, {"u": "", "t": ""}):
            with self.subTest(last=last):
                self.attempt(1, 3, "a.One", True, t=RED.format("boom"), u="")
                self.attempt(2, 3, "a.One", True, t=FLAKY.format("late"), u=RED.format("other"))
                self.attempt(3, 3, "a.One", False, **last)
                out = self.read(GH_ATTEMPTS="3")
                self.assertIn(("INSTABLE" if last.get("t") == "" else "ROUGE") + " a.One#t", out)
                self.assertIn("INSTABLE a.One#u", out)

    def test_red_then_skipped_inside_its_job_stays_red(self):
        self.attempt(1, 3, "a.One", True, t=FLAKY.format("late") + SKIP)
        out = self.read()
        self.assertIn("ROUGE a.One#t", out)
        self.assertNotIn("INSTABLE", out)

    def test_a_red_of_the_class_itself_is_judged_by_its_tests(self):
        self.attempt(1, 3, "a.One", True, initializationError=RED.format("no sdk"))
        self.attempt(1, 3, "a.Two", True, initializationError=RED.format("no sdk"))
        self.attempt(2, 3, "a.One", True, t="", u="")
        self.attempt(2, 3, "a.Two", True, t="", u=RED.format("late"))
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("INSTABLE a.One#initializationError", out)
        self.assertIn("ROUGE a.Two#u", out)
        self.assertNotIn("INSTABLE a.Two", out)

    def test_a_shard_not_played_again_keeps_its_red(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("one"))
        self.attempt(1, 4, "a.Two", True, t=RED.format("two"))
        self.attempt(2, 3, "a.One", False, t="")
        self.attempt(2, 5, "a.Two", False, t="")    # another shard's green says nothing of shard 4
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("INSTABLE a.One#t", out)
        self.assertIn("ROUGE a.Two#t", out)

    def test_a_later_attempt_that_cannot_be_read_hides_nothing(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("boom"))
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("ROUGE a.One#t", out)
        self.assertIn("tentative 2 : aucun résultat lu", out)
        out = self.read(GH_DOWN="1")
        self.assertIn("ROUGE a.One#t", out)
        self.assertIn("relances : pas lues", out)

    def test_a_run_from_before_the_numbered_attempts_says_so(self):
        self.report(f"unit-test-reports/{MERGED.format(3)}", "a.One", t=RED.format("boom"))
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("ROUGE a.One#t", out)
        self.assertIn("2 tentatives sans numéro dans leurs artefacts", out)
        self.assertNotIn("sans numéro", self.read(GH_ATTEMPTS="1"))

    def test_a_folder_downloaded_by_hand(self):
        self.report(f"tests-shard-3-essai-2/{XML}", "a.One", t=RED.format("boom"))
        self.report(f"tests-shard-3-essai-10/{XML}", "a.One", t="")
        out = self.read("--dossier", self.store)
        self.assertIn("INSTABLE a.One#t", out)
        self.assertIn("(tentative 10)", out)

    LIVE = "Sound benches (live listening)"

    def test_a_red_sound_bench_is_told_with_its_cause(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("boom"))
        self.job(self.LIVE, "failure", step="Live listening bench", log=[
            "| ok | pop | +1.0 |", "| **à voir** | techno | +2.0 | 1 | silence at 12 s |"])
        self.job("Sound benches (song, pop)", "failure", step="Song bench (pop)", log=["== Report", "hard limit broken: Vrai pic: pop"])
        self.job("Sound benches (real projects, soak)", "failure", step="Real projects", log=[
            "RealProjectsTest > everyProject FAILED", "    java.lang.AssertionError at RealProjectsTest.kt:120"])
        self.job("Sound benches (song, trap,dnb)", "success")
        out = self.read()
        self.assertIn("ROUGE a.One#t", out)
        self.assertIn(f"ROUGE job « {self.LIVE} » (tentative 1)", out)
        self.assertIn("étape   : Live listening bench", out)
        self.assertIn("| **à voir** | techno | +2.0 | 1 | silence at 12 s |", out)
        self.assertIn("hard limit broken: Vrai pic: pop", out)
        self.assertIn("RealProjectsTest > everyProject FAILED", out)
        self.assertIn("java.lang.AssertionError at RealProjectsTest.kt:120", out)
        self.assertNotIn("FLAG of another step", out)
        self.assertNotIn("| ok | pop", out)
        self.assertIn("bancs de son : 3 job(s) rouge(s) sur 4", out)

    def test_a_run_red_on_its_sound_only_is_told(self):
        self.job("Unit tests (shard 1/9)", "success")
        self.job(self.LIVE, "failure", step="Live listening bench", log=["no known word", "", "the last line"])
        out = self.read()
        self.assertIn(f"ROUGE job « {self.LIVE} » (tentative 1)", out)
        self.assertIn("the last line", out)
        self.assertIn("aucun rapport de tests", out)

    def test_a_sound_bench_green_at_its_rerun_is_unstable(self):
        self.attempt(1, 3, "a.One", True, t="")
        self.job(self.LIVE, "failure", step="Live listening bench", log=["FLAG CLICK 12 s"])
        self.job("Sound benches (song, pop)", "failure", step="Song bench (pop)", log=["FAILED: pop"])
        self.job(self.LIVE, "success", attempt=2)
        self.job("Sound benches (song, pop)", None, attempt=2)
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn(f"INSTABLE job « {self.LIVE} » (tentative 1, puis vert à la tentative 2)", out)
        self.assertNotIn(f"ROUGE job « {self.LIVE}", out)
        self.assertIn("ROUGE job « Sound benches (song, pop) » (tentative 1, pas fini à la tentative 2)", out)
        self.assertIn("bancs de son : 1 job(s) rouge(s) sur 2 ; 1 rouge(s) puis vert(s) à la relance", out)

    def test_what_cannot_be_read_is_said(self):
        self.attempt(1, 3, "a.One", True, t=RED.format("boom"))
        out = self.read()                       # no answer on the jobs
        self.assertIn("jobs du passage : pas lus (gh: Not Found (HTTP 404))", out)
        self.assertIn("bancs de son : pas lus", out)
        self.job(self.LIVE, "failure", step="Live listening bench")   # its log is gone
        self.job("Bench tests and pre-flight", "failure", step="Self-test")
        self.job("Unit tests (shard 3/9)", "failure", step="Unit tests")
        self.job("Release APK (unsigned)", "success")
        out = self.read()
        self.assertIn(f"ROUGE job « {self.LIVE} » (tentative 1)", out)
        self.assertIn("journal : pas lu", out)
        self.assertIn("autre job rouge, pas lu ici : « Bench tests and pre-flight » (étape : Self-test)", out)
        self.assertNotIn("« Unit tests (shard 3/9) » (étape", out)
        self.assertNotIn("Release APK", out)
        self.assertIn("bancs de son : pas lus (--dossier", self.read("--dossier", self.store))

    def test_a_bench_that_did_not_finish_is_not_green(self):
        self.attempt(1, 3, "a.One", True, t="")
        self.job(self.LIVE, "cancelled", step="Live listening bench", log=["FLAG CLICK 12 s"])
        self.assertIn(f"ROUGE job « {self.LIVE} » (tentative 1, arrêté : cancelled)", self.read())

    def test_more_than_a_hundred_jobs(self):
        self.attempt(1, 3, "a.One", True, t="")
        for k in range(100):
            self.job(f"other {k}", "success")
        self.job(self.LIVE, "failure", step="Live listening bench", log=["FLAG CLICK 12 s"])
        self.assertIn(f"ROUGE job « {self.LIVE} »", self.read())

    MODEL = "tests-shard-1-essai-{}/project-model/build/test-results/test"

    def test_a_red_of_project_model_at_the_first_attempt(self):
        self.attempt(1, 3, "a.One", True, t="")
        self.attempt(1, 1, "a.Two", True, t=RED.format("app"))
        self.report(self.MODEL.format(1), "m.Model", m=RED.format("model boom"), n="")
        out = self.read()
        self.assertIn("ROUGE m.Model#m", out)
        self.assertIn("message : model boom", out)
        self.assertEqual(out.count("ROUGE a.Two#t"), 1, out)
        self.assertIn("2 test(s) rouge(s), 3 classes lues", out)
        self.attempt(2, 1, "a.Two", False, t="")
        self.report(self.MODEL.format(2), "m.Model", m="", n="")
        out = self.read(GH_ATTEMPTS="2")
        self.assertIn("INSTABLE m.Model#m", out)
        self.assertIn("0 test(s) rouge(s)", out)

    def test_project_model_s_first_results_missing_are_said(self):
        self.attempt(1, 3, "a.One", True, t="")
        self.assertIn("project-model : pas lu à la tentative 1", self.read())
        self.report(self.MODEL.format(1), "m.Model", m="")
        self.assertNotIn("project-model : pas lu", self.read())


if __name__ == "__main__":
    unittest.main()
