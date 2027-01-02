#!/usr/bin/env python3
"""Tests for purge-orphans.py on a small checkout built in a temporary folder.

Run: python3 scripts/i18n/test_purge_orphans.py
"""
import importlib.util
import io
import json
import os
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout

HERE = os.path.dirname(os.path.abspath(__file__))
SCRIPT = os.path.join(HERE, "purge-orphans.py")


def load():
    spec = importlib.util.spec_from_file_location("purge_orphans", SCRIPT)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


class PurgeOrphansTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = self.tmp.name
        self.mod = load()
        i18n = os.path.join(self.root, "project-model/src/main/resources/i18n")
        write(
            os.path.join(self.root, "app/src/main/java/A.kt"),
            'val a = tr("Jouer")\n'
            'val b = trCount(n, "%d mesure", "%d mesures")\n'
            'val c = tr("Prix : 5 \\$")\n'
            'val d = tr("Dis \\"oui\\"")\n'
            'val e = tr("Acid\\u00A0303")\n',
        )
        self.en = os.path.join(i18n, "en/common.json")
        self.pl = os.path.join(i18n, "pl/plurals.json")
        write(self.en, json.dumps({
            "Jouer": "Play",
            "Prix : 5 $": "Price: 5 $",
            'Dis "oui"': 'Say "yes"',
            "Acid\u00a0303": "Acid 303",
            "Brillant %d": "Bright %d",
            "Charleston": "Charleston",
        }, ensure_ascii=False, indent=2) + "\n")
        write(self.pl, json.dumps({
            "%d mesures|few": "%d takty",
            "%d mesures|many": "%d taktów",
            "%d vieux|few": "%d stare",
        }, ensure_ascii=False, indent=2) + "\n")

        # Only the areas the app loads count (I18n.AREAS): a stray file such as mots_simples.json is not a catalog.
        write(
            os.path.join(self.root, "project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt"),
            'object I18n {\n    val AREAS = listOf(\n        "common", // the shared words\n        "plurals",\n    )\n}\n',
        )
        write(os.path.join(i18n, "en/mots_simples.json"), json.dumps({"Inconnu": "Unknown"}, indent=2) + "\n")

    def tearDown(self):
        self.tmp.cleanup()

    def run_main(self, *args):
        out, err = io.StringIO(), io.StringIO()
        with redirect_stdout(out), redirect_stderr(err):
            code = self.mod.main(["--root", self.root, *args])
        return code, out.getvalue()

    def test_check_lists_the_orphans_and_fails(self):
        code, out = self.run_main("--check")
        self.assertEqual(1, code)
        self.assertEqual(["en/common.json: Brillant %d", "pl/plurals.json: %d vieux|few"], out.splitlines())

    def test_check_changes_nothing(self):
        before = open(self.en, encoding="utf-8").read()
        self.run_main("--check")
        self.assertEqual(before, open(self.en, encoding="utf-8").read())

    def test_purge_removes_only_the_orphans(self):
        code, _ = self.run_main()
        self.assertEqual(0, code)
        en = json.load(open(self.en, encoding="utf-8"))
        self.assertEqual(["Jouer", "Prix : 5 $", 'Dis "oui"', "Acid\u00a0303", "Charleston"], list(en))
        self.assertEqual(["%d mesures|few", "%d mesures|many"], list(json.load(open(self.pl, encoding="utf-8"))))
        self.assertTrue(open(self.en, encoding="utf-8").read().endswith("}\n"))
        code, out = self.run_main("--check")
        self.assertEqual((0, ""), (code, out))

    def test_clean_catalog_passes(self):
        self.run_main()
        self.assertEqual(0, self.run_main("--check")[0])


if __name__ == "__main__":
    unittest.main()
