"""Lot REP-BANC-FUSION, FICHES-PARTAGE: docs/audits/ultra/prep-reparations/verifie-fiches.py lets two lots share a hot
file when docs/audits/ultra/PLAN-REPARATIONS.md names both for it, and refuses a sharing nobody wrote.

    python3 -I scripts/bench/test_verifie_fiches.py      (toy cards and a toy plan, a second)
"""
import importlib.util
import os
import subprocess
import tempfile
import unittest

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
TOOL = os.path.join(ROOT, "docs/audits/ultra/prep-reparations/verifie-fiches.py")
APP = "app/src/main/java/com/pocketstudio/app/"
ROOT_KT, SPACES_KT, TOP_KT = APP + "ui/AppRoot.kt", APP + "ui/AppSpaces.kt", APP + "ui/TopBar.kt"
# The plan's own words (2026-12), shortened.
PLAN = """# Plan
Un seul propriétaire pour chaque fichier que tout le monde touche : `RhythmViewModel.kt` = REP-RVM ; `AppRoot.kt` et \
`AppSpaces.kt` = REP-APPROOT ; `TopBar.kt` = REP-BARRES ; `Spaces.kt` : aucun lot n'en a besoin, il reste libre. Ajout \
du tour 17, seule faute admise de `verifie-fiches.py`, toujours dans des vagues différentes : `RhythmViewModel.kt` = puis \
T17-PRISES (2) ; `AppRoot.kt` = T17-REPRISE (1), APPROOT (3), T17-RETOUR (4) ; `AppSpaces.kt` = APPROOT (3), T17-RETOUR \
(4). `scripts/ci/shards.py` : REP-BANC-SIEGES, puis REP-TUTO-3.

Autre ligne : `TopBar.kt` = REP-T17-RETOUR, dans une phrase qui n'admet rien.
"""


