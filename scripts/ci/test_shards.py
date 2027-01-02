#!/usr/bin/env python3
"""Fast test of scripts/ci/shards.py « plan » (scan_classes). Seconds, offline.
    python3 -I scripts/ci/test_shards.py
A test class whose @Test methods all come from a base class of the project (the four TutoJourney seats and 97
others, 101 classes on 2026-12-16) holds no « Lorg/junit/Test; » in its own class file: the plan must still list it in expected.txt, so
« Every class ran once » sees it run. Abstract classes and interfaces never run on their own."""
import importlib.util
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SHARDS = os.path.join(ROOT, "scripts", "ci", "shards.py")
ACC_PUBLIC, ACC_INTERFACE, ACC_ABSTRACT = 0x0001, 0x0200, 0x0400


def utf8(s):
    b = s.encode()
    return b"\x01" + struct.pack(">H", len(b)) + b


def class_file(name, parent="java/lang/Object", holds_test=False, flags=ACC_PUBLIC | 0x0020):
    """A minimal class file: constant pool with this_class, super_class and, maybe, the JUnit annotation."""
    pool = [utf8(name), b"\x07" + struct.pack(">H", 1), utf8(parent), b"\x07" + struct.pack(">H", 3),
            b"\x05" + b"\x00" * 8]   # a long: two slots
    slots = 6
    if holds_test:
        pool.append(utf8("Lorg/junit/Test;"))
        slots += 1
    return (b"\xca\xfe\xba\xbe\x00\x00\x00\x3d" + struct.pack(">H", slots + 1) + b"".join(pool)
            + struct.pack(">HHH", flags, 2, 4) + b"\x00\x00" * 4)


class ScanInheritedTest(unittest.TestCase):
    def setUp(self):
        self.dir = tempfile.mkdtemp()
        self.addCleanup(subprocess.run, ["rm", "-rf", self.dir])
        self.classes = os.path.join(self.dir, "classes")

    def put(self, name, **kw):
        path = os.path.join(self.classes, name + ".class")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as f:
            f.write(class_file(name, **kw))

    def plan(self):
        out = os.path.join(self.dir, "plan")
        p = subprocess.run([sys.executable, "-I", SHARDS, "plan", "--shard", "1/1", "--out", out,
                            "--classes-dir", self.classes, "--durations", os.path.join(self.dir, "none.tsv")],
                           capture_output=True, text=True)
        self.assertEqual(p.returncode, 0, p.stdout + p.stderr)
        with open(os.path.join(out, "expected.txt"), encoding="utf-8") as f:
            expected = f.read().split()
        with open(os.path.join(out, "all.txt"), encoding="utf-8") as f:
            every = f.read().split()
        return expected, every

    def test_a_child_without_its_own_test_inherits_the_base_tests(self):
        self.put("com/x/JourneyBase", holds_test=True, flags=ACC_PUBLIC | ACC_ABSTRACT)
        self.put("com/x/Middle", parent="com/x/JourneyBase", flags=ACC_PUBLIC | ACC_ABSTRACT)
        self.put("com/x/TutoJourneyATest", parent="com/x/JourneyBase")
        self.put("com/x/TutoJourneyBTest", parent="com/x/Middle")          # two levels down
        self.put("com/x/OwnTest", holds_test=True)
        self.put("com/x/Helper")
        self.put("com/x/HelperChild", parent="com/x/Helper")               # no test anywhere up
        self.put("com/x/OpenBaseTest", holds_test=True)                    # concrete base: runs itself
        self.put("com/x/OpenChildTest", parent="com/x/OpenBaseTest")
        self.put("com/x/Outer$NestedTest", holds_test=True)                 # own @Test, nested: counts for its top level
        self.put("com/x/Holder$Companion$holderFor$1", parent="com/x/OpenBaseTest")  # « object : SomeTest() »
        self.put("com/x/Holder$Companion$holderFor$2", parent="com/x/JourneyBase")   # never run by JUnit: no result
        self.put("com/x/Holder", holds_test=True, flags=ACC_PUBLIC | ACC_ABSTRACT)  # CaptureMatrixTest, CI 1186
        self.put("com/x/Outer")
        self.put("com/x/Loop", parent="com/x/Loop")                        # a broken self-parent never hangs
        self.put("com/y/Foreign", parent="org/other/Base")                 # a parent outside the folder
        expected, every = self.plan()
        self.assertEqual(sorted(expected), ["com.x.OpenBaseTest", "com.x.OpenChildTest", "com.x.Outer",
                                            "com.x.OwnTest", "com.x.TutoJourneyATest", "com.x.TutoJourneyBTest"])
        self.assertEqual(len(expected), len(set(expected)))
        self.assertEqual(len(every), len(set(every)))
        self.assertIn("com.x.JourneyBase", every)      # still drawn into a shard, as before, but not expected
        self.assertNotIn("com.x.JourneyBase", expected)
        self.assertNotIn("com.x.Middle", expected)
        self.assertNotIn("com.x.Holder", expected)     # an anonymous object inside never makes it a test class

    def test_an_interface_with_tests_is_not_expected(self):
        self.put("com/x/Contract", holds_test=True, flags=ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT)
        self.put("com/x/PlainTest", holds_test=True)
        expected, _ = self.plan()
        self.assertEqual(expected, ["com.x.PlainTest"])


