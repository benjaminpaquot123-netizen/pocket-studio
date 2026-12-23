#!/usr/bin/env python3
"""FUSION-BASES (lot « banc-fusion »): the portal (scripts/bench/fusion-equipes.sh) and a lot built on another lot that
entered since. The branch and the integration then have TWO common ancestors; « git merge-base » names only one, and
what the other one holds (the other lot's work, or the integration's) reads as this lot's own: the portal refused
eq/rep-tuto-parties, merged by hand afterwards. The real portal is played on a toy repository, at its « controle » step
(every check, no merge, no self-test). Each case is played twice, either ancestor being the one git names.
CHEMIN-BANC (lot « rep-banc-restes »): a bench lot proven by a Python or shell test of its branch passes the check of
the zone report (rapport-zone.py), alone and through the portal.
  python3 -I scripts/bench/test_fusion_bases.py"""
import os
import re
import shutil
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = ("fusion-equipes.sh", "relecture-verdict.py", "rapport-zone.py", "verifie-chantier.py", "reparations.py", "json-merge-ok.py")
LOT = "eq/tour-9-z"
OTHER = "eq/tour-9-autre"
REVIEW = "docs/audits/ultra/tour-9-z-relecture.md"
FIVE = "".join(f"ligne {i}\n" for i in range(1, 10))


