#!/usr/bin/env python3
"""Fast test (tour 11, VERD-MAJ) of the judge's rule on closed « banc » lines (scripts/bench/verifie-chantier.py,
closure_gaps). Seconds.
    python3 -I scripts/bench/test_verdicts_fermes.py
A « banc » verdict seen working on a device (a dated ✅ trial of the owner, or « OK téléphone … <date> ») is closed:
etat « fermé ». « fermé » is only for such a line. The real verdicts.tsv has no such line left open."""
import importlib.util
import os
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))


def judge():
    spec = importlib.util.spec_from_file_location("verifie_chantier", os.path.join(HERE, "verifie-chantier.py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


J = judge()
TRIALS = [("tel-09", "✅", "téléphone", "2026-11-08"), ("tel-02", "❌", "téléphone", "2026-11-08")]


def line(item, verdict, etat, telephone="-", note="-"):
    return {"item": item, "verdict": verdict, "etat": etat, "telephone": telephone, "note": note}


class ClosureTest(unittest.TestCase):
    def test_a_bench_line_seen_working_and_still_open_is_a_gap(self):
        v = line("X1", "banc", "ouvert", "recette tel-09", "RECETTE tel-09 ✅ téléphone 2026-11-08 : tout joue")
        gaps = J.closure_gaps([v], TRIALS)
        self.assertEqual(len(gaps), 1, gaps)
        self.assertIn("X1", gaps[0])
        self.assertIn("fermé", gaps[0])

    def test_ok_on_the_phone_with_a_date_counts(self):
        v = line("X2", "banc", "ouvert", "OK téléphone : compteur qui avance (essai 2, vidéos du 2026-11-06)")
        self.assertEqual(len(J.closure_gaps([v], TRIALS)), 1)
        self.assertEqual(J.closure_gaps([dict(v, etat="fermé")], TRIALS), [])

    def test_a_closed_bench_line_seen_working_passes(self):
        v = line("X3", "banc", "fermé", "recette tel-09", "RECETTE tel-09 ✅ téléphone 2026-11-08 : tout joue")
        self.assertEqual(J.closure_gaps([v], TRIALS), [])

    def test_closed_without_a_trial_or_on_an_app_line_is_a_gap(self):
        self.assertIn("X4", J.closure_gaps([line("X4", "banc", "fermé")], TRIALS)[0])
        app = line("X5", "appli", "fermé", "recette tel-09", "RECETTE tel-09 ✅ téléphone 2026-11-08")
        self.assertIn("X5", J.closure_gaps([app], TRIALS)[0])

    def test_a_failed_trial_or_an_untied_claim_does_not_close(self):
        failed = line("X6", "banc", "ouvert", "recette tel-02", "RECETTE tel-02 ❌ téléphone 2026-11-08")
        untied = line("X7", "banc", "ouvert", "recette tel-09", "RECETTE tel-09 ✅ tablette 2026-11-08")
        self.assertEqual(J.closure_gaps([failed, untied], TRIALS), [])

    def test_the_real_verdicts_have_no_bench_line_left_open(self):
        rows = J.read_tsv(os.path.join(ROOT, "docs", "audits", "ultra", "verdicts.tsv"))
        self.assertEqual(J.closure_gaps(rows, J.owner_trials(ROOT)), [])
        closed = {r["item"] for r in rows if r.get("etat") == "fermé"}
        for item in ("T4-16", "T5-Dc-4", "T5-Fb-73", "T5-Ac-61", "T5-Db-16", "T5-Fa-5", "T5-Cc-41b", "T5-Ab-14"):
            self.assertIn(item, closed)


if __name__ == "__main__":
    unittest.main()
