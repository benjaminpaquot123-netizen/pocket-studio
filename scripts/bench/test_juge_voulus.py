#!/usr/bin/env python3
"""Test of the judge's gaps written as intended (tour 11, B8: « Le juge du banc n'a plus de trous sans propriétaire :
chacun est bouché ou écrit comme voulu »). Seconds, a toy git repository, no Gradle:

  python3 -I scripts/bench/test_juge_voulus.py

scripts/bench/juge-ecarts-voulus.tsv names, one by one, an old gap of the history (a « rouge: » without its green, a
« vert: » without its red, a « Merge team … » without the portal's traces): « full sha TAB rouge|vert|fusion TAB
partner's full sha or - TAB reason of three words or more ». The judge drops that gap and says how many it dropped;
only a commit written before the freeze (--fin-voulus) and of the kind named; a partner is a commit of the other kind,
the red before the green. The file is frozen (--empreinte-voulus): changed, it drops nothing and is a gap of its own.
A line the judge cannot read is a gap of its own; a gap that nobody wrote stays."""
import hashlib
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
JUDGE = os.path.join(HERE, "verifie-chantier.py")
WHY = "lot ancien sans test rejouable"


def git(root, *args):
    r = subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@example.org", "-c", "commit.gpgsign=false",
                        *args], capture_output=True, text=True)
    assert r.returncode == 0, r.stdout + r.stderr
    return r.stdout.strip()


def write(root, rel, text):
    path = os.path.join(root, *rel.split("/"))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


