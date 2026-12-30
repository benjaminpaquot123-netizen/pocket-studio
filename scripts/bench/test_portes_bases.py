#!/usr/bin/env python3
"""REP-BANC-BASES: the portal (scripts/bench/fusion-equipes.sh) and the pre-flight (scripts/bench/pre-vol.sh) say the
same thing of the same lot. Both real scripts are played on toy repositories (test_fusion_bases.py's), the portal at its
« controle » step; of the pre-flight, only the line on the point at stake is read (a toy has no Android SDK).
  python3 -I scripts/bench/test_portes_bases.py"""
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import test_fusion_bases as toys  # noqa: E402 (python -I leaves the script's own folder out)

LOT, OTHER, REVIEW = toys.LOT, toys.OTHER, toys.REVIEW
CLASH = "conflit.txt"


def clash(line):
    return f"debut\n1\n2\n3\n{line}\n5\n6\n7\nfin\n"


class Doors(toys.Toy):
    def start(self):
        super().start()
        for name in ("pre-vol.sh", "decisions-empilees.sh"):
            shutil.copy(os.path.join(HERE, name), self.path("scripts/bench"))
        self.write(CLASH, clash("4"))
        self.commit("the pre-flight")

    def read(self, rel):
        with open(self.path(rel), encoding="utf-8") as f:
            return f.read()

    def merge(self, other, line=None):
        """Merges <other> in; <line>: how the clash of conflit.txt is settled (None: there is none)."""
        if line is None:
            self.git("merge", "-q", "--no-ff", "-m", f"takes {other} in", other)
            return
        r = subprocess.run(["git", "merge", "--no-commit", "--no-ff", other], cwd=self.repo, capture_output=True, text=True)
        self.assertIn(CLASH, r.stdout, "the toy has its conflict")
        self.write(CLASH, clash(line))
        self.commit(f"takes {other} in, settled by hand")

    def slow_git(self):
        """A git whose commits made in memory are a second apart, as they are in a big repository."""
        folder = tempfile.mkdtemp(dir=self.tmp)
        real = shutil.which("git")
        with open(os.path.join(folder, "git"), "w", encoding="utf-8") as f:
            f.write(f'#!/bin/bash\ncase " $* " in *" commit-tree "*) sleep 1.1 ;; esac\nexec {real} "$@"\n')
        os.chmod(os.path.join(folder, "git"), 0o755)
        return folder + os.pathsep + os.environ["PATH"]

    def preflight(self, *args, **env):
        r = subprocess.run(["bash", "scripts/bench/pre-vol.sh", *(args or ("tour-9", "z"))], cwd=self.repo,
                           capture_output=True, text=True, env=dict(os.environ, PS_JUGE_BOOST="", **env))
        return r.returncode, r.stdout + r.stderr