class Toy(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="fusion-bases-")
        self.addCleanup(shutil.rmtree, self.tmp, True)

    def start(self):
        """A fresh repository: the integration « int », the bench's tools, one file everybody shares."""
        self.repo = tempfile.mkdtemp(dir=self.tmp)
        self.clock = 1_800_000_000
        self.git("init", "-q", "-b", "int")
        for name in TOOLS:
            os.makedirs(self.path("scripts/bench"), exist_ok=True)
            shutil.copy(os.path.join(HERE, name), self.path("scripts/bench"))
        self.write("scripts/bench/portail-paquet.txt", "paquet: 12\n")
        self.write("docs/audits/ultra/rejeux/r1/oracle.txt", "oracle\n")
        self.write("commun.txt", FIVE)
        self.write("voisin.txt", "voisin\n")
        self.write("app/src/test/java/p/MienTest.kt", "package p\nclass MienTest {\n    @Test\n    fun itHolds() {}\n}\n")
        self.commit("the bench")

    def path(self, rel):
        return os.path.join(self.repo, rel)

    def write(self, rel, text):
        os.makedirs(os.path.dirname(self.path(rel)), exist_ok=True)
        with open(self.path(rel), "w", encoding="utf-8") as f:
            f.write(text)

    def git(self, *args):
        self.clock += 60
        date = f"{self.clock} +0000"
        env = dict(os.environ, GIT_AUTHOR_NAME="t", GIT_AUTHOR_EMAIL="t@localhost", GIT_COMMITTER_NAME="t",
                   GIT_COMMITTER_EMAIL="t@localhost", GIT_AUTHOR_DATE=date, GIT_COMMITTER_DATE=date)
        r = subprocess.run(["git", *args], cwd=self.repo, env=env, capture_output=True, text=True)
        self.assertEqual(r.returncode, 0, f"git {' '.join(args)}: {r.stdout}{r.stderr}")
        return r.stdout.strip()

    def commit(self, message):
        self.git("add", "-A")
        self.git("commit", "-q", "--allow-empty", "-m", message)
        return self.git("rev-parse", "HEAD")

    def other_lot(self):
        """The other lot's work: a file, a line of the shared file, its decisions."""
        self.write("app/autre.kt", "l'autre lot\n")
        self.write("commun.txt", FIVE.replace("ligne 1\n", "ligne 1 autre lot\n"))
        self.write("docs/decisions/tour-9-autre.md", "- une décision de l'autre lot\n")
        self.commit("the other lot")

    def integration_moves(self):
        self.write("app/tiers.kt", "un tiers\n")
        self.write("commun.txt", FIVE.replace("ligne 9\n", "ligne 9 intégration\n"))
        self.write("docs/decisions/tour-9-tiers.md", "- une décision d'un tiers\n")
        self.commit("the integration moves")

    def stacked(self, named, after=None):
        """The lot built on the other lot, reviewed, the integration merged in after its review; then the other lot
        enters. « named »: the ancestor « git merge-base » names (the newer one). « after »: what the team does last."""
        self.start()
        self.git("checkout", "-q", "-b", OTHER)
        if named == "integration":
            self.other_lot()
            self.git("checkout", "-q", "int")
            self.integration_moves()
        else:
            self.git("checkout", "-q", "int")
            self.integration_moves()
            self.git("checkout", "-q", OTHER)
            self.other_lot()
        moved = self.git("rev-parse", "int")
        self.git("checkout", "-q", "-b", LOT, OTHER)
        self.lot()
        self.git("merge", "-q", "--no-ff", "-m", "takes the integration in", "int")
        if after:
            after()
        self.git("checkout", "-q", "int")
        self.git("merge", "-q", "--no-ff", "-m", "the other lot enters", OTHER)
        self.assertEqual(len(self.git("merge-base", "--all", "int", LOT).split()), 2, "the toy has its two ancestors")
        self.assertEqual(self.git("merge-base", "int", LOT) == moved, named == "integration", "the ancestor git names")

    def alone(self, after=None):
        """The plain lot, one common ancestor: the integration merged in after the review."""
        self.start()
        self.git("checkout", "-q", "-b", LOT)
        self.lot()
        self.git("checkout", "-q", "int")
        self.integration_moves()
        self.git("checkout", "-q", LOT)
        self.git("merge", "-q", "--no-ff", "-m", "takes the integration in", "int")
        if after:
            after()
        self.git("checkout", "-q", "int")
        self.write("app/suite.kt", "la suite\n")
        self.commit("the integration goes on")
        self.assertEqual(len(self.git("merge-base", "--all", "int", LOT).split()), 1, "the toy has one ancestor")

    def lot(self):
        self.write("app/mien.kt", "ce lot\n")
        with open(self.path("commun.txt"), encoding="utf-8") as f:
            shared = f.read()
        self.write("commun.txt", shared.replace("ligne 5\n", "ligne 5 ce lot\n"))
        self.write("docs/audits/ultra/tour-9-z-rapport.md",
                   "# Rapport\n\ntests: MienTest\nfichiers: app/mien.kt, commun.txt\nchemin: Mien | test: MienTest#itHolds\n")
        read = self.commit("this lot")
        self.write(REVIEW, f"# Relecture\nrelu : {read}\n\nVerdict : 0 bloquant, 0 grave\n")
        self.commit("the review")

    def team(self, rel, text):
        """What the team writes after its review."""
        def act():
            self.write(rel, text)
            self.commit(f"writes {rel}")
        return act

    def portal(self, **env):
        env = {"PS_JUGE_BOOST": "", **env}
        batch = tempfile.mkdtemp(dir=self.tmp)
        head = self.git("rev-parse", "int")
        r = subprocess.run(["bash", "scripts/bench/fusion-equipes.sh", "tour-9", "z"], cwd=self.repo, capture_output=True, text=True,
                           env=dict(os.environ, PS_PAQUET_ETAPE="controle", PS_PAQUET_LOT=batch,
                                    GIT_AUTHOR_NAME="t", GIT_AUTHOR_EMAIL="t@localhost", GIT_COMMITTER_NAME="t", GIT_COMMITTER_EMAIL="t@localhost", **env))
        self.assertEqual(self.git("rev-parse", "int"), head, "the checks move nothing")
        return r.returncode, r.stdout + r.stderr

    def refused(self, code, out, file, *others):
        self.assertEqual(code, 3, out)
        line = next(x for x in out.splitlines() if "not merged" in x)
        self.assertIn(file, line)
        for other in others:
            self.assertNotIn(other, line)


