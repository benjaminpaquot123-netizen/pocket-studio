#!/usr/bin/env python3
"""Tests of scripts/ci/sante-file.py, the queue's health meter (lot « file-rapide »), on canned answers of GitHub.
    python3 -I scripts/ci/test_sante_file.py
"""
import contextlib
import importlib.util
import io
import os
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = "o/r"
NOW = "2026-12-15T12:00:00Z"
REQUIRED = ("Build, unit tests, screenshots", "Emulator smoke test")


def load():
    path = os.path.join(HERE, "sante-file.py")
    if not os.path.isfile(path):
        return None
    spec = importlib.util.spec_from_file_location("sante_file", path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


class Hub:
    """A fake GitHub: runs newest first, the jobs of each."""

    def __init__(self):
        self.runs, self.jobs, self.n, self.broken = [], {}, 0, False

    def run(self, minutes, hours_ago=1.0, conclusion="success", branch="ccr-int", attempt=1, tree=None, full=True,
            name="CI", status="completed"):
        self.n += 1
        rid = 1000 + self.n
        start_min = int(12 * 60 - hours_ago * 60)  # minutes of 2026-12-15, may go below zero: days before
        day, minute = 15 + start_min // 1440, start_min % 1440
        end = minute + minutes
        stamp = lambda d, m: f"2026-12-{d + m // 1440:02d}T{(m % 1440) // 60:02d}:{m % 60:02d}:00Z"
        self.runs.append({"id": rid, "run_number": self.n, "name": name, "status": status, "conclusion": conclusion,
                          "head_branch": branch, "head_sha": f"{rid:040x}", "run_attempt": attempt, "event": "push",
                          "created_at": stamp(day, minute), "run_started_at": stamp(day, minute),
                          "updated_at": stamp(day, end), "head_commit": {"tree_id": tree or f"tree{rid}"}})
        ok = "success" if conclusion == "success" else "failure"
        self.jobs[rid] = [{"name": "Quick checks", "conclusion": "success"}] + [
            {"name": j, "conclusion": ok if full else "skipped"} for j in REQUIRED]
        return rid

    def __call__(self, path):
        if self.broken:
            raise OSError("HTTP 502")
        if "/jobs" in path:
            return {"jobs": self.jobs[int(path.split("/runs/")[1].split("/")[0])]}
        if "actions/runs?" in path:
            page = int(path.split("&page=")[1]) if "&page=" in path else 1
            newest = sorted(self.runs, key=lambda r: -r["run_number"])
            return {"workflow_runs": newest[(page - 1) * 100:page * 100]}
        raise AssertionError(path)


class Meter(unittest.TestCase):
    def setUp(self):
        self.mod = load()
        self.assertIsNotNone(self.mod, "scripts/ci/sante-file.py is missing")
        self.hub = Hub()

    def read(self, *argv):
        out = io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(out):
            code = self.mod.main(["--repo", REPO, "--now", NOW, *argv], api=self.hub)
        return code, out.getvalue()

    def healthy(self, n=8, minutes=23):
        for i in range(n):
            self.hub.run(minutes, hours_ago=50 - i, branch=f"eq/paquet-t9-{i}")

    def test_a_healthy_queue_is_said_in_one_line(self):
        self.healthy()
        code, out = self.read()
        self.assertEqual(code, 0, out)
        self.assertEqual(len(out.strip().splitlines()), 1, out)
        self.assertIn("23 min", out)
        self.assertIn("8 sur 8", out)
        self.assertNotIn("FILE LENTE", out)

    def test_a_slow_full_ci_rings(self):
        self.healthy(minutes=36)
        code, out = self.read()
        self.assertEqual(code, 1, out)
        self.assertIn("FILE LENTE", out)
        self.assertIn("36 min", out)
        self.assertIn("Ce qui n'est pas vert", out)

    def test_light_and_narrow_runs_do_not_hide_a_slow_full_ci(self):
        self.healthy(minutes=36)
        for i in range(20):
            self.hub.run(2, hours_ago=0.9 - i * 0.01, full=False)  # texts: seconds
            self.hub.run(14, hours_ago=0.5 - i * 0.01, full=False)  # a team's « tests » run
        code, out = self.read()
        self.assertEqual(code, 1, out)
        self.assertIn("36 min", out)

    def test_a_rerun_is_not_a_first_pass_and_its_short_time_is_not_the_ci_s(self):
        self.healthy(n=6, minutes=24)
        for i in range(4):
            self.hub.run(3, hours_ago=5 - i, attempt=2, branch=f"eq/paquet-r-{i}")
        code, out = self.read()
        self.assertIn("24 min", out)
        self.assertIn("6 sur 10", out)
        self.assertEqual(code, 0, out)

    def test_packets_mostly_red_on_their_first_pass_ring(self):
        self.healthy(n=3)
        for i in range(7):
            self.hub.run(25, hours_ago=20 - i, conclusion="failure", branch=f"eq/paquet-k-{i}")
        code, out = self.read()
        self.assertEqual(code, 1, out)
        self.assertIn("FILE LENTE", out)
        self.assertIn("3 sur 10", out)

    def test_only_the_last_run_of_a_packet_head_counts(self):
        self.healthy(n=7)
        for i in range(3):
            rid = self.hub.run(25, hours_ago=20 - i, conclusion="failure", branch=f"eq/paquet-k-{i}")
            sha = self.hub.runs[-1]["head_sha"]
            self.hub.run(2, hours_ago=19.5 - i, full=False, branch=f"eq/paquet-k-{i}")  # a light run on the same head
            self.hub.runs[-1]["head_sha"] = sha
        code, out = self.read()
        self.assertIn("7 sur 10", out)

    def test_full_runs_played_again_on_the_same_code_ring(self):
        self.healthy()
        for i in range(5):
            self.hub.run(23, hours_ago=30 - i, tree="same")
        code, out = self.read()
        self.assertEqual(code, 1, out)
        self.assertIn("même code", out)
        self.assertIn("4", out)

    def test_an_old_replay_is_forgotten(self):
        self.healthy()
        for i in range(5):
            self.hub.run(23, hours_ago=24 * 9 + i, tree="same")
        code, out = self.read()
        self.assertEqual(code, 0, out)

    def test_runs_of_another_workflow_and_runs_still_going_are_ignored(self):
        self.healthy()
        for i in range(6):
            self.hub.run(110, hours_ago=3, name="Nightly real use")
            self.hub.run(55, hours_ago=0.2, status="in_progress", conclusion=None)
        code, out = self.read()
        self.assertEqual(code, 0, out)
        self.assertIn("23 min", out)

    def test_too_few_runs_measure_nothing_and_ring_nothing(self):
        self.hub.run(40)
        code, out = self.read()
        self.assertEqual(code, 0, out)
        self.assertIn("trop courte", out)

    def test_github_unreadable_is_said_and_is_not_green(self):
        self.hub.broken = True
        code, out = self.read()
        self.assertEqual(code, 4, out)
        self.assertIn("illisible", out)

    def test_the_short_form_informs_and_never_fails(self):
        self.healthy(minutes=36)
        code, out = self.read("--court")
        self.assertEqual(code, 0, out)
        self.assertIn("FILE LENTE", out)
        self.hub.broken = True
        code, out = self.read("--court")
        self.assertEqual(code, 0, out)

    def test_the_night_plays_the_meter(self):
        with open(os.path.join(HERE, "..", "..", ".github", "workflows", "nightly.yml"), encoding="utf-8") as f:
            text = f.read()
        self.assertIn("scripts/ci/sante-file.py", text)
        self.assertNotIn("sante-file.py --court", text)


if __name__ == "__main__":
    unittest.main()
