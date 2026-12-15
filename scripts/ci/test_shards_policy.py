#!/usr/bin/env python3
"""Fast test (tour 11, B11) of scripts/ci/shards.py « policy » and « mesure ». Seconds, offline.
    python3 -I scripts/ci/test_shards_policy.py
B11: every CI job ends in under 30 minutes, measured on three past CIs (« mesure », GitHub's jobs API); the song bench,
36 minutes for five styles in one job (runs 46689808173, 46686807522), runs at most two styles per job (« policy »)."""
import json
import os
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SHARDS = os.path.join(ROOT, "scripts", "ci", "shards.py")
WORKFLOW = os.path.join(ROOT, ".github", "workflows", "ci.yml")


def job(name, minutes, conclusion="success"):
    return {"name": name, "conclusion": conclusion, "started_at": "2026-12-01T16:00:00Z",
            "completed_at": f"2026-12-01T{16 + minutes // 60:02d}:{minutes % 60:02d}:00Z"}


def run(*cmd):
    p = subprocess.run([sys.executable, "-I", SHARDS, *cmd], capture_output=True, text=True)
    return p.returncode, p.stdout + p.stderr


class MesureTest(unittest.TestCase):
    def runs(self, *jobs_per_run):
        d = tempfile.mkdtemp()
        self.addCleanup(subprocess.run, ["rm", "-rf", d])
        for i, jobs in enumerate(jobs_per_run):
            with open(os.path.join(d, f"run-{i}.json"), "w") as f:
                json.dump({"run": 700 + i, "jobs": jobs}, f)
        return d

    def test_a_job_over_thirty_minutes_is_named(self):
        d = self.runs([job("Quick checks (seconds)", 2), job("Sound benches (song)", 36)],
                      [job("Sound benches (song)", 27)], [job("Sound benches (song)", 35)])
        rc, out = run("mesure", "--from", d)
        self.assertEqual(rc, 1, out)
        self.assertIn("Sound benches (song)", out)
        self.assertIn("36", out)

    def test_three_runs_under_thirty_minutes_pass(self):
        d = self.runs(*[[job("Unit tests (shard 1/9)", 21), job("Skipped", 0, "skipped")]] * 3)
        rc, out = run("mesure", "--from", d)
        self.assertEqual(rc, 0, out)
        self.assertIn("3 CI", out)

    def test_fewer_than_three_runs_cannot_say(self):
        rc, out = run("mesure", "--from", self.runs([job("A", 3)]))
        self.assertEqual(rc, 2, out)


class PolicyTest(unittest.TestCase):
    def policy(self, text):
        d = tempfile.mkdtemp()
        self.addCleanup(subprocess.run, ["rm", "-rf", d])
        path = os.path.join(d, "ci.yml")
        with open(path, "w") as f:
            f.write(text)
        return run("policy", path)

    def test_five_song_styles_in_one_job_are_refused(self):
        text = open(WORKFLOW, encoding="utf-8").read()
        # Five styles in one job, written in the step or as one entry of the job's matrix.
        five = text.replace('styles: ["techno,house", "trap,dnb", "pop"]', 'styles: ["techno,house,trap,dnb,pop"]')
        rc, out = self.policy(five)
        self.assertEqual(rc, 1, out)
        self.assertIn("song bench", out)

    def test_the_real_workflow_passes(self):
        rc, out = run("policy", WORKFLOW)
        self.assertEqual(rc, 0, out)
        # Réglage 5 (lot « file-rapide »): nine shards of tests instead of six.
        self.assertIn(", 9 shards,", out)

    # Lot « file-rapide » (Réglage 5): the quick job stays quick, for good. What made it slow came in one line at a
    # time (the pre-flight's own test alone took 208 of its 338 seconds on 2026-12-14).
    def real(self):
        with open(WORKFLOW, encoding="utf-8") as f:
            return f.read()

    def refused(self, text, word):
        rc, out = self.policy(text)
        self.assertEqual(rc, 1, out)
        self.assertIn(word, out)

    def test_a_quick_job_of_ten_minutes_is_refused(self):
        text = self.real()
        self.assertIn("    name: Quick checks (seconds)\n    runs-on: ubuntu-latest\n    timeout-minutes: 5\n", text)
        self.refused(text.replace("    runs-on: ubuntu-latest\n    timeout-minutes: 5\n", "    runs-on: ubuntu-latest\n    timeout-minutes: 10\n", 1),
                     "quick")

    def test_a_bench_test_back_in_the_quick_job_is_refused(self):
        text = self.real()
        step = "          python3 -I scripts/ci/etendue.py decide"
        self.assertIn(step, text)
        for line in ("scripts/bench/pre-vol.sh --ci --rapide", "scripts/ci/controles-rapides.sh", "./gradlew help",
                     "python3 -I scripts/bench/test_socle.py"):
            self.refused(text.replace(step, "          " + line + "\n" + step, 1), "quick")

    def test_a_long_job_that_waits_for_the_bench_tests_is_refused(self):
        text = self.real()
        self.assertIn("    needs: quick\n", text)
        self.refused(text.replace("    needs: quick\n", "    needs: [quick, outils]\n", 1), "outils")

    def test_fewer_than_nine_shards_are_refused(self):
        text = self.real()
        six = text.replace("shard: [1, 2, 3, 4, 5, 6, 7, 8, 9]", "shard: [1, 2, 3, 4, 5, 6]").replace("}}/9", "}}/6").replace("--shards 9", "--shards 6")
        self.refused(six, "shards")


if __name__ == "__main__":
    unittest.main()