class Bases(Toy):
    NAMED = ("integration", "autre lot")

    def test_a_lot_built_on_a_lot_that_entered_passes(self):
        for named in self.NAMED:
            with self.subTest(named=named):
                self.stacked(named)
                code, out = self.portal()
                self.assertEqual(code, 0, out)
                self.assertIn("checks passed", out)

    def test_a_plain_lot_passes(self):
        self.alone()
        code, out = self.portal()
        self.assertEqual(code, 0, out)

    def test_code_changed_after_the_review_is_refused(self):
        cases = (("app/mien.kt", "ce lot, retouché\n"), ("app/tiers.kt", "un tiers, retouché\n"), ("app/neuf.kt", "neuf\n"))
        for rel, text in cases:
            with self.subTest(bases=1, file=rel):
                self.alone(self.team(rel, text))
                self.refused(*self.portal(), rel, "commun.txt")
        for named in self.NAMED:
            for rel, text in cases + (("app/autre.kt", "l'autre lot, retouché\n"),):
                with self.subTest(bases=2, named=named, file=rel):
                    self.stacked(named, self.team(rel, text))
                    self.refused(*self.portal(), rel, "commun.txt")

    def test_the_shared_file_changed_after_the_review_is_refused(self):
        def act():
            with open(self.path("commun.txt"), encoding="utf-8") as f:
                text = f.read()
            self.team("commun.txt", text.replace("ligne 3\n", "ligne 3 en douce\n"))()
        self.alone(act)
        self.refused(*self.portal(), "commun.txt")
        for named in self.NAMED:
            with self.subTest(named=named):
                self.stacked(named, act)
                self.refused(*self.portal(), "commun.txt")

    def reviewed_again(self, rel, text):
        """The file is there BEFORE the review: only the rule on the lot's own files can refuse it."""
        def act():
            self.write(rel, text)
            read = self.commit(f"writes {rel}")
            self.write(REVIEW, f"# Relecture\nrelu : {read}\n\nVerdict : 0 bloquant, 0 grave\n")
            self.commit("the review again")
        return act

    def test_a_file_that_is_not_the_lot_s_to_write_is_refused(self):
        """Read by the review or not: another lot's decisions, the portal's traces, the batch."""
        for rel in ("docs/decisions/tour-9-autre.md", "docs/decisions/tour-9-tiers.md",
                    "docs/audits/ultra/portail/2026-01-01-tour-9-z/fusion.txt", "scripts/bench/portail-paquet.txt"):
            act = self.reviewed_again(rel, "paquet: 13\n")
            with self.subTest(bases=1, file=rel):
                self.alone(act)
                self.refused(*self.portal(), rel)
            for named in self.NAMED:
                with self.subTest(bases=2, named=named, file=rel):
                    self.stacked(named, act)
                    self.refused(*self.portal(), rel)


