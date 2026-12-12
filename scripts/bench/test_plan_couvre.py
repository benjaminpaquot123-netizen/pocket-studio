#!/usr/bin/env python3
"""G13 (PLAN-TOUR-10 § 9.2): plan-couvre.py on toy depots. Each case commits the error (an open retour, a @KnownDefect,
a « pas pris » missing from the plan, a scripts/ path cited by a decision of the tour that does not exist) and is refused
with a clear French sentence; the correct case passes."""
import os
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
SCRIPT = os.path.join(HERE, "plan-couvre.py")
HEADER = "tour\titem\tsiege\tecran\tetat\tcommit\ttest\tnote\n"


class PlanCouvre(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = self.tmp.name
        self.write("docs/RETOURS.md", "# Retours\n\n- [x] 2026-10-22 · fait (phase 30)\n"
                   "- [ ] 2026-11-21 · le studio clignote au lancement\n  - détail du retour\n")
        self.write("app/src/test/X.kt", '@KnownDefect("T5-DEFI-ECOUTE", "a dot")\nfun x() {}\n')
        self.write("docs/audits/ultra/corrections.tsv", HEADER
                   + "tour-8\td-22-maracas\tA\t1\tpas pris\t\t\tvieux tour\n"
                   + "tour-9\tt9-L5b-F078\tA\t1\tpas pris\t\t\thors fichiers\n"
                   + "tour-9\tF035\tA\t1\tpas pris\t\t\tnon reproduit\n"
                   + "tour-9\tF040\tA\t1\ttenté\tabc\t\tpris\n")
        self.write("scripts/bench/outil.sh", "#!/bin/sh\n")
        self.write("docs/decisions/tour-10-l1.md", "- 2026-12-01 : on joue `scripts/bench/outil.sh` (raison).\n")
        self.good = ("# Plan du tour 10\n\n| R4 | M | le studio ne clignote plus |\n\n## 5. À faire constater\n"
                     "F078, F035 : un rejeu les ferme.\n\n## 6. Hors plan\n\n- T5-DEFI-ECOUTE : dort.\n")

    def tearDown(self):
        self.tmp.cleanup()

    def write(self, rel, text):
        path = os.path.join(self.root, rel)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w", encoding="utf-8") as f:
            f.write(text)

    def run_on(self, plan):
        self.write("docs/audits/ultra/PLAN-TOUR-10.md", plan)
        return subprocess.run([sys.executable, "-I", SCRIPT, "docs/audits/ultra/PLAN-TOUR-10.md", "--racine", self.root],
                              capture_output=True, text=True)

    def assertRefused(self, r, *words):
        self.assertEqual(r.returncode, 1, r.stdout + r.stderr)
        for w in words:
            self.assertIn(w, r.stdout)

    def test_a_complete_plan_passes(self):
        r = self.run_on(self.good)
        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        self.assertIn("le plan couvre", r.stdout)

    def test_an_open_retour_missing_from_the_plan_is_refused(self):
        r = self.run_on(self.good.replace("| R4 |", "| X1 |"))
        self.assertRefused(r, "retour non fait", "docs/RETOURS.md:4", "R4")

    def test_a_retour_named_by_its_line_or_a_range_is_covered(self):
        self.assertEqual(self.run_on(self.good.replace("| R4 |", "| `docs/RETOURS.md:4` |")).returncode, 0)
        self.assertEqual(self.run_on(self.good.replace("| R4 |", "| R2 à R9 |")).returncode, 0)

    def test_a_known_defect_missing_from_the_plan_is_refused(self):
        r = self.run_on(self.good.replace("T5-DEFI-ECOUTE", "autre"))
        self.assertRefused(r, "@KnownDefect", "T5-DEFI-ECOUTE", "app/src/test/X.kt")

    def test_a_pas_pris_of_the_last_tour_missing_from_the_plan_is_refused(self):
        r = self.run_on(self.good.replace("F078, ", ""))
        self.assertRefused(r, "« pas pris »", "F078")
        self.assertNotIn("maracas", r.stdout)  # only the last tour's

    def test_a_missing_script_cited_by_a_decision_of_the_tour_is_refused(self):
        self.write("docs/decisions/tour-10-l2.md", "- on lance `scripts/bench/jamais-ecrit.py`, puis rien.\n")
        self.write("docs/decisions/tour-9-l2.md", "- `scripts/bench/ancien.sh` (autre tour).\n")
        r = self.run_on(self.good)
        self.assertRefused(r, "scripts/bench/jamais-ecrit.py", "docs/decisions/tour-10-l2.md", "n'existe pas")
        self.assertNotIn("ancien.sh", r.stdout)

    def test_usage(self):
        r = subprocess.run([sys.executable, "-I", SCRIPT], capture_output=True, text=True)
        self.assertEqual(r.returncode, 2)


if __name__ == "__main__":
    unittest.main()
