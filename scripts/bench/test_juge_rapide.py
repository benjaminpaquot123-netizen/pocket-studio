#!/usr/bin/env python3
"""Test of the judge's speed (JUGE-RAPIDE): scripts/bench/verifie-chantier.py looked for thousands of test names in
thousands of messages and compiled the same expression again at every call (re keeps 512 of them only), four minutes a
run. An expression is compiled once a run, a question about two commits' ancestry is asked to git once, and no verdict
changes: each search is compared with the plain expression, written here. Seconds, no Gradle:

  python3 -I scripts/bench/test_juge_rapide.py"""
import importlib.util
import os
import re
import shutil
import subprocess
import tempfile
import unittest
from unittest import mock

HERE = os.path.dirname(os.path.abspath(__file__))
try:
    from re import _compiler as compiler  # Python 3.11 and later
except ImportError:
    import sre_compile as compiler

NAMES = ["tap", "tapPad", "aTest#tapPad", "ATest#tapPad", "file::case", "test_x.py::test_case", "a.b", "a+b", "(x)", "[q]",
         "a b", "_x", "x_", "été", "$d", "tap\\d", "", "^tap", "9"]
MESSAGES = ["", "tap", "tapPad", " tap ", "tapped tap", "untap", "un_tap tap_", "tap9", "9tap", "tap.", "«tap»", "ÉtaptapÉ",
            "ATest#tapPad", "BATest#tapPad ATest.tapPad", "ATest#tapPads", "aTest#tapPad\ntap", "file::case", "xfile::case",
            "test_x.py::test_case.", "a.b", "aXb", "a+b", "aab", "(x)", "x", "[q]", "q", "a b", "_x", "__x", "x_", "x__", "été",
            "étés", "$d", "tap\\d", "tap5", "^tap", "tapPadtapPad tapPad", "9", "99", "TAP"]


def judge():
    """The judge as a module of its own: nothing kept from another test."""
    spec = importlib.util.spec_from_file_location("judge_rapide", os.path.join(HERE, "verifie-chantier.py"))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def plain(name, message):
    return re.search(r"(?<![A-Za-z0-9_])" + re.escape(name) + r"(?![A-Za-z0-9_])", message) is not None


class Compiled:
    """Every pattern really compiled inside the block."""

    def __enter__(self):
        self.patterns, real = [], compiler.compile

        def seen(p, *args, **kw):
            self.patterns.append(p)
            return real(p, *args, **kw)
        re.purge()
        self.patch = mock.patch.object(compiler, "compile", seen)
        self.patch.start()
        return self

    def __exit__(self, *_):
        self.patch.stop()

    def twice(self):
        return len(self.patterns) - len(set(self.patterns))


class SameVerdict(unittest.TestCase):
    def setUp(self):
        self.judge = judge()

    def test_a_name_is_found_as_a_whole_word_only(self):
        for _ in range(2):
            for n in NAMES:
                for m in MESSAGES:
                    self.assertEqual(self.judge._named_in(m, n), plain(n, m), (n, m))

    def test_a_class_and_its_method_are_found_together(self):
        for test in ("ATest#tapPad", "A.B#x+y", "ATest#", "Été#tap"):
            cls, _, method = test.partition("#")
            for m in MESSAGES + ["A.B#x+y", "AxB#x+y", "A.B.x+y", "ATest.", "ATest#", "Été.tap", "ATest tapPad"]:
                want = re.search(r"(?<![A-Za-z0-9_])" + re.escape(cls) + r"[#.]" + re.escape(method) + r"(?![A-Za-z0-9_])", m)
                self.assertEqual(self.judge.names(m, test), want is not None, (test, m))

    def test_a_topic_is_found_where_it_is_declared(self):
        texts = ["class Alpha", "fun `Alpha beta`", "def Alphabet():", "xclass Alpha", "// Alpha", "object\n  Alpha", "class  Al.ha",
                 "val Alpha = 1", "class Alpha\nfun Al.ha() {}"]
        for wanted in ({"Alpha"}, {"Al.ha"}, {"Alpha", "Al.ha", "beta"}):
            for text in texts:
                want = {t for t in wanted if re.search(r"\b(?:class|object|fun|def)\s+`?" + re.escape(t), text)}
                with mock.patch.multiple(self.judge, topics=lambda s: wanted, _git=lambda *a: "scripts/bench/test_x.py\n",
                                         _show=lambda *a: text):
                    self.assertEqual(self.judge.red_topics(".", "0" * 40, "rouge: x"), want, (wanted, text))