class AfterReview(Toy):
    """FUSION-RESTES: what happens to a file between its review and the portal. Only what the integration's merge gives
    goes in unread (the pre-flight's rule, pre-vol.sh « came_by_merge »). Each case is played on one common ancestor and
    on two."""

    def everywhere(self, act, file, *others):
        self.alone(act)
        with self.subTest(bases=1):
            self.refused(*self.portal(), file, *others)
        self.stacked("integration", act)
        with self.subTest(bases=2):
            self.refused(*self.portal(), file, *others)

    def accepted(self, act=None, **env):
        self.alone(act)
        with self.subTest(bases=1):
            code, out = self.portal(**env)
            self.assertEqual(code, 0, out)
        self.stacked("integration", act)
        with self.subTest(bases=2):
            code, out = self.portal(**env)
            self.assertEqual(code, 0, out)

    def text(self, rel):
        with open(self.path(rel), encoding="utf-8") as f:
            return f.read()

    def shell(self, *commands):
        """The team's own git commands after its review, committed."""
        def act():
            for c in commands:
                self.git(*c)
            self.commit("after the review")
        return act

    def test_a_reviewed_fix_undone_is_refused(self):
        """In a file both sides changed: back to the integration's own text, as a conflict taken whole on its side."""
        self.everywhere(lambda: self.team("commun.txt", self.text("commun.txt").replace("ligne 5 ce lot", "ligne 5"))(),
                        "commun.txt", "app/")

    def test_a_reviewed_file_dropped_is_refused(self):
        self.everywhere(self.shell(["rm", "-q", "app/mien.kt"]), "app/mien.kt", "commun.txt")

    def test_a_mode_changed_after_the_review_is_refused(self):
        """The text is the merge's, only the mode was set by hand."""
        self.everywhere(self.shell(["update-index", "--chmod=+x", "commun.txt"], ["checkout-index", "-f", "commun.txt"]), "commun.txt", "app/")

    def test_a_mode_the_integration_changed_passes(self):
        moves = self.integration_moves

        def with_mode():
            os.chmod(self.path("commun.txt"), 0o755)
            os.chmod(self.path("voisin.txt"), 0o755)
            moves()
        self.integration_moves = with_mode
        self.accepted()

    def test_a_file_put_back_after_the_merge_is_refused(self):
        """What the integration brought, put back as the review saw it: the same text on both sides of the review."""
        moves = self.integration_moves

        def with_neighbour():
            self.write("voisin.txt", "voisin réparé\n")
            moves()
        self.integration_moves = with_neighbour
        self.accepted()
        self.everywhere(self.team("voisin.txt", "voisin\n"), "voisin.txt", "commun.txt", "app/")
        self.everywhere(self.shell(["rm", "-q", "app/tiers.kt"]), "app/tiers.kt", "commun.txt", "voisin.txt")

    def test_a_shared_file_put_back_after_the_merge_is_refused(self):
        """A file both sides changed, back to its reviewed text: the integration's own fix would be lost, unsaid."""
        self.everywhere(lambda: self.team("commun.txt", self.text("commun.txt").replace("ligne 9 intégration", "ligne 9"))(),
                        "commun.txt", "app/")

    def test_a_dropped_file_never_hides_behind_a_look_alike(self):
        """The reviewed file dropped, its twin brought by the integration: git shows a file renamed, by its new name."""
        moves = self.integration_moves

        def with_twin():
            self.write("app/jumeau.kt", "ce lot\n")
            moves()
        self.integration_moves = with_twin
        self.everywhere(self.shell(["rm", "-q", "app/mien.kt"]), "app/mien.kt", "app/jumeau.kt")

    def test_a_name_with_an_accent_or_a_space_is_read(self):
        for rel in ("app/été.kt", "app/deux mots.kt"):
            with self.subTest(file=rel):
                self.everywhere(self.team(rel, "en douce\n"), rel, "commun.txt")

    def renamed(self, old, new, text):
        """Before the review: a file of the integration taken under another name."""
        start = self.start

        def with_file():
            start()
            self.write(old, text)
            self.commit("a file already there")
        self.start = with_file

        def act():
            os.makedirs(os.path.dirname(self.path(new)), exist_ok=True)
            self.git("mv", old, new)
            self.write(REVIEW, f"# Relecture\nrelu : {self.commit('renames')}\n\nVerdict : 0 bloquant, 0 grave\n")
            self.commit("the review again")
        self.alone(act)
        return self.portal()

    def test_another_lot_s_decisions_renamed_as_its_own_are_refused(self):
        self.refused(*self.renamed("docs/decisions/tour-8-vieux.md", "docs/decisions/tour-9-z.md", "- une décision\n" * 9),
                     "docs/decisions/tour-8-vieux.md")

    def test_a_red_evidence_renamed_is_asked_for_by_both_names(self):
        one, two = "1" * 40, "2" * 40
        folder = "docs/audits/ultra/rouges-constates/"
        code, out = self.renamed(f"{folder}{one}/rouge.xml", f"{folder}{two}/rouge.xml", "<rouge/>\n" * 9)
        self.assertEqual(code, 3, out)
        for sha in (one, two):
            self.assertIn(f"red evidence rouges-constates/{sha} brought without", out)

    def test_a_long_review_is_read_to_its_end(self):
        """« … | head -1 » leaves at the first line: with more than a pipe holds behind it, the writer dies of SIGPIPE and,
        under pipefail and set -e, the portal with it, saying nothing."""
        def act():
            read = self.git("rev-parse", "HEAD")
            self.write(REVIEW, "# Relecture\n" + f"relu : {read}\n" * 20000 + "\nVerdict : 0 bloquant, 0 grave\n")
            self.commit("a long review")
        self.accepted(act)

    def test_no_pipe_of_the_portal_ends_in_head(self):
        """The same leak where no toy goes: the traces step, the judge's previous trace."""
        for name in ("fusion-equipes.sh", "fusion-touche-lot.sh"):
            with open(os.path.join(HERE, name), encoding="utf-8") as f:
                found = [f"{name}:{n}" for n, line in enumerate(f, 1) if re.search(r"\|\s*head\b", line.partition(" # ")[0])]
            self.assertEqual(found, [])

    def test_what_the_merge_gives_passes(self):
        """A json both sides extend, the register as a set of lines, a deletion, a screenshot in boost mode."""
        register = "docs/audits/ultra/corrections.tsv"
        start, lot, moves = self.start, self.lot, self.integration_moves

        def with_files():
            start()
            self.write("app/a.json", '{\n  "a": "1"\n}\n')
            self.write(register, "a\n")
            self.write("app/vieux.kt", "vieux\n")
            self.write("app/ecran.png", "png\n")
            self.write("docs/audits/ultra/EN-COURS.md", "- boost: actif 2026-12-01 (fin de tour)\n")
            self.commit("more files")

        def lot_too():
            self.write("app/a.json", '{\n  "a": "1",\n  "lot": "2"\n}\n')
            self.write("app/ecran.png", "png du lot\n")
            lot()

        def moves_too():
            self.write("app/a.json", '{\n  "a": "1",\n  "integration": "3"\n}\n')
            self.write(register, "a\nintégration\n")
            self.write("app/ecran.png", "png de l'intégration\n")
            os.remove(self.path("app/vieux.kt"))
            moves()

        def merge_by_hand():
            self.write("app/a.json", '{\n  "a": "1",\n  "integration": "3",\n  "lot": "2"\n}\n')
            self.write("app/ecran.png", "png refait\n")
        self.start, self.lot, self.integration_moves = with_files, lot_too, moves_too
        real = self.git

        def git(*args):
            if args[0] != "merge":
                return real(*args)
            try:
                return real(*args)
            except AssertionError:
                merge_by_hand()
                return self.commit("merged by hand")
        self.git = git
        self.accepted(PS_JUGE_BOOST="1", PS_BOOST_NOW="1796122800")
        self.alone()
        code, out = self.portal()
        self.refused(code, out, "app/ecran.png", "a.json", register, "vieux")

    def test_today_s_version_of_the_integration_passes(self):
        """The integration moved again since the merge: the team took that one file from it, as it stands there."""
        self.alone()
        self.write("voisin.txt", "voisin 1\n")
        self.write("app/tiers.kt", "un tiers, encore\n")
        self.commit("the integration goes on again")
        self.git("checkout", "-q", LOT)
        self.git("checkout", "int", "--", "voisin.txt", "app/tiers.kt")
        self.commit("takes two files as they are today")
        self.git("checkout", "-q", "int")
        code, out = self.portal()
        self.assertEqual(code, 0, out)