class SinceTheReview(Doors):
    """« Changed after the review »: never when nothing changed since, always when one file really did."""

    def three_bases(self, after=None):
        """The lot and the integration both took three lots that contradict each other: each settled the clash its own
        way, the lot BEFORE its review. Nothing is merged after it."""
        self.start()
        for n in "abc":
            self.git("checkout", "-q", "-b", f"eq/tour-9-{n}", "int")
            self.write(CLASH, clash(f"4 du lot {n}"))
            self.write(f"app/{n}.kt", f"{n}\n")
            self.commit(f"lot {n}")
        self.git("checkout", "-q", "-b", LOT, "eq/tour-9-a")
        self.merge("eq/tour-9-b", "4 réglé par ce lot")
        self.merge("eq/tour-9-c", "4 réglé par ce lot")
        self.lot()
        if after:
            after()
        self.git("checkout", "-q", "int")
        self.merge("eq/tour-9-a")
        self.merge("eq/tour-9-b", "4 réglé par l'intégration")
        self.merge("eq/tour-9-c", "4 réglé par l'intégration")
        self.assertEqual(len(self.git("merge-base", "--all", "int", LOT).split()), 3, "the toy has its three bases")

    def older_clash(self, after=None):
        """The clash was settled and reviewed; the integration, merged in after the review, does not touch that file."""
        self.start()
        self.git("checkout", "-q", "-b", OTHER)
        self.write(CLASH, clash("4 de l'autre lot"))
        self.commit("the other lot")
        self.git("checkout", "-q", "int")
        self.write(CLASH, clash("4 de l'intégration"))
        self.commit("the integration")
        self.git("checkout", "-q", "-b", LOT, OTHER)
        self.merge("int", "4 réglé par ce lot")
        self.lot()
        self.git("checkout", "-q", "int")
        self.write("voisin.txt", "voisin réparé\n")
        self.integration_moves()
        self.git("checkout", "-q", LOT)
        self.merge("int")
        if after:
            after()
        self.git("checkout", "-q", "int")
        self.merge(OTHER, "4 réglé par l'intégration")
        self.assertEqual(len(self.git("merge-base", "--all", "int", LOT).split()), 2, "the toy has its two bases")

    def said(self, path):
        """[(the script, the files it says changed after the review)]: each has to say one thing or the other."""
        code, out = self.portal(PATH=path)
        line = next((x for x in out.splitlines() if "changed after the review" in x), "")
        self.assertEqual(code, 3 if line else 0, out)
        found = [("fusion-equipes.sh", line.partition("):")[2].partition(": not merged")[0].split())]
        _, out = self.preflight(PATH=path)
        line = next((x for x in out.splitlines() if "changé après la relecture (" in x), "")
        self.assertNotEqual(bool(line), "rien n'a changé depuis" in out, out)
        return found + [("pre-vol.sh", line.partition(") :")[2].split())]

    def expect(self, situation, act, files):
        situation(act)
        # (The commits made in memory a second apart only where nothing changed: there alone they can lie.)
        for script, changed in self.said(os.environ["PATH"] if files else self.slow_git()):
            with self.subTest(situation=situation.__name__, script=script, file=files):
                self.assertEqual(changed, files)

    def test_nothing_changed_is_never_said_changed(self):
        for situation in (self.three_bases, self.older_clash):
            self.expect(situation, None, [])

    def drop(self, rel):
        def act():
            self.git("rm", "-q", rel)
            self.commit(f"drops {rel}")
        return act

    def test_one_changed_file_is_always_said(self):
        for situation in (self.three_bases, self.older_clash):
            for rel, text in ((CLASH, clash("4 réglé par ce lot").replace("fin", "fin en douce")),
                              (CLASH, clash("4 réglé par l'intégration")), ("app/mien.kt", "retouché\n"),
                              ("app/neuf.kt", "neuf\n"), ("voisin.txt", "voisin en douce\n")):
                self.expect(situation, self.team(rel, text), [rel])
            for rel in (CLASH, "app/mien.kt", "voisin.txt"):
                self.expect(situation, self.drop(rel), [rel])

    def test_one_side_of_the_clash_taken_back_is_said(self):
        for situation, lines in ((self.three_bases, ("4", "4 du lot a", "4 du lot c")),
                                 (self.older_clash, ("4", "4 de l'autre lot", "4 de l'intégration"))):
            for line in lines:
                self.expect(situation, self.team(CLASH, clash(line)), [CLASH])

    def test_what_the_merge_brought_put_back_is_said(self):
        """Back to what the review saw: the integration's work would be lost, unsaid."""
        self.expect(self.older_clash, self.team("voisin.txt", "voisin\n"), ["voisin.txt"])
        self.expect(self.older_clash, self.drop("app/tiers.kt"), ["app/tiers.kt"])
        self.expect(self.older_clash, lambda: self.team("commun.txt", self.read("commun.txt").replace("ligne 9 intégration", "ligne 9"))(),
                    ["commun.txt"])