class CompiledOnce(unittest.TestCase):
    """More names than the 512 expressions re keeps by itself, three times over."""

    def setUp(self):
        self.judge = judge()
        self.names = [f"aTestOfTheJudge{i}" for i in range(1200)]

    def test_a_name(self):
        message = " ".join(self.names)
        with Compiled() as c:
            for _ in range(3):
                for n in self.names:
                    self.assertTrue(self.judge._named_in(message, n))
        self.assertEqual(c.twice(), 0)

    def test_a_class_and_its_method(self):
        message = " ".join(n + "#tap" for n in self.names)
        with Compiled() as c:
            for _ in range(3):
                for n in self.names:
                    self.assertTrue(self.judge.names(message, n + "#tap"))
        self.assertEqual(c.twice(), 0)

    def test_a_topic(self):
        text = "\n".join("def " + n for n in self.names)
        with mock.patch.multiple(self.judge, topics=lambda s: set(self.names), _git=lambda *a: "scripts/bench/test_x.py\n",
                                 _show=lambda *a: text), Compiled() as c:
            for _ in range(3):
                self.assertEqual(len(self.judge.red_topics(".", "0" * 40, "rouge: x")), 1200)
        self.assertEqual(c.twice(), 0)


class AskedOnce(unittest.TestCase):
    """Two full shas never change their ancestry: git answers once. A name that moves (HEAD) is asked every time."""

    def setUp(self):
        self.judge = judge()
        self.root = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.root, True)
        self.git("init", "-q", "-b", "main")
        self.a, self.b = self.commit("a"), self.commit("b")

    def git(self, *args):
        return subprocess.run(["git", "-C", self.root, "-c", "user.name=t", "-c", "user.email=t@example.org",
                               "-c", "commit.gpgsign=false", *args], capture_output=True, text=True, check=True).stdout.strip()

    def commit(self, subject):
        self.git("commit", "-q", "--allow-empty", "-m", subject)
        return self.git("rev-parse", "HEAD")

    def asked(self, call):
        with mock.patch.object(self.judge.subprocess, "run", wraps=subprocess.run) as run:
            for _ in range(3):
                call()
            return run.call_count

    def test_the_ancestry_of_two_full_shas(self):
        self.assertTrue(self.judge._ancestor(self.root, self.a, self.b))
        self.assertFalse(self.judge._ancestor(self.root, self.b, self.a))
        self.assertTrue(self.judge._ancestor(self.root, self.a, self.b + "^"))
        self.assertLessEqual(self.asked(lambda: self.judge._ancestor(self.root, self.b, self.b)), 1)

    def test_a_full_sha_that_exists(self):
        self.assertLessEqual(self.asked(lambda: self.judge.commit_exists(self.root, self.a)), 1)

    def test_what_can_change_is_asked_again(self):
        self.assertFalse(self.judge._ancestor(self.root, "later", self.b))
        self.assertFalse(self.judge.commit_exists(self.root, "later"))
        self.git("branch", "later", self.a)
        self.assertTrue(self.judge._ancestor(self.root, "later", self.b))
        self.assertTrue(self.judge.commit_exists(self.root, "later"))
        self.git("branch", "-f", "later", self.b)
        self.assertFalse(self.judge._ancestor(self.root, "later", self.a))

    def test_a_commit_that_arrives_is_seen(self):
        other = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, other, True)
        self.git("clone", "-q", self.root, other)
        new = self.commit("c")
        self.assertFalse(self.judge.commit_exists(other, new))
        self.assertFalse(self.judge._ancestor(other, self.a, new))
        subprocess.run(["git", "-C", other, "fetch", "-q"], check=True, capture_output=True)
        self.assertTrue(self.judge.commit_exists(other, new))
        self.assertTrue(self.judge._ancestor(other, self.a, new))

    def test_a_green_without_a_replay_written_costs_no_ancestry(self):
        """The dearest question to git (54 ms on this history), asked for every green while few have evidence written."""
        self.git("commit", "-q", "--allow-empty", "-m", "end")
        self.judge.REPLAYS_UNTIL = self.git("rev-parse", "HEAD")
        with mock.patch.object(self.judge, "_ancestor", side_effect=AssertionError("ancestry asked")):
            self.assertIsNone(self.judge.replayed_red(self.root, self.b, []))
            self.assertFalse(self.judge.mutated_red(self.root, self.b))


if __name__ == "__main__":
    unittest.main()