class BenchPath(Toy):
    """« chemin: <endroit> | test: scripts/…/test_x.py » (or .sh), in the report the portal and the pre-flight read."""

    REPORT = "docs/audits/ultra/tour-9-z-rapport.md"
    PY = "import unittest\n\n\nclass T(unittest.TestCase):\n    def test_holds(self):\n        self.assertTrue(True)\n"
    SH = "#!/usr/bin/env bash\n[ -f there ] || exit 1\n"

    def said(self, *paths):
        """The checker's answer on a branch whose report has these « chemin: » lines."""
        self.write(self.REPORT, "tests: p.MienTest\n" + "".join(f"chemin: le banc | test: {p}\n" for p in paths))
        self.commit("the report")
        r = subprocess.run([sys.executable, "-I", self.path("scripts/bench/rapport-zone.py"), LOT, self.REPORT],
                           cwd=self.repo, capture_output=True, text=True)
        return r.returncode, r.stdout + r.stderr

    def setUp(self):
        super().setUp()
        self.start()
        self.git("checkout", "-q", "-b", LOT)

    def test_a_script_test_of_the_branch_is_accepted(self):
        self.write("scripts/bench/test_neuf.py", self.PY)
        self.write("scripts/son/outils/test_neuf.sh", self.SH)
        self.write("scripts/ci/test_direct.py", "import sys\nsys.exit(0 if 1 + 1 == 2 else 1)\n")
        for path in ("scripts/bench/test_neuf.py", "scripts/son/outils/test_neuf.sh", "scripts/ci/test_direct.py"):
            with self.subTest(path=path):
                self.assertEqual(self.said(path), (0, "filtre: p.MienTest\n"))
        self.assertEqual(self.said("scripts/bench/test_neuf.py", "MienTest#itHolds"), (0, "filtre: p.MienTest\n"),
                         "beside a test of the application; a script never becomes a Gradle filter")

    def test_the_portal_takes_it(self):
        def act():
            self.write("scripts/bench/test_neuf.py", self.PY)
            with open(self.path(self.REPORT), encoding="utf-8") as f:
                text = f.read()
            self.write(self.REPORT, text + "chemin: le banc | test: scripts/bench/test_neuf.py\n")
            read = self.commit("the bench's own test")
            self.write(REVIEW, f"# Relecture\nrelu : {read}\n\nVerdict : 0 bloquant, 0 grave\n")
            self.commit("the review again")
        self.alone(act)
        code, out = self.portal()
        self.assertEqual(code, 0, out)

    def test_what_is_no_test_of_the_branch_is_refused(self):
        self.write("scripts/bench/outil.py", self.PY)
        self.write("scripts/bench/test_vide.py", "")
        self.write("scripts/bench/test_vide.sh", "#!/usr/bin/env bash\n# exit 1\necho oui\n")
        self.write("scripts/bench/test_parle.py", '"""def test_nothing(): assert False"""\nprint("oui")\n')
        self.write("scripts/bench/test_casse.py", "def test_x(:\n")
        self.write("scripts/bench/test_saute.py", self.PY.replace("    def test", "    @unittest.skip('un jour')\n    def test"))
        self.write("scripts/bench/test_donnees.txt", "exit 1\n")
        self.write("docs/test_ailleurs.py", self.PY)
        self.write("scripts/bench/dossier/test_dossier.py/lisez.txt", "exit 1\n")
        os.symlink("../../commun.txt", self.path("scripts/bench/test_lien.sh"))
        for path in ("scripts/bench/test_absent.py", "scripts/bench/outil.py", "scripts/bench/test_vide.py",
                     "scripts/bench/test_vide.sh", "scripts/bench/test_parle.py", "scripts/bench/test_casse.py",
                     "scripts/bench/test_saute.py", "scripts/bench/test_donnees.txt", "docs/test_ailleurs.py",
                     "scripts/../docs/test_ailleurs.py", "scripts/bench/dossier/test_dossier.py",
                     "scripts/bench/test_lien.sh", "scripts/bench/"):
            with self.subTest(path=path):
                code, out = self.said(path)
                self.assertEqual(code, 1, out)
                self.assertIn("scripts/", out)

    def test_a_script_only_on_the_disk_is_refused(self):
        """The branch is read, never the working files."""
        self.write("scripts/bench/test_local.py", self.PY)
        self.write(".git/info/exclude", "scripts/bench/test_local.py\n")
        code, out = self.said("scripts/bench/test_local.py")
        self.assertEqual(code, 1, out)
        self.assertIn("scripts/bench/test_local.py", out)

    def test_a_test_of_the_application_is_judged_as_before(self):
        self.assertEqual(self.said("MienTest#itHolds"), (0, "filtre: p.MienTest\n"))
        for path in ("MienTest#absente", "AutreTest#itHolds", "MienTest"):
            with self.subTest(path=path):
                self.assertEqual(self.said(path)[0], 1)


