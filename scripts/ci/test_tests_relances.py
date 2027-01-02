#!/usr/bin/env python3
"""tests-relances.py on toy XML, in the shapes Gradle 9.8.1 + test-retry 1.6.6 really write (lot REP-BANC-RELANCE).

  python3 -I scripts/ci/test_tests_relances.py

Played by garde-workflow.py (so by scripts/ci/controles-rapides.sh).
"""
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
SCRIPT = os.path.join(HERE, "tests-relances.py")
XML = "app/build/test-results/testDebugUnitTest"
GREEN = ""
FLAKY = '<flakyFailure message="java.lang.AssertionError:\n late" type="java.lang.AssertionError"><stackTrace>x</stackTrace></flakyFailure>'
RED = '<failure message="java.lang.AssertionError: no" type="java.lang.AssertionError">x</failure>'
RED_TWICE = RED + '<rerunFailure message="java.lang.AssertionError: no" type="java.lang.AssertionError"/>'
ASSUMED = '<skipped message="org.junit.AssumptionViolatedException: no phone here" type="org.junit.AssumptionViolatedException">x</skipped>'
BARE = "<skipped/>"


class Base(unittest.TestCase):
    def setUp(self):
        self.dir = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.dir)
        self.source = os.path.join(self.dir, "src")
        os.makedirs(self.source)

    def xml(self, folder, cls, **cases):
        d = os.path.join(self.dir, folder)
        os.makedirs(d, exist_ok=True)
        skipped = sum("<skipped" in c for c in cases.values())
        body = "".join(f'<testcase name="{n}" classname="com.x.{cls}" time="1">{c}</testcase>' for n, c in cases.items())
        with open(os.path.join(d, f"TEST-com.x.{cls}.xml"), "w", encoding="utf-8") as f:
            f.write(f'<testsuite name="com.x.{cls}" tests="{len(cases)}" skipped="{skipped}" time="1">{body}</testsuite>')

    def run_script(self, *args):
        r = subprocess.run([sys.executable, "-I", SCRIPT, *args], cwd=self.dir, capture_output=True, text=True)
        return r.returncode, r.stdout + r.stderr

    def text(self, rel):
        with open(os.path.join(self.dir, rel), encoding="utf-8") as f:
            return f.read()


class Liste(Base):
    def liste(self):
        return self.run_script("liste", "xml", "--out", "out/relances.txt", "--source", self.source)

    def test_a_flaky_test_is_named_and_does_not_redden(self):
        self.xml("xml", "ATest", late=FLAKY, fine=GREEN)
        rc, out = self.liste()
        self.assertEqual(rc, 0, out)
        self.assertEqual(self.text("out/relances.txt"), "com.x.ATest#late\tjava.lang.AssertionError: late\n")
        self.assertIn("::warning title=Test relancé (instable)::com.x.ATest#late", out)

    def test_nothing_rerun_leaves_an_empty_list(self):
        self.xml("xml", "ATest", fine=GREEN)
        rc, out = self.liste()
        self.assertEqual((rc, self.text("out/relances.txt")), (0, ""), out)

    def test_a_test_red_twice_is_never_called_flaky(self):
        self.xml("xml", "ATest", broken=RED_TWICE, broken_once=RED)
        _, out = self.liste()
        self.assertEqual(self.text("out/relances.txt"), "", out)

    def test_a_test_red_then_skipped_reddens(self):
        self.xml("xml", "ATest", half=FLAKY + ASSUMED)
        rc, out = self.liste()
        self.assertEqual(rc, 1, out)
        self.assertIn("com.x.ATest#half", out)
        self.assertEqual(self.text("out/relances.txt"), "")

    def test_an_assumed_skip_that_kept_its_reason_passes(self):
        self.xml("xml", "ATest", seat=ASSUMED)
        rc, out = self.liste()
        self.assertEqual(rc, 0, out)

    def test_an_assumed_skip_without_its_reason_reddens(self):
        with open(os.path.join(self.source, "A.kt"), "w", encoding="utf-8") as f:
            f.write("package com.x\n\nclass ATest {\n    @Test fun seat() = assumeTrue(false)\n}\n")
        self.xml("xml", "ATest", seat=BARE)
        rc, out = self.liste()
        self.assertEqual(rc, 1, out)
        self.assertIn("com.x.ATest", out)

    def test_an_ignored_test_has_no_reason_to_keep(self):
        with open(os.path.join(self.source, "A.kt"), "w", encoding="utf-8") as f:
            f.write("package com.x\n\nclass ATest {\n    @Ignore(\"why\")\n    @Test fun old() = Unit\n}\n")
        self.xml("xml", "ATest", old=BARE)
        rc, out = self.liste()
        self.assertEqual(rc, 0, out)

    def test_no_result_at_all_is_not_a_second_red(self):
        rc, out = self.liste()  # the compilation failed: the test step is red already
        self.assertEqual((rc, self.text("out/relances.txt")), (0, ""), out)


