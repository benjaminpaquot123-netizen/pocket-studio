#!/usr/bin/env python3
"""REP-BANC-BASES: the portal (scripts/bench/fusion-equipes.sh) and the pre-flight (scripts/bench/pre-vol.sh) say the
same thing of the same lot. Both real scripts are played on toy repositories (test_fusion_bases.py's), the portal at its
« controle » step; of the pre-flight, only the line on the point at stake is read (a toy has no Android SDK).
  python3 -I scripts/bench/test_portes_bases.py"""
import os
import re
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
        r = subprocess.run(["git", "merge", "--no-commit", "--no-ff", other], cwd=self.repo, capture_output=True, text=True,
                           env=dict(os.environ, GIT_COMMITTER_NAME="t", GIT_COMMITTER_EMAIL="t@localhost", GIT_AUTHOR_NAME="t", GIT_AUTHOR_EMAIL="t@localhost"))
        self.assertIn(CLASH, r.stdout, "the toy has its conflict: " + r.stderr)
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

    def relay(self, after=None):
        """The lot is built on two lots that contradict each other and settled it before its review. Each of the two then
        gets one more commit, merged into the lot after the review without a clash; the integration takes them both."""
        self.start()
        for n in "ab":
            self.git("checkout", "-q", "-b", f"eq/tour-9-{n}", "int")
            self.write(CLASH, clash(f"4 du lot {n}"))
            self.write(f"app/{n}.kt", f"{n}\n")
            self.commit(f"lot {n}")
        self.git("checkout", "-q", "-b", LOT, "eq/tour-9-a")
        self.merge("eq/tour-9-b", "4 réglé par ce lot")
        self.lot()
        for n in "ab":
            self.git("checkout", "-q", f"eq/tour-9-{n}")
            self.write(f"app/{n}.kt", f"{n} réparé\n")
            self.commit(f"lot {n} repaired")
            self.git("checkout", "-q", LOT)
            self.merge(f"eq/tour-9-{n}")
        if after:
            after()
        self.git("checkout", "-q", "int")
        self.merge("eq/tour-9-a")
        self.merge("eq/tour-9-b", "4 réglé par l'intégration")

    def test_a_relay_merged_after_the_review_is_not_said_changed(self):
        self.expect(self.relay, None, [])

    def test_a_changed_file_is_said_after_a_relay(self):
        for rel, text in ((CLASH, clash("4 réglé par l'intégration")), (CLASH, clash("4 du lot a")), ("app/mien.kt", "retouché\n"),
                          ("app/a.kt", "a\n"), ("app/b.kt", "b retouché\n"), ("app/neuf.kt", "neuf\n")):
            def act():
                self.write(rel, text)
                self.commit(f"changes {rel}")
            self.expect(self.relay, act, [rel])
        for rel in (CLASH, "app/a.kt"):
            self.expect(self.relay, self.drop(rel), [rel])

        def inside_the_merge():
            self.write("app/mien.kt", "glissé dans la fusion\n")
            self.git("add", "app/mien.kt")
            self.git("commit", "-q", "--amend", "--no-edit")
        self.expect(self.relay, inside_the_merge, ["app/mien.kt"])

    def test_a_merge_the_integration_does_not_hold_is_said(self):
        def act():
            self.git("checkout", "-q", "-b", "eq/tour-9-inconnu", "eq/tour-9-a")
            self.write("app/a.kt", "a jamais entré\n")
            self.commit("never entered")
            self.git("checkout", "-q", LOT)
            self.merge("eq/tour-9-inconnu")
        self.relay(act)
        for script, changed in self.said(os.environ["PATH"]):
            with self.subTest(script=script):
                self.assertIn("app/a.kt", changed)

    REGISTER = "docs/audits/ultra/corrections.tsv"

    def below(self, rel, first, theirs, ours, after):
        """The lot is built on another one, which wrote in this shared file; the integration writes in it too and is merged
        in after the review, without a clash; then the lot below enters."""
        self.start()
        self.write(rel, first)
        self.commit("the shared file")
        self.git("checkout", "-q", "-b", OTHER)
        self.write(rel, theirs)
        self.commit("the lot below")
        self.git("checkout", "-q", "-b", LOT)
        self.lot()
        self.git("checkout", "-q", "int")
        self.write(rel, ours)
        self.commit("the integration")
        self.git("checkout", "-q", LOT)
        self.merge("int")
        after()
        self.git("checkout", "-q", "int")
        self.merge(OTHER)

    def test_a_line_of_the_register_undone_by_hand_is_said(self):
        rows = [f"{n}\ttenté\n" for n in range(9)]
        theirs, ours = list(rows), list(rows)
        theirs[7], ours[1] = "7\tconstaté\n", "1\tconstaté\n"
        for name, undone in (("lowered", [rows[0], ours[1], *rows[2:]]), ("dropped", [rows[0], ours[1], *rows[2:7], rows[8]])):
            def act():
                self.write(self.REGISTER, "".join(undone))
                self.commit("undoes the lot below")
            self.below(self.REGISTER, "".join(rows), "".join(theirs), "".join(ours), act)
            for script, changed in self.said(os.environ["PATH"]):
                with self.subTest(name, script=script):
                    self.assertEqual(changed, [self.REGISTER])

    HEAD = "tour\titem\tsiege\tecran\tetat\tcommit\ttest\tnote\tcible\tphrase_acceptation\tsiege_origine\tconstat\n"
    ROWS = [HEAD, *(f"tour-9\tn{n}\tz\t{n}\tpas pris\tabc\tx\tx\tx\tx\tx\tx\n" for n in range(1, 9))]

    def own(self, rel, first, mine, ours, merged, last, settled=False):
        """The lot writes <mine> in this shared file and is read. The integration (<ours>, when <merged>) is merged in,
        with a clash elsewhere settled by hand when <settled> (no replay then); the team leaves the file as <last>."""
        self.start()
        self.write(rel, first)
        self.commit("the shared file")
        self.git("checkout", "-q", "-b", LOT)
        self.write(rel, mine)
        if settled:
            self.write(CLASH, clash("4 de ce lot"))
        self.lot()
        self.git("checkout", "-q", "int")
        self.write(rel, ours)
        if settled:
            self.write(CLASH, clash("4 de l'intégration"))
        self.commit("the integration")
        self.git("checkout", "-q", LOT)
        if merged:
            self.merge("int", "4 réglé par ce lot" if settled else None)
        if last is not None:
            self.write(rel, last)
            self.commit("the team's last word")
        self.git("checkout", "-q", "int")

    def test_the_lot_s_own_line_of_the_register_undone_is_said(self):
        rows, theirs = self.ROWS, [r.replace("pas pris", "tenté") if n == 1 else r for n, r in enumerate(self.ROWS)]
        mine = [*rows[:7], rows[7].replace("pas pris", "tenté"), rows[8]]
        for merged, held in ((False, rows), (True, theirs)):
            for name, last in (("as before", held), ("twice", [*held[:7], mine[7], *held[7:]])):
                self.own(self.REGISTER, "".join(rows), "".join(mine), "".join(theirs), merged, "".join(last))
                for script, changed in self.said(os.environ["PATH"]):
                    with self.subTest(name, merged=merged, script=script):
                        self.assertEqual(changed, [self.REGISTER])

    def test_the_lot_s_own_line_is_looked_for_without_a_replay_too(self):
        rows, theirs = self.ROWS, [r.replace("pas pris", "tenté") if n == 1 else r for n, r in enumerate(self.ROWS)]
        more = rows[8].replace("n8", "neuf")
        for last, files in ((None, [CLASH]), ("".join(theirs), sorted([CLASH, self.REGISTER]))):
            self.own(self.REGISTER, "".join(rows), "".join(rows) + more, "".join(theirs), True, last, settled=True)
            for script, changed in self.said(os.environ["PATH"]):
                with self.subTest(script=script, undone=last is not None):
                    self.assertEqual(sorted(changed), files)

    def test_the_register_merged_by_hand_line_by_line(self):
        """No replay: the lot's line may only go where the integration changed that very row too, never for a neighbour
        with the same first cells; a line the integration wrote twice is no change of the lot's."""
        rows = self.ROWS
        again, mine = rows[7].replace("abc", "autre"), rows[7].replace("pas pris", "tenté")
        ours, both = mine.replace("abc", "ours"), again.replace("pas pris", "tenté")
        cases = (("another line of the same cells", rows, [*rows[:7], mine, rows[8]], [*rows, again], [*rows[:7], rows[8], again], True),
                 ("the neighbour changed", [*rows, again], [*rows[:7], mine, rows[8], again], [*rows, ours], [*rows[:7], rows[8], ours], True),
                 ("the other of its two", [*rows, again], [*rows[:7], mine, rows[8], both], [*rows[:7], ours, rows[8], again],
                  [*rows[:7], ours, mine, rows[8]], True),
                 ("the very row", rows, [*rows[:7], mine, rows[8]], [*rows[:7], ours, rows[8]], [*rows[:7], ours, rows[8]], False),
                 ("one of two the same", [*rows, rows[7]], rows, [*rows, rows[7], again], [*rows, again], False),
                 ("written twice", rows, [*rows[:7], mine, rows[8]], [*rows, rows[7]], [*rows[:7], mine, rows[8], rows[7]], False))
        for name, first, read, theirs, last, told in cases:
            self.own(self.REGISTER, *("".join(x) for x in (first, read, theirs)), True, "".join(last), settled=True)
            for script, changed in self.said(os.environ["PATH"]):
                with self.subTest(name, script=script):
                    self.assertEqual(self.REGISTER in changed, told, changed)

    def test_a_json_written_again_with_the_same_values_is_said(self):
        self.own("app/a.json", '{\n  "a": "1"\n}\n', '{\n  "a": "1",\n  "b": "2"\n}\n', '{\n  "a": "1"\n}\n', False,
                 '{\n  "b": "2",\n  "a": "1"\n}\n')
        for script, changed in self.said(os.environ["PATH"]):
            with self.subTest(script=script):
                self.assertEqual(changed, ["app/a.json"])

    def test_a_list_of_commits_git_does_not_give_clears_nothing(self):
        real = shutil.which("git")
        for given in ("", f'"{real}" "$@" | sed -n 1p; '):
            self.expect_with(self.fake_git(f'case " $* " in *" rev-list --first-parent "*) {given}exit 128 ;; esac\n'))

    def test_ancestors_git_cannot_put_together_never_open_the_way(self):
        """Read against one of the two ancestors only, what the other one held and the team undid would not be seen."""
        for broken in ("commit-tree", "show -s --format=%ct", "merge-tree"):
            path = self.fake_git(f'case " $* " in *" {broken} "*) exit 128 ;; esac\n')
            for n in "ab":
                def act():
                    self.write(f"app/{n}.kt", f"{n}\n")
                    self.commit("undoes a repair")
                self.relay(act)
                with self.subTest(broken=broken, undone=n):
                    code, out = self.portal(PATH=path)
                    self.assertNotEqual(code, 0, out)
                    code, out = self.preflight(PATH=path)
                    self.assertNotEqual(code, 0, out)
                    self.assertNotIn("rien n'a changé depuis", out)

    def fake_git(self, lines):
        folder = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, folder)
        with open(os.path.join(folder, "git"), "w", encoding="utf-8") as f:
            f.write(f'#!/usr/bin/env bash\n{lines}exec "{shutil.which("git")}" "$@"\n')
        os.chmod(os.path.join(folder, "git"), 0o755)
        return folder + os.pathsep + os.environ["PATH"]

    def expect_with(self, path):
        def act():
            self.write("voisin.txt", "voisin\n")
            self.commit("puts it back")
        self.older_clash(act)
        for script, changed in self.said(path):
            with self.subTest(script=script):
                self.assertIn("voisin.txt", changed)

    def test_a_clash_settled_after_the_review_then_turned_over_is_said(self):
        """A json both sides changed: the merge does not replay, the reading file by file still says it."""
        self.start()
        self.write("app/a.json", '{\n  "a": "0"\n}\n')
        self.commit("the shared file")
        self.git("checkout", "-q", "-b", OTHER)
        self.write("app/a.json", '{\n  "a": "dessous"\n}\n')
        self.commit("the lot below")
        self.git("checkout", "-q", "-b", LOT)
        self.lot()
        self.git("checkout", "-q", "int")
        self.write("app/a.json", '{\n  "a": "intégration"\n}\n')
        self.commit("the integration")
        self.git("checkout", "-q", LOT)
        self.git("merge", "-q", "--no-ff", "-X", "ours", "-m", "takes the integration in", "int")
        self.write("app/a.json", '{\n  "a": "intégration"\n}\n')
        self.commit("turns it over")
        self.git("checkout", "-q", "int")
        self.git("merge", "-q", "--no-ff", "-X", "theirs", "-m", "takes the lot below in", OTHER)
        for script, changed in self.said(os.environ["PATH"]):
            with self.subTest(script=script):
                self.assertEqual(changed, ["app/a.json"])

    def renamed(self, after=None):
        """The integration renames a file the lot had changed; git merges it cleanly after the review."""
        self.start()
        self.git("checkout", "-q", "-b", LOT)
        self.write(CLASH, clash("4").replace("fin", "fin du lot"))
        self.lot()
        self.git("checkout", "-q", "int")
        self.git("mv", CLASH, "deplace.txt")
        self.commit("the integration renames it")
        self.git("checkout", "-q", LOT)
        self.merge("int")
        if after:
            after()
        self.git("checkout", "-q", "int")

    def test_a_file_renamed_by_the_merge_is_not_said_changed(self):
        self.expect(self.renamed, None, [])

        def act():
            self.write("deplace.txt", clash("4"))
            self.commit("the reviewed line undone")
        self.expect(self.renamed, act, ["deplace.txt"])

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

    def two_that_collide(self, *names):
        """(Each behind the integration, as z is.)"""
        for n in names:
            self.git("checkout", "-q", "-b", f"eq/tour-9-{n}", f"{LOT}~2")
            self.write("app/col.kt", f"le texte de {n}\n")
            self.commit(f"lot {n}")

    COLLIDE = "conflit de fusion sur 1 fichier(s) : app/col.kt"

    def test_a_zone_given_before_is_not_forgotten(self):
        """The lot's workshop is behind the integration: the zones already tried stay under the next one."""
        self.lots()
        self.two_that_collide("a", "y")
        self.git("checkout", "-q", LOT)
        self.assertIn(self.COLLIDE, self.played("tour-9", "a", "z", "y"))

    def test_what_a_batch_behind_the_integration_holds_is_not_forgotten(self):
        self.lots()
        self.two_that_collide("w", "y")
        self.git("checkout", "-q", "-b", "eq/paquet-1", f"{LOT}~2")
        self.merge("eq/tour-9-w")
        self.merge(LOT)
        self.assertIn(self.COLLIDE, self.played("tour-9", "z", "y"))

    def test_a_workshop_that_clashes_with_the_integration_is_said(self):
        self.lots()
        self.two_that_collide("w")
        self.git("checkout", "-q", "-b", "eq/paquet-1", f"{LOT}~2")
        self.merge("eq/tour-9-w")
        self.merge(LOT)
        self.git("checkout", "-q", "int")
        self.write("app/col.kt", "le texte de l'intégration\n")
        self.commit("the integration writes it too")
        self.git("checkout", "-q", "eq/paquet-1")
        self.assertIn("RECALÉ  ce qui est ouvert ici ne se fusionne pas avec l'intégration", self.played())
        self.git("checkout", "-q", "-b", "eq/tour-9-y", f"{LOT}~2")
        self.write("app/col.kt", "le texte de l'intégration\n")
        self.commit("lot y, as the integration has it")
        self.git("checkout", "-q", "eq/paquet-1")
        self.assertIn(self.COLLIDE, self.played("tour-9", "z", "y"), "the lot the batch holds is still there")

    def test_the_integration_ahead_of_the_workshop_is_not_forgotten(self):
        self.lots()
        self.two_that_collide("y")
        self.git("checkout", "-q", "-b", "eq/paquet-1", f"{LOT}~2")
        self.merge(LOT)
        self.git("checkout", "-q", "int")
        self.write("app/col.kt", "le texte de l'intégration\n")
        self.commit("the integration writes it too")
        self.git("checkout", "-q", "eq/paquet-1")
        self.assertIn(self.COLLIDE, self.played("tour-9", "z", "y"))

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