class BoostStates(Toy):
    """TUYAU-CASSE (lot « rep-banc-restes »): in boost mode the portal reads what the register's check said, to refuse a
    lot that gives itself a reserved state. Behind a pipe, « grep -q » leaves at the first match, the writer dies of
    SIGPIPE and pipefail made « found » read as « missing »: the reserved state went in. Now and then for a short
    answer, always for a long one."""

    def register(self, state, lines):
        with open(os.path.join(HERE, "reparations.py"), encoding="utf-8") as f:
            columns = re.search(r"^COLUMNS = \[(.*?)\]", f.read(), re.M | re.S).group(1)
        columns = re.findall(r'"([^"]+)"', columns)
        rows = [dict.fromkeys(columns, "x") | {"tour": "tour-9", "item": f"n{i}", "siege": "a", "ecran": str(i), "etat": state}
                for i in range(lines)]
        return "\n".join("\t".join(r) for r in [columns] + [[row[c] for c in columns] for row in rows]) + "\n"

    def boosted(self, state, lines):
        def act():
            self.write("docs/audits/ultra/corrections.tsv", self.register(state, lines))
            read = self.commit("the lot's own lines")
            self.write(REVIEW, f"# Relecture\nrelu : {read}\n\nVerdict : 0 bloquant, 0 grave\n")
            self.commit("the review again")
        self.alone(act)
        self.git("checkout", "-q", "int")
        self.write("docs/audits/ultra/EN-COURS.md", "- boost: actif 2026-12-01 (fin de tour)\n")
        self.commit("boost")
        return self.portal(PS_JUGE_BOOST="1", PS_BOOST_NOW="1796122800")

    def test_a_reserved_state_is_refused_in_boost_mode(self):
        for lines in (1, 2000):
            with self.subTest(lines=lines):
                code, out = self.boosted("corrigé", lines)
                self.assertEqual(code, 11, out[-600:])
                self.assertIn("gives itself a state of the repairs register", out[:2000])

    def test_the_lot_s_own_lines_pass_in_boost_mode(self):
        code, out = self.boosted("tenté", 3)
        self.assertEqual(code, 0, out[-600:])
        self.assertIn("accepted in boost mode", out)


if __name__ == "__main__":
    unittest.main()