class IntendedGaps(unittest.TestCase):
    def setUp(self):
        self.root = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.root, True)
        git(self.root, "init", "-q", "-b", "main")
        # The smallest work the judge reads (no verdict line): the gaps below are the history's only.
        write(self.root, "docs/audits/ultra/verdicts.tsv",
              "tour\titem\tcle\tgravite\tverdict\tetat\tpreuve_appli\tgarde_banc\ttelephone\tcommit\tnote\tgarde_id\n")
        write(self.root, "docs/audits/ultra/base.tsv", "cle\tetat\tvu\tnote\tcorrige_au\n")
        write(self.root, "app/src/main/Counter.kt", "fun counter() = 0\n")
        self.sha = {"start": self.commit("start")}
        n = 0
        for key, kind in (("lonelyred", "rouge"), ("lonelygreen", "vert"), ("partred", "rouge"), ("partgreen", "vert"),
                          ("unwritten", "rouge"), ("wrongkind", "rouge"), ("badpartner", "vert")):
            n += 1
            write(self.root, f"app/src/test/java/x/{key.capitalize()}Test.kt",
                  f"class {key.capitalize()}Test {{\n  @Test\n  fun the{key.capitalize()}Holds() {{}}\n}}\n")
            write(self.root, "app/src/main/Counter.kt", f"fun counter() = {n}\n")
            self.sha[key] = self.commit(f"{kind}: {key} subject number {n} alone")
        # A « Merge team … » of a portal that writes traces, without them.
        write(self.root, "scripts/bench/fusion-equipes.sh", "# writes docs/audits/ultra/portail\n")
        self.commit("the portal")
        git(self.root, "checkout", "-q", "-b", "team")
        write(self.root, "app/src/main/Team.kt", "fun team() = 1\n")
        self.commit("team work")
        git(self.root, "checkout", "-q", "main")
        git(self.root, "-c", "user.name=t", "-c", "user.email=t@example.org", "merge", "-q", "--no-ff", "-m",
            "Merge team toy of tour-1 (audit ultra)", "team")
        self.sha["merge"] = git(self.root, "rev-parse", "HEAD")
        self.sha["freeze"] = self.sha["merge"]
        write(self.root, "app/src/main/Counter.kt", "fun counter() = 99\n")
        self.sha["late"] = self.commit("rouge: late subject written after the freeze")

    def commit(self, message):
        git(self.root, "add", "-A")
        git(self.root, "commit", "-q", "-m", message)
        return git(self.root, "rev-parse", "HEAD")

    def short(self, key):
        return git(self.root, "rev-parse", "--short", self.sha[key])

    def judge(self, lines=None, frozen=None):
        path = os.path.join(self.root, "scripts", "bench", "juge-ecarts-voulus.tsv")
        if lines is not None:
            with open(path, "w", encoding="utf-8") as f:
                f.write("\n".join(lines) + "\n")
        elif os.path.exists(path):
            os.remove(path)
        digest = frozen
        if digest is None and os.path.exists(path):
            with open(path, "rb") as f:
                digest = hashlib.sha256(f.read()).hexdigest()
        args = [sys.executable, "-I", JUDGE, "--root", self.root, "--debut-discipline", self.sha["start"],
                "--fin-voulus", self.sha["freeze"], "--empreinte-voulus", digest or "0" * 64]
        return subprocess.run(args, capture_output=True, text=True).stdout

    def gap(self, out, key):
        return any(l.startswith(self.short(key) + " «") for l in out.splitlines())

    def lines(self):
        s = self.sha
        return ["# intended gaps of the toy", "",
                "\t".join([s["lonelyred"], "rouge", "-", WHY]),
                "\t".join([s["lonelygreen"], "vert", "-", WHY]),
                "\t".join([s["partred"], "rouge", s["partgreen"], "même défaut, mots différents"]),
                "\t".join([s["partgreen"], "vert", s["partred"], "même défaut, mots différents"]),
                "\t".join([s["merge"], "fusion", "-", "fusion du tour un sans traces"]),
                "\t".join([s["wrongkind"], "vert", "-", WHY]),                       # it is a red
                "\t".join([s["badpartner"], "vert", s["lonelygreen"], WHY]),          # partner of the same kind
                "\t".join([s["late"], "rouge", "-", WHY]),                            # after the freeze
                "\t".join([s["lonelyred"][:9], "rouge", "-", WHY]),                   # short sha
                "\t".join([s["lonelyred"], "rouge", "-", "court"])]                   # reason of one word

    def test_without_the_file_every_gap_stays(self):
        out = self.judge()
        for key in ("lonelyred", "lonelygreen", "partred", "partgreen", "unwritten", "wrongkind", "badpartner", "merge", "late"):
            self.assertTrue(self.gap(out, key), f"{key} is a gap without the file:\n{out}")

    def test_written_gaps_are_dropped_and_counted(self):
        out = self.judge(self.lines())
        for key in ("lonelyred", "lonelygreen", "partred", "partgreen", "merge"):
            self.assertFalse(self.gap(out, key), f"{key} is written as intended:\n{out}")
        self.assertIn("5 écarts écrits comme voulus", out)
        self.assertIn("2 bouchés à la main", out)

    def test_what_does_not_hold_stays_a_gap_and_says_why(self):
        out = self.judge(self.lines())
        for key in ("unwritten", "wrongkind", "badpartner", "late"):
            self.assertTrue(self.gap(out, key), f"{key} stays a gap:\n{out}")
        self.assertIn("ligne 8 : ", out)
        self.assertIn("n'est pas un commit « vert: »", out)
        self.assertIn("ligne 9 : ", out)
        self.assertIn("partenaire", out)
        self.assertIn("ligne 10 : ", out)
        self.assertIn("écrit après le gel", out)
        self.assertIn("ligne 11 : illisible", out)
        self.assertIn("ligne 12 : illisible", out)

    def test_a_changed_file_drops_nothing_and_is_a_gap(self):
        out = self.judge(self.lines(), frozen="1" * 64)
        self.assertIn("juge-ecarts-voulus.tsv : changé depuis son gel", out)
        for key in ("lonelyred", "lonelygreen", "merge"):
            self.assertTrue(self.gap(out, key), f"{key} stays a gap when the file changed:\n{out}")


if __name__ == "__main__":
    unittest.main()