class Sharing(unittest.TestCase):
    def setUp(self):
        spec = importlib.util.spec_from_file_location("verifie_fiches", TOOL)
        self.tool = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(self.tool)
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.cards = os.path.join(tmp.name, "lots")
        os.makedirs(self.cards)
        self.tool.PLAN = os.path.join(tmp.name, "plan.md")
        with open(self.tool.PLAN, "w", encoding="utf-8") as f:
            f.write(PLAN)

    def card(self, name, wave, *paths, forbidden="## Interdits\nle reste\n"):
        listed = ", ".join(f"`{p}`" for p in paths)
        with open(os.path.join(self.cards, f"{name}.md"), "w", encoding="utf-8") as f:
            f.write(f"# {name}\nVague {wave}\n\n## Fichiers permis\n{listed}.{forbidden if forbidden[0] == ' ' else chr(10) + forbidden}"
                    f"\n## Preuves\nFin : « fichiers: … »\n`scripts/bench/pre-vol.sh rep {name[4:].lower()}`\n")

    def faults(self):
        return self.tool.check(self.cards, plan=False)[2]

    def test_a_sharing_the_plan_writes_passes(self):
        self.card("REP-T17-REPRISE", 1, ROOT_KT)
        self.card("REP-APPROOT", 3, ROOT_KT, SPACES_KT)
        self.card("REP-T17-RETOUR", 4, ROOT_KT, SPACES_KT)
        self.assertEqual(self.faults(), [])

    def test_a_sharing_nobody_wrote_fails_and_names_the_lot(self):
        self.card("REP-APPROOT", 3, ROOT_KT, SPACES_KT)
        self.card("REP-T17-RETOUR", 4, ROOT_KT)
        self.card("REP-T17-REPRISE", 1, SPACES_KT)      # written for AppRoot.kt, not for AppSpaces.kt
        self.card("REP-MIX", 5, ROOT_KT)
        faults = self.faults()
        self.assertEqual(len(faults), 2, faults)
        self.assertIn("app/ui/AppRoot.kt", faults[0])
        self.assertIn("REP-MIX", faults[0].split("non écrit")[1])
        self.assertIn("REP-T17-REPRISE", faults[1].split("non écrit")[1])

    def test_only_the_paragraph_of_the_owners_admits(self):
        self.card("REP-BARRES", 2, TOP_KT)
        self.card("REP-T17-RETOUR", 4, TOP_KT)
        self.assertEqual(len(self.faults()), 1, self.faults())

    def test_a_written_sharing_in_one_wave_or_in_another_wave_than_written_fails(self):
        self.card("REP-APPROOT", 3, ROOT_KT)
        self.card("REP-T17-RETOUR", 3, ROOT_KT)
        faults = "\n".join(self.faults())
        self.assertIn(f"vague 3 : {ROOT_KT} dans REP-APPROOT et REP-T17-RETOUR", faults)
        self.assertIn("REP-T17-RETOUR écrit en vague 4, sa fiche dit 3", faults)

    def test_files_forbidden_in_the_same_paragraph_are_not_the_lots(self):
        self.card("REP-APPROOT", 3, ROOT_KT)
        self.card("REP-BANC-X", 0, "scripts/ci/shards.py", forbidden=" Interdits : `app/src/main/**`, `ci.yml`.\n")
        self.assertEqual(self.faults(), [])

    def test_a_plan_without_the_paragraph_admits_nothing(self):
        with open(self.tool.PLAN, "w", encoding="utf-8") as f:
            f.write("# Plan\n")
        self.card("REP-APPROOT", 3, ROOT_KT)
        self.card("REP-T17-RETOUR", 4, ROOT_KT)
        self.assertEqual(len(self.faults()), 1)

    # FICHES-TROU (lot « rep-banc-restes-2 »): a card's file that git no longer has.
    def toy(self):
        root = os.path.join(os.path.dirname(self.cards), "repo")
        os.makedirs(os.path.join(root, "app"))
        self.tool.ROOT = root
        env = {**os.environ, **{f"GIT_{who}_{what}": "essai@localhost" for who in ("AUTHOR", "COMMITTER") for what in ("NAME", "EMAIL")}}
        git = lambda *a: subprocess.run(["git", "-C", root, *a], check=True, capture_output=True, text=True, env=env).stdout.strip()
        git("init", "-q")
        for name in ("Kept", "Gone", "Old"):
            with open(os.path.join(root, f"app/{name}.kt"), "w", encoding="utf-8") as f:
                f.write(f"class {name}\n" * 20)
        git("add", "app")
        git("commit", "-qm", "start")
        return root, git

    def test_a_deleted_file_is_said_with_the_commit_even_when_a_copy_lies_on_the_disk(self):
        root, git = self.toy()
        git("rm", "-q", "--cached", "app/Gone.kt")
        git("commit", "-qm", "gone")
        self.card("REP-MIX", 1, "app/Kept.kt", "app/Gone.kt")
        self.assertEqual(self.faults(), [f"REP-MIX : fichier supprimé par {git('rev-parse', '--short', 'HEAD')} app/Gone.kt"])

    def test_a_renamed_file_is_said_with_its_new_name(self):
        root, git = self.toy()
        git("mv", "app/Old.kt", "app/New.kt")
        git("commit", "-qm", "renamed")
        git("mv", "app/New.kt", "app/Newer.kt")
        git("commit", "-qm", "renamed again")
        self.card("REP-MIX", 1, "app/Old.kt")
        faults = self.faults()
        self.assertEqual(len(faults), 1, faults)
        self.assertIn("app/Old.kt", faults[0])
        self.assertIn("renommé en app/Newer.kt", faults[0])

    def test_a_file_git_never_had_and_a_folder_keep_their_verdicts(self):
        self.toy()
        self.card("REP-MIX", 1, "app/Never.kt", "app/")
        self.assertEqual(self.faults(), ["REP-MIX : fichier introuvable app/Never.kt"])

    def test_a_card_without_the_heading_of_its_files_is_a_fault_not_a_crash(self):
        self.card("REP-MIX", 1, "scripts/ci/shards.py")
        with open(os.path.join(self.cards, "REP-NEUVE.md"), "w", encoding="utf-8") as f:
            f.write("# REP-NEUVE\n\nSans sa liste.\n")
        self.assertIn("REP-NEUVE : pas de titre « ## Fichiers permis »", self.faults())


if __name__ == "__main__":
    unittest.main()
