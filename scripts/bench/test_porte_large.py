#!/usr/bin/env python3
"""Tests of the wide gate (lot REP-BANC-PORTE-LARGE): a packet's gate played in pieces on several machines.

The gate and the pre-flight ran one after the other on one machine (84 min, 135 for three lots). Here porte-paquet.sh
--large merges the zones and pushes the packet's head; entree-paquet.sh --morceau plays one piece of the gate from that
sha, on any machine, and leaves a stamp on a branch eq/porte/<packet>/<piece>; entree-paquet.sh --large lets the packet
go on to its CI only when every expected piece is green on the same code. One class of tests per sentence of the lot.

The machines are clones of a bare toy origin; the gate, the portal, the entry and the stamps are the real scripts, the
self-test, the replays, Gradle and GitHub are stand-ins. No Gradle:  python3 -I scripts/bench/test_porte_large.py
(scripts/bench/test_entree_paquet.py, on the CI's quick list, plays this file too.)
"""
import importlib.util
import json
import os
import re
import shutil
import stat
import subprocess
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))


def load(name):
    spec = importlib.util.spec_from_file_location(name, os.path.join(HERE, name + ".py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


tpp = load("test_porte_paquet")
git, write, ENV = tpp.git, tpp.write, tpp.ENV
for k in ("PS_ENTREE_PREVOL", "GRADLE_ARGS", "PS_SKIP_SELFTEST", "PS_PAQUET_RACINE", "PS_PAQUET_GH", "PS_JUGE_BOOST"):
    ENV.pop(k, None)
GATE, ENTRY = "scripts/bench/porte-paquet.sh", "scripts/bench/entree-paquet.sh"
PACKET = "eq/paquet-jouet"
IDS = [f"r{i:02d}-cas" for i in range(1, 9)]  # with the toy's t1-clavier: nine replays, two batches
CARD = "docs/audits/ultra/portes/paquet-jouet.txt"

# The self-test's stand-in leaves what the real one leaves: a summary that names the code, and a stamp that seals it.
SELFTEST = r"""#!/usr/bin/env bash
echo "selftest" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_SELFTEST_RED:-}" ] || exit 1
code="$(scripts/bench/tampon.sh code)"
printf '1 verts, 0 rouges, 0 en quarantaine, 0 sautés\ncode testé : %s\n' "$code" > "$1/selftest-resume.txt"
{ git rev-parse HEAD; echo x; echo "lot: $1"; echo "sieges: x"; echo "resume: $(sha256sum < "$1/selftest-resume.txt" | cut -d' ' -f1)"
  echo "junit: x"; echo "code: $code"; } > "$1/selftest.ok"
echo "chantier : 0 écarts" > "$1/selftest-chantier.txt"
"""
REJEUX = r"""#!/usr/bin/env bash
echo "rejeux $*" >> "$PS_TOY_CALLS"
ids=("$@"); [ $# -gt 0 ] || mapfile -t ids < <(ls docs/audits/ultra/rejeux | grep -v '^_')
lot="$(mktemp -d)"
scripts/bench/selftest.sh "$lot" || { echo "selftest rouge : rejeux non joués"; exit 1; }
[ -z "${PS_REJEUX_SELFTEST:-}" ] || cp "$lot"/selftest* "$PS_REJEUX_SELFTEST"/
rc=0
for id in "${ids[@]}"; do
  if [ "$id" = "${PS_TOY_REJEU_MUET:-}" ]; then continue; fi
  if [ "$id" = "${PS_TOY_REJEU_RED:-}" ]; then echo "$id : oracle non tenu"; rc=1; else echo "$id : oracle tenu"; fi
done
exit "$rc"
"""
GRADLE = r"""#!/usr/bin/env bash
echo "gradle $*" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_GRADLE_ARGS_SEEN:-}" ] || echo "args=${GRADLE_ARGS:-}" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_GRADLE_EDITS:-}" ] || echo "x" >> app/src/test/java/com/toy/FooTest.kt
[ -z "${PS_TOY_GRADLE_RED:-}" ] || { echo "FooTest > works FAILED"; exit 1; }
"""


def said(name, red):
    return f'#!/usr/bin/env bash\n[ "${{1:-}}" != --list ] || {{ echo GuardTest; exit 0; }}\necho "{name}" >> "$PS_TOY_CALLS"\n[ -z "${{{red}:-}}" ] || {{ echo "ROUGE {name}"; exit 1; }}\n'


class Wide(unittest.TestCase):
    """Three zones on a bare origin; the chief's workshop is self.shop."""
    zones = ("a", "b", "c")

    def setUp(self):
        self.d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.d, ignore_errors=True)
        self.shop = tpp.toy(self.d, "chef", zones=self.zones)
        bench = os.path.join(self.shop, "scripts", "bench")
        for f in ("tampon.sh", "entree-paquet.sh"):
            shutil.copy(os.path.join(HERE, f), os.path.join(bench, f))
        os.makedirs(os.path.join(self.shop, "scripts", "ci"))
        shutil.copy(os.path.join(HERE, "..", "ci", "etendue.py"), os.path.join(self.shop, "scripts", "ci", "etendue.py"))
        for name, text in (("selftest.sh", SELFTEST), ("rejeu-defauts.sh", REJEUX), ("gradle-file.sh", GRADLE),
                           ("garde-transverse.sh", said("garde", "PS_TOY_GARDE_RED")),
                           ("../ci/controles-rapides.sh", said("controles", "PS_TOY_CONTROLES_RED")),
                           ("ci-attente.sh", '#!/usr/bin/env bash\necho "CI 500 verte"\n')):
            write(os.path.normpath(os.path.join(bench, name)), text, 0o755)
        write(os.path.join(bench, "garde-classes.txt"), "# classes\n*.OneTest\n*.TwoTest\n")
        for i in IDS:
            write(os.path.join(self.shop, "docs", "audits", "ultra", "rejeux", i, "start.txt"), "lang=fr\n")
        write(os.path.join(self.shop, "docs", "audits", "ultra", "rejeux", "_echecs", "x", "start.txt"), "x\n")
        write(os.path.join(self.shop, "docs", "LU.md"), "read by OneTest\n")
        write(os.path.join(self.shop, "app/src/test/java/com/toy/OneTest.kt"),
              'package com.toy\n\nclass OneTest {\n    val f = "../docs/LU.md"\n}\n')
        git(self.shop, "add", "-A")
        git(self.shop, "commit", "-q", "-m", "toy: the wide gate's stand-ins")
        self.origin = os.path.join(self.d, "origin.git")
        subprocess.run(["git", "init", "-q", "--bare", "-b", "fx-int", self.origin], check=True, env=ENV)
        git(self.shop, "remote", "add", "origin", self.origin)
        git(self.shop, "push", "-q", "origin", "fx-int", *(f"eq/tour-9-{z}" for z in self.zones))
        self.base = self.sha(self.shop)
        self.gh_dir = os.path.join(self.d, "gh")
        gh = os.path.join(self.gh_dir, "gh")
        write(gh, load("test_entree_paquet").STATE_GH)
        os.chmod(gh, os.stat(gh).st_mode | stat.S_IXUSR)
        self.env = {"PS_INTEGRATION": "fx-int", "PS_PAQUET_GH": gh, "FAKE_GH_DIR": self.gh_dir, "FAKE_GH_REPO": self.shop,
                    "PS_CI_ATTENTE_PAUSE": "0", "PS_PAQUET_DATE": "2026-11-13"}

    # -- helpers --------------------------------------------------------------------------------------------------------
    def sha(self, root, rev="HEAD"):
        return git(root, "rev-parse", rev).strip()

    def there(self, ref):
        return git(self.shop, "ls-remote", self.origin, "refs/heads/" + ref).split("\t")[0]

    def do(self, root, script, *args, **env):
        return tpp.run(root, script, *args, **dict(self.env, **env))

    def gate(self, *args, **env):
        return self.do(self.shop, GATE, "--large", PACKET, "tour-9", *(args or self.zones), **env)

    def opened(self, *args):
        code, out, _ = self.gate(*args)
        self.assertEqual(code, 0, out)
        return self.there(PACKET)

    def assertRefused(self, result, *words, code=2):
        got, out, called = result
        self.assertEqual(got, code, out)
        self.assertIn("REFUSÉ", out)
        for w in words:
            self.assertIn(w, out)
        return out


class Sentence1(Wide):
    """After the merges the packet's head is pushed on its eq/… branch; each piece plays alone from that sha."""

    def test_the_merges_and_the_card_are_pushed_and_nothing_is_played(self):
        code, out, called = self.gate("a", "b", "c", "--", "*FooTest")
        self.assertEqual(code, 0, out)
        head = self.there(PACKET)
        self.assertEqual(head, self.sha(self.shop))
        subjects = git(self.shop, "log", "--first-parent", "--format=%s", f"{self.base}..HEAD").splitlines()
        self.assertEqual([s for s in subjects if s.startswith("Merge team")],
                         [f"Merge team {z} of tour-9 (audit ultra)" for z in "cba"])
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.assertIn(f"paquet: {PACKET}\n", card)
        for z in "abc":
            merge = git(self.shop, "log", "--format=%H", "--grep", f"^Merge team {z} of", "HEAD").strip()
            self.assertIn(f"zone: tour-9 {z} {merge}\n", card)
            self.assertIn(f"filtre: tour-9 {z} *FooTest\n", card)
        self.assertNotIn("selftest", called)
        self.assertNotIn("gradle", called)
        self.assertIn(f"--morceaux {PACKET}", out)

    def test_a_packet_name_that_is_not_a_packet_branch_is_refused_before_any_merge(self):
        for name in ("fx-int", "main", "eq/tour-9-a", "eq/rep-banc", "eq/paquet-x/y"):
            self.assertRefused(self.do(self.shop, GATE, "--large", name, "tour-9", "a"), "eq/paquet-")
        self.assertEqual(self.sha(self.shop), self.base)

    def test_a_packet_branch_that_went_on_elsewhere_is_refused_before_any_merge(self):
        git(self.shop, "checkout", "-q", "-b", "other")
        write(os.path.join(self.shop, "docs", "x.md"), "x\n")
        git(self.shop, "add", "docs/x.md")
        git(self.shop, "commit", "-q", "-m", "docs: elsewhere")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        git(self.shop, "checkout", "-q", "fx-int")
        before = self.there(PACKET)
        self.assertRefused(self.gate(), PACKET)
        self.assertEqual((self.sha(self.shop), self.there(PACKET)), (self.base, before))

    def test_a_merge_that_fails_brings_everything_back_and_pushes_nothing(self):
        git(self.shop, "checkout", "-q", "eq/tour-9-b")
        write(os.path.join(self.shop, "zones", "a.txt"), "the other a\n")
        git(self.shop, "add", "zones/a.txt")
        git(self.shop, "commit", "-q", "-m", "team b again")
        done = self.sha(self.shop)
        write(os.path.join(self.shop, "docs/audits/ultra/tour-9-b-relecture.md"), f"Relu : {done}\n\nVerdict : 0 bloquant, 0 grave\n")
        git(self.shop, "commit", "-q", "-am", "review b")
        git(self.shop, "checkout", "-q", "fx-int")
        code, out, called = self.gate()
        self.assertNotEqual(code, 0, out)
        self.assertIn("REFUSÉ", out)
        self.assertEqual((self.sha(self.shop), self.there(PACKET)), (self.base, ""))
        self.assertNotIn("selftest", called)

    def test_a_second_batch_goes_on_the_same_card_and_a_zone_never_enters_twice(self):
        self.opened("a", "b")
        self.assertRefused(self.gate("b"), "zone b")
        self.opened("c")
        self.assertEqual(re.findall(r"^zone: tour-9 (\w)", git(self.shop, "show", f"HEAD:{CARD}"), re.M), ["a", "b", "c"])

    def test_the_time_limit_of_one_machine_does_not_stop_the_wide_gate(self):
        code, out, _ = self.gate(PS_PAQUET_LIMITE_MIN="10")
        self.assertEqual(code, 0, out)


class Sentence7(Wide):
    """Neither merge nor push on the integration."""

    def test_the_wide_gate_never_moves_the_integration(self):
        self.opened()
        self.assertEqual(self.there("fx-int"), self.base)


if __name__ == "__main__":
    unittest.main()
