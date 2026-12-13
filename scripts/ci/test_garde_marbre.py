#!/usr/bin/env python3
"""Fast test (Réglage 2, « garde du marbre ») of scripts/ci/garde-marbre.py. Seconds, offline, throwaway git repos.
    python3 -I scripts/ci/test_garde_marbre.py
Acceptance: a push that removes or changes a line of CLAUDE.md or docs/REGLES-CHEF.md without a line added to
docs/DECISIONS.md in the same push that quotes the old text (whole, or at least 30 characters of it) is refused;
a pure addition passes without DECISIONS."""
import os
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
GARDE = os.path.join(ROOT, "scripts", "ci", "garde-marbre.py")

RULE = "- Interdits permanents : dépôt public, jamais les chansons de Benjamin, aucun secret ni audio."
CHEF_RULE = "- Paquet : trois lots au plus sur une branche de paquet ; son lot banc s'ouvre aussitôt."


def git(repo, *args):
    subprocess.run(["git", "-C", repo, *args], check=True, capture_output=True, text=True)


def write(repo, path, text):
    full = os.path.join(repo, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        f.write(text)


class GardeMarbreTest(unittest.TestCase):
    def setUp(self):
        self.repo = tempfile.mkdtemp()
        git(self.repo, "init", "-q")
        git(self.repo, "config", "user.email", "t@t")
        git(self.repo, "config", "user.name", "t")
        write(self.repo, "CLAUDE.md", f"# Règles\n\n{RULE}\n- Une autre règle, assez longue pour compter.\n")
        write(self.repo, "docs/REGLES-CHEF.md", f"# Chef\n\n{CHEF_RULE}\n")
        write(self.repo, "docs/DECISIONS.md", "# Décisions\n\n- 2026-12-01 : une ancienne décision.\n")
        git(self.repo, "add", "CLAUDE.md", "docs/REGLES-CHEF.md", "docs/DECISIONS.md")
        git(self.repo, "commit", "-q", "-m", "base")
        self.base = self.head()

    def head(self):
        return subprocess.run(["git", "-C", self.repo, "rev-parse", "HEAD"], check=True, capture_output=True,
                              text=True).stdout.strip()

    def push(self, files):
        for path, text in files.items():
            write(self.repo, path, text)
        git(self.repo, "add", *files)
        git(self.repo, "commit", "-q", "-m", "push")
        p = subprocess.run([sys.executable, "-I", GARDE, "--base", self.base, "--head", self.head()],
                           cwd=self.repo, capture_output=True, text=True)
        return p.returncode, p.stdout + p.stderr

    def decisions(self, line):
        return {"docs/DECISIONS.md": f"# Décisions\n\n- 2026-12-01 : une ancienne décision.\n{line}\n"}

    def test_change_without_decisions_is_refused(self):
        code, out = self.push({"CLAUDE.md": f"# Règles\n\n{RULE.replace('aucun secret', 'peu de secrets')}\n"
                                            "- Une autre règle, assez longue pour compter.\n"})
        self.assertEqual(code, 1, out)
        self.assertIn("CLAUDE.md", out)

    def test_removal_without_decisions_is_refused(self):
        code, out = self.push({"docs/REGLES-CHEF.md": "# Chef\n\n"})
        self.assertEqual(code, 1, out)
        self.assertIn("REGLES-CHEF.md", out)

    def test_change_with_a_decision_quoting_the_old_text_passes(self):
        files = {"docs/REGLES-CHEF.md": "# Chef\n\n- Paquet : trois lots au plus ; relance automatique.\n"}
        files.update(self.decisions(f"- 2026-12-13 : Paquet réécrit ; ancien texte : « {CHEF_RULE[2:]} »."))
        code, out = self.push(files)
        self.assertEqual(code, 0, out)

    def test_a_decision_added_elsewhere_than_decisions_does_not_count(self):
        code, out = self.push({"docs/REGLES-CHEF.md": f"# Chef\n\nAncien texte : « {CHEF_RULE[2:]} » remplacé.\n"
                                                      "- Paquet : nouvelle règle.\n"})
        self.assertEqual(code, 1, out)

    def test_an_old_decision_line_does_not_count(self):
        write(self.repo, "docs/DECISIONS.md", f"# Décisions\n\n- 2026-12-01 : cite « {CHEF_RULE} ».\n")
        git(self.repo, "add", "docs/DECISIONS.md")
        git(self.repo, "commit", "-q", "-m", "older push")
        self.base = self.head()
        code, out = self.push({"docs/REGLES-CHEF.md": "# Chef\n\n- Paquet : nouvelle règle.\n"})
        self.assertEqual(code, 1, out)

    def test_pure_addition_passes(self):
        code, out = self.push({"CLAUDE.md": f"# Règles\n\n{RULE}\n- Une autre règle, assez longue pour compter.\n"
                                            "- 2026-12-13 : une règle neuve, ajoutée seule.\n"})
        self.assertEqual(code, 0, out)

    def test_partial_quote_of_30_characters_passes(self):
        quote = RULE[2:32]      # exactly 30 characters of the old line
        self.assertEqual(len(quote), 30)
        files = {"CLAUDE.md": "# Règles\n\n- Interdits permanents : dépôt public.\n"
                              "- Une autre règle, assez longue pour compter.\n"}
        files.update(self.decisions(f"- 2026-12-13 : interdits raccourcis (ancien :«{quote}…»)."))
        code, out = self.push(files)
        self.assertEqual(code, 0, out)

    def test_partial_quote_under_30_characters_is_refused(self):
        quote = RULE[2:31]      # 29 characters
        files = {"CLAUDE.md": "# Règles\n\n- Interdits permanents : dépôt public.\n"
                              "- Une autre règle, assez longue pour compter.\n"}
        files.update(self.decisions(f"- 2026-12-13 : interdits raccourcis (ancien :«{quote}…»)."))
        code, out = self.push(files)
        self.assertEqual(code, 1, out)

    def test_a_line_moved_word_for_word_to_the_other_file_passes(self):
        code, out = self.push({"CLAUDE.md": "# Règles\n\n- Une autre règle, assez longue pour compter.\n",
                               "docs/REGLES-CHEF.md": f"# Chef\n\n{CHEF_RULE}\n{RULE}\n"})
        self.assertEqual(code, 0, out)

    def test_blank_lines_do_not_count(self):
        code, out = self.push({"CLAUDE.md": f"# Règles\n{RULE}\n- Une autre règle, assez longue pour compter.\n"})
        self.assertEqual(code, 0, out)

    def test_a_removed_line_starting_with_two_dashes_is_refused(self):
        # Fresh review: « -- » content lines show as « --- » in the diff and were taken for a file header.
        self.push({"CLAUDE.md": f"# Règles\n\n{RULE}\n- Une autre règle, assez longue pour compter.\n-- Règle tiret.\n"})
        self.base = self.head()
        code, out = self.push({"CLAUDE.md": f"# Règles\n\n{RULE}\n- Une autre règle, assez longue pour compter.\n"})
        self.assertEqual(code, 1, out)


if __name__ == "__main__":
    unittest.main()