class Reprise(Base):
    def shard(self, k, attempt, relances="", **cases):
        root = f"shards/tests-shard-{k}-essai-{attempt}"
        self.xml(f"{root}/{XML}", f"S{k}Test", **cases)
        os.makedirs(os.path.join(self.dir, root, "build/shard"), exist_ok=True)
        with open(os.path.join(self.dir, root, "build/shard/relances.txt"), "w", encoding="utf-8") as f:
            f.write(relances)

    def reprise(self, attempt):
        return self.run_script("reprise", "shards", "--shards", "2", "--essai", str(attempt), "--out", "out/all.txt")

    def test_the_first_attempt_reads_its_own(self):
        self.shard(1, 1, a=GREEN)
        self.shard(2, 1, "com.x.S2Test#b\tlate\n", b=FLAKY)
        rc, out = self.reprise(1)
        self.assertEqual(rc, 0, out)
        self.assertTrue(os.path.isdir(os.path.join(self.dir, "shards/1", XML)))
        self.assertEqual(self.text("out/all.txt"), "com.x.S2Test#b\tlate\n")

    def test_a_rerun_shard_is_read_from_its_rerun_and_a_green_one_from_the_first(self):
        self.shard(1, 1, a=GREEN)
        self.shard(2, 1, b=RED_TWICE)
        self.shard(2, 2, b=GREEN)
        rc, out = self.reprise(2)
        self.assertEqual(rc, 0, out)
        self.assertNotIn("failure", self.text(f"shards/2/{XML}/TEST-com.x.S2Test.xml"))
        self.assertIn("shard 1/2 : tentative 1", out)
        self.assertIn("shard 2/2 : tentative 2", out)

    def test_a_test_red_in_one_attempt_and_green_in_the_next_is_named(self):
        self.shard(1, 1, a=GREEN)
        self.shard(2, 1, "com.x.S2Test#c\tslow\n", b=RED_TWICE, c=FLAKY)
        self.shard(2, 2, b=GREEN, c=GREEN)
        self.reprise(2)
        self.assertEqual(self.text("out/all.txt"),
                         "com.x.S2Test#b\t(rouge à la tentative 1) java.lang.AssertionError: no\n"
                         "com.x.S2Test#c\t(relancé à la tentative 1) slow\n")

    def test_a_test_still_red_is_not_called_flaky(self):
        self.shard(1, 1, a=GREEN)
        self.shard(2, 1, b=RED_TWICE)
        self.shard(2, 2, b=RED_TWICE)
        _, out = self.reprise(2)
        self.assertEqual(self.text("out/all.txt"), "", out)
        self.assertIn("rerunFailure", self.text(f"shards/2/{XML}/TEST-com.x.S2Test.xml"))

    def test_a_test_red_then_skipped_or_absent_in_the_next_attempt_reddens(self):
        self.shard(1, 1, a=GREEN)
        self.shard(2, 1, b=RED_TWICE, c=RED_TWICE, d=GREEN)
        self.shard(2, 2, c=ASSUMED, d=GREEN)
        rc, out = self.reprise(2)
        self.assertEqual(rc, 1, out)
        self.assertIn("#b", out)
        self.assertIn("#c", out)
        self.assertNotIn("#d", out)
        self.assertEqual(self.text("out/all.txt"), "", out)
        self.assertTrue(os.path.isdir(os.path.join(self.dir, "shards/2")))  # « shards.py check » still names the rest

    def test_a_test_red_then_skipped_in_one_job_stays_a_red_for_the_next_attempt(self):
        for after, code in ((ASSUMED, 1), (None, 1), (GREEN, 0)):
            with self.subTest(after):
                self.setUp()
                self.shard(1, 1, a=GREEN, half=FLAKY + ASSUMED)
                self.shard(1, 2, a=GREEN, **({} if after is None else {"half": after}))
                self.shard(2, 1, b=GREEN)
                rc, out = self.reprise(2)
                self.assertEqual(rc, code, out)
                named = "#half\t(rouge à la tentative 1) java.lang.AssertionError: late" in self.text("out/all.txt")
                self.assertEqual(named, code == 0, out)

    def test_a_class_whose_set_up_was_red_then_plays_is_named(self):
        for red in ("classMethod", "initializationError"):
            with self.subTest(red):
                self.setUp()
                self.shard(1, 1, **{red: RED})
                self.shard(1, 2, a=GREEN)
                self.shard(2, 1, b=GREEN)
                rc, out = self.reprise(2)
                self.assertEqual(rc, 0, out)
                self.assertIn(f"#{red}\t(rouge à la tentative 1)", self.text("out/all.txt"))

    def test_a_class_whose_set_up_was_red_then_only_skips_reddens(self):
        self.shard(1, 1, classMethod=RED)
        self.shard(1, 2, a=ASSUMED)
        self.shard(2, 1, b=GREEN)
        rc, out = self.reprise(2)
        self.assertEqual(rc, 1, out)

    def test_ten_attempts_sort_as_numbers(self):
        self.shard(1, 9, a=RED)
        self.shard(1, 10, a=GREEN)
        self.shard(2, 1, b=GREEN)
        _, out = self.reprise(10)
        self.assertIn("shard 1/2 : tentative 10", out)

    def test_a_missing_shard_is_left_missing(self):
        self.shard(1, 1, a=GREEN)
        rc, out = self.reprise(1)
        self.assertEqual(rc, 0, out)  # « shards.py check » is the one that reddens
        self.assertFalse(os.path.exists(os.path.join(self.dir, "shards/2")))


if __name__ == "__main__":
    unittest.main()