class ControlSeat(Doors):
    """A lot of the tutorial comes with its control seat: read where the bench writes it, for each kind of lot."""

    def seated(self, tour, folder, seat="s1a", named=None, spoil=None, tested=None):
        """The lot eq/<tour>-01 with its seat in sieges/<folder>/…; what the portal and the pre-flight say of the seat:
        [(script, "" when accepted, else the refusal)]."""
        self.start()
        self.git("checkout", "-q", "-b", f"eq/{tour}-01")
        self.write("app/src/main/java/p/tuto/Lecon.kt", "une leçon\n")
        sha = self.commit("the lesson")
        if spoil:
            spoil()
        sha = tested(sha) if tested else sha
        self.write(f"docs/audits/ultra/sieges/{folder}/rapport.md", f"# Siège\ncode testé : {sha}\nsiege: x\n\ntout va bien\n")
        self.write(f"docs/audits/ultra/{tour}-01-rapport.md",
                   "# Rapport\n\ntests: MienTest\nfichiers: app/src/main/java/p/tuto/Lecon.kt\nchemin: Mien | test: MienTest#itHolds\n"
                   f"controle: {named or seat} | code testé: {sha} | bloqués: 0 | graves neufs: 0\n")
        read = self.commit("the seat and the report")
        self.write(f"docs/audits/ultra/{tour}-01-relecture.md", f"# Relecture\nrelu : {read}\n\nVerdict : 0 bloquant, 0 grave\n")
        self.commit("the review")
        self.git("checkout", "-q", "int")
        r = subprocess.run(["bash", "scripts/bench/fusion-equipes.sh", tour, "01"], cwd=self.repo, capture_output=True, text=True,
                           env=dict(os.environ, PS_JUGE_BOOST="", PS_PAQUET_ETAPE="controle", PS_PAQUET_LOT=tempfile.mkdtemp(dir=self.tmp)))
        out = r.stdout + r.stderr
        line = next((x for x in out.splitlines() if "without its control seat" in x), "")
        self.assertEqual(r.returncode, 10 if line else 0, out)
        said = [("fusion-equipes.sh", line)]
        _, out = self.preflight(tour, "01")
        self.at = next((x for x in out.splitlines() if "committer le dossier du siège" in x), "")
        line = next((x for x in out.splitlines() if "lot du tuto sans son siège" in x), "")
        self.assertNotEqual(bool(line), "siège(s) de contrôle acceptés" in out, out)
        return said + [("pre-vol.sh", line)]

    def accepted(self, *args, **kw):
        for script, refusal in self.seated(*args, **kw):
            with self.subTest(script=script, args=args):
                self.assertEqual(refusal, "")

    def turned_down(self, why, *args, **kw):
        for script, refusal in self.seated(*args, **kw):
            with self.subTest(script=script, args=args):
                self.assertIn(why, refusal)

    def test_the_seat_of_a_small_lot_is_found(self):
        """« eq/p-<n> »: its seats are in sieges/petites/."""
        self.accepted("p", "petites/controle/s1a/a")
        self.accepted("p", "petites/controle/s1a")
        self.accepted("p", "petites/controle/s1a/b", named="s1a/b")

    def test_the_seat_of_a_t18_or_a_tour_lot_is_found(self):
        self.accepted("t18", "t18/controle/s1a")
        self.accepted("t18", "t18/controle/s1a/c")
        self.accepted("tour-9", "tour-9/controle/s1a")

    def test_the_folder_announced_is_the_one_read(self):
        for tour, folder in (("p", "petites"), ("t18", "t18")):
            self.seated(tour, "ailleurs/controle/s1a")
            with self.subTest(tour=tour):
                self.assertIn(f"docs/audits/ultra/sieges/{folder}/controle/<id>/", self.at)

    def test_a_seat_that_is_not_there_is_refused(self):
        self.turned_down("no report docs/audits/ultra/sieges/petites/controle/s1b/rapport.md", "p", "petites/controle/s1a", named="s1b")
        self.turned_down("no report docs/audits/ultra/sieges/t18/controle/s1b/rapport.md", "t18", "t18/controle/s1a", named="s1b")

    def test_a_seat_of_another_lot_is_refused(self):
        """Another round's folder, or a seat that played another branch."""
        self.turned_down("no report", "p", "t18/controle/s1a")
        self.turned_down("no report", "p", "p/controle/s1a")
        self.turned_down("no report", "t18", "petites/controle/s1a")

        def other_branch(_):
            here = self.git("rev-parse", "--abbrev-ref", "HEAD")
            self.git("checkout", "-q", "-b", "autre", "int")
            self.write("app/src/main/java/p/tuto/Lecon.kt", "une leçon\n")
            sha = self.commit("another lot's lesson")
            self.git("checkout", "-q", here)
            return sha
        for tour, folder in (("p", "petites"), ("t18", "t18")):
            self.turned_down("is not an ancestor", tour, f"{folder}/controle/s1a", tested=other_branch)

    def test_a_seat_older_than_the_last_lesson_is_refused(self):
        def again():
            self.write("app/src/main/java/p/tuto/Lecon.kt", "une leçon, retouchée\n")
            self.commit("the lesson again")
        for tour, folder in (("p", "petites"), ("t18", "t18")):
            self.turned_down("was played before the lot's last change", tour, f"{folder}/controle/s1a", spoil=again)


def side_by_side(ways=4):
    """Every test once, dealt out to <ways> processes: each plays the doors on a toy of its own. (The quick checks keep
    each part under 8 minutes.) Red when one is red, or when the processes did not play every test."""
    names = [f"{type(test).__name__}.{test._testMethodName}"
             for case in unittest.defaultTestLoader.loadTestsFromModule(sys.modules[__name__]) for test in case]
    assert len(names) >= ways, names  # (a process given no name would play them all, side by side again)
    runs = [subprocess.Popen([sys.executable, "-I", os.path.abspath(__file__), *names[way::ways]], stderr=subprocess.PIPE,
                             text=True) for way in range(ways)]
    said = [run.communicate()[1] for run in runs]
    sys.stderr.write("".join(said))
    played = sum(int(n) for text in said for n in re.findall(r"^Ran (\d+) tests? in", text, re.M))
    print(f"{played} tests played of {len(names)}")
    return 0 if played == len(names) and not any(run.returncode for run in runs) else 1


if __name__ == "__main__":
    if len(sys.argv) == 1:
        sys.exit(side_by_side())
    unittest.main()