def load_shards():
    spec = importlib.util.spec_from_file_location("shards", os.path.join(ROOT, "scripts", "ci", "shards.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class DurationsOnceTest(unittest.TestCase):
    """DUREES-DOUBLE (lot « banc-fusion »): a class played again, by « Rerun failed jobs » (a second tests-shard-*
    artifact) or inside its job (-Ptest.retry), weighs one run in the shards' split."""

    XML = os.path.join("app", "build", "test-results", "testDebugUnitTest")

    def setUp(self):
        self.shards = load_shards()
        self.run_dir = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.run_dir, True)

    def suite(self, artifact, name, seconds, cases=""):
        folder = os.path.join(self.run_dir, artifact, self.XML)
        os.makedirs(folder, exist_ok=True)
        with open(os.path.join(folder, f"TEST-{name}.xml"), "w", encoding="utf-8") as f:
            f.write(f'<testsuite name="{name}" tests="1" skipped="0" failures="0" errors="0" time="{seconds}">{cases}</testsuite>')

    def totals(self):
        return self.shards.run_totals(self.run_dir)

    def test_a_shard_played_again_counts_its_last_attempt_only(self):
        self.suite("tests-shard-1-essai-1", "com.x.ATest", 10.0)
        self.suite("tests-shard-1-essai-2", "com.x.ATest", 12.0)
        self.suite("tests-shard-1-essai-10", "com.x.ATest", 11.0)
        self.suite("tests-shard-2-essai-1", "com.x.BTest", 5.0)
        self.assertEqual(self.totals(), {"com.x.ATest": 11.0, "com.x.BTest": 5.0})

    def test_the_nested_classes_still_add_up(self):
        for attempt, seconds in ((1, 3.0), (2, 4.0)):
            self.suite(f"tests-shard-1-essai-{attempt}", "com.x.ATest", seconds)
            self.suite(f"tests-shard-1-essai-{attempt}", "com.x.ATest$Inner", seconds)
        self.assertEqual(self.totals(), {"com.x.ATest": 8.0})

    def test_an_attempt_cut_short_keeps_what_the_first_one_measured(self):
        self.suite("tests-shard-1-essai-1", "com.x.ATest", 3.0)
        self.suite("tests-shard-1-essai-1", "com.x.BTest", 7.0)
        self.suite("tests-shard-1-essai-2", "com.x.ATest", 4.0)
        self.assertEqual(self.totals(), {"com.x.ATest": 4.0, "com.x.BTest": 7.0})

    def test_an_artifact_without_its_attempt_is_still_read(self):
        self.suite("tests-shard-1", "com.x.ATest", 3.0)
        self.assertEqual(self.totals(), {"com.x.ATest": 3.0})

    def test_a_test_rerun_inside_its_job_counts_once(self):
        # As Gradle 9.8.1 and test-retry 1.6.6 write it (mergeReruns): the suite's time holds both runs, the case's one.
        self.suite("tests-shard-1-essai-1", "com.x.ATest", 10.9,
                   '<testcase name="red" classname="com.x.ATest" time="3.0"><failure message="no"/><rerunFailure message="no"/></testcase>'
                   '<testcase name="good" classname="com.x.ATest" time="0.5"/>'
                   '<testcase name="flaky" classname="com.x.ATest" time="2.0"><flakyFailure message="late"/></testcase>'
                   '<testcase name="crash" classname="com.x.ATest" time="0.1"><flakyError message="late"/></testcase>')
        self.assertAlmostEqual(self.totals()["com.x.ATest"], 5.8)


if __name__ == "__main__":
    unittest.main()