class AlreadyIn(Doors):
    """« déjà dans l'intégration »: only when the branch's head really is in the integration, wherever this is played."""
    IN = "déjà dans l'intégration"
    REAL = "se fusionne sans conflit"

    def lots(self, clash_with=None):
        """A reviewed lot that is not in the integration, which moved on since."""
        self.start()
        self.git("checkout", "-q", "-b", LOT)
        self.lot()
        self.git("checkout", "-q", "int")
        self.integration_moves()
        if clash_with:
            self.write("commun.txt", self.read("commun.txt").replace("ligne 5\n", clash_with))
            self.commit("the integration touches the lot's line")

    def played(self, *args, name="int"):
        return self.preflight(*args, PS_INTEGRATION=name)[1]

    def test_from_the_lot_s_own_workshop_the_merge_is_really_tried(self):
        self.lots()
        self.git("checkout", "-q", LOT)
        out = self.played()
        self.assertNotIn(self.IN, out)
        self.assertIn(self.REAL, out)
        self.assertIn("1 commit(s) d'intégration que la branche n'a pas", out)
        self.lots(clash_with="ligne 5 intégration\n")
        self.git("checkout", "-q", LOT)
        out = self.played()
        self.assertNotIn(self.IN, out)
        self.assertIn("conflit de fusion sur 1 fichier(s) : commun.txt", out)

    def test_the_other_checks_are_real_too_from_the_lot_s_workshop(self):
        self.lots()
        self.git("checkout", "-q", LOT)
        self.write("docs/decisions/tour-9-autre.md", "- pas à lui\n")
        self.commit("writes another lot's decisions")
        out = self.played()
        self.assertIn("changé après la relecture (", out)
        self.assertIn("docs/decisions/tour-9-autre.md", next(x for x in out.splitlines() if "décisions écrites ailleurs" in x))

    def test_a_batch_that_holds_the_lot_is_not_the_integration(self):
        self.lots()
        self.git("checkout", "-q", "-b", "eq/paquet-1", "int")
        self.merge(LOT)
        out = self.played()
        self.assertNotIn(self.IN, out)
        self.assertIn(self.REAL, out)

    def test_a_lot_given_after_the_one_built_on_it_is_not_in(self):
        self.lots()
        self.git("checkout", "-q", "-b", "eq/tour-9-haut", LOT)
        self.write("app/haut.kt", "le lot du haut\n")
        self.commit("the lot above")
        self.git("checkout", "-q", "int")
        out = self.played("tour-9", "haut", "z")
        self.assertNotIn(self.IN, out)
        self.assertEqual(out.count(self.REAL), 2, out)

    def test_two_lots_from_one_s_workshop_still_collide(self):
        """Played from the first lot's workshop, the second is tried on top of the integration AND the first."""
        self.lots()
        self.git("checkout", "-q", "-b", "eq/tour-9-y", "int")
        self.write("app/mien.kt", "un autre texte\n")
        self.commit("a lot that collides")
        self.git("checkout", "-q", LOT)
        out = self.played("tour-9", "z", "y")
        self.assertNotIn(self.IN, out)
        self.assertIn("conflit de fusion sur 1 fichier(s) : app/mien.kt", out)

    def test_a_branch_really_in_is_said_in(self):
        self.lots()
        self.merge(LOT)
        self.assertIn(self.IN, self.played())
        self.git("checkout", "-q", LOT)
        self.assertIn(self.IN, self.played(), "from the lot's workshop as well")

    def test_the_integration_known_by_origin_alone(self):
        self.lots()
        self.git("update-ref", "refs/remotes/origin/ailleurs", "int")
        self.git("checkout", "-q", LOT)
        out = self.played(name="ailleurs")
        self.assertNotIn(self.IN, out)
        self.assertIn(self.REAL, out)
        self.git("checkout", "-q", "int")
        self.merge(LOT)
        self.git("update-ref", "refs/remotes/origin/ailleurs", "int")
        self.assertIn(self.IN, self.played(name="ailleurs"))

    def test_an_old_local_copy_of_the_integration_is_not_believed(self):
        """The local branch is behind origin's: origin's is the integration."""
        self.lots()
        self.git("branch", "vieille", "int")
        self.merge(LOT)
        self.git("update-ref", "refs/remotes/origin/vieille", "int")
        self.assertIn(self.IN, self.played(name="vieille"))

    def test_an_unknown_integration_is_a_refusal(self):
        self.lots()
        self.git("checkout", "-q", LOT)
        code, out = self.preflight(PS_INTEGRATION="inconnue")
        self.assertEqual(code, 1, out)
        self.assertNotIn(self.IN, out)
        self.assertIn("RECALÉ  l'intégration « inconnue » est introuvable", out)


if __name__ == "__main__":
    unittest.main()
