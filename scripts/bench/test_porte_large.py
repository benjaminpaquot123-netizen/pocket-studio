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
import hashlib
import json
import os
import re
import shutil
import stat
import subprocess
import tempfile
import time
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
IDS = [f"r{i:02d}-cas" for i in range(1, 19)]  # with the toy's t1-clavier: nineteen replays, two batches
CARD = "docs/audits/ultra/portes/paquet-jouet.txt"

# The self-test's stand-in leaves what the real one leaves: a summary that names the code, and a stamp that seals it.
SELFTEST = r"""#!/usr/bin/env bash
echo "selftest" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_SELFTEST_RED:-}" ] || { printf '3 verts, 1 rouges, 0 en quarantaine, 0 sautés\nrouge : ToyTest#works : full disk\n' > "$1/selftest-resume.txt"
  for i in $(seq 30); do echo "vert : ToyTest#n$i"; done >> "$1/selftest-resume.txt"; exit 1; }
code="$(scripts/bench/tampon.sh code)"
mkdir -p "$1/junit"
printf '<testsuite><testcase classname="com.toy.ToyTest" name="works"/></testsuite>\n' > "$1/junit/TEST-Toy.xml"
python3 -I scripts/bench/selftest-verdict.py "$1/junit" scripts/bench/selftest-quarantaine.txt "$1/selftest-resume.txt" > /dev/null
printf 'code testé : %s\n' "$code" >> "$1/selftest-resume.txt"
{ git rev-parse HEAD; echo x; echo "lot: $1"; echo "sieges: x"; echo "resume: $(sha256sum < "$1/selftest-resume.txt" | cut -d' ' -f1)"
  echo "junit: $(cd "$1/junit" && { echo ./TEST-Toy.xml; cat TEST-Toy.xml; } | sha256sum | cut -d' ' -f1)"; echo "code: $code"
} > "$1/selftest.ok"
echo "chantier : 0 écarts" > "$1/selftest-chantier.txt"
"""
REJEUX = r"""#!/usr/bin/env bash
echo "rejeux $*" >> "$PS_TOY_CALLS"
ids=("$@"); [ $# -gt 0 ] || mapfile -t ids < <(ls docs/audits/ultra/rejeux | grep -v '^_')
lot="$(mktemp -d)"
scripts/bench/selftest.sh "$lot" || { echo "selftest rouge : rejeux non joués"; cat "$lot/selftest-resume.txt"; exit 1; }
[ -z "${PS_REJEUX_SELFTEST:-}" ] || cp -r "$lot"/selftest* "$lot/junit" "$PS_REJEUX_SELFTEST"/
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
[ -z "${PS_TOY_GRADLE_FRESH_SEEN:-}" ] || echo "opts=${GRADLE_OPTS:-} old=$(ls app/build/test-results 2> /dev/null)" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_GRADLE_EDITS:-}" ] || echo "x" >> app/src/test/java/com/toy/FooTest.kt
[ -z "${PS_TOY_DOC_EDITS:-}" ] || echo "other words" > docs/LU.md
[ -z "${PS_TOY_GRADLE_RED:-}" ] || { echo "FooTest > works FAILED"; exit 1; }
"""

# The registry's stand-in: asks the piece to stop while the portal writes zone b's traces (PS_TOY_STOP).
# (PS_TOY_STOP: « 1 » or a signal's name. Played as the origin's post-receive hook too, for a stop just after the push.)
STOPS = """import os, signal, sys, time
pushed = os.path.basename(sys.argv[0]) == "post-receive"
if not pushed: # the portal's own call
  with open("docs/audits/registre-echecs.tsv", "a") as f:
      f.write("d\\t" + "\\t".join(sys.argv[2:]) + "\\n")
how = os.environ.get("PS_TOY_STOP", "").replace("PUSH-", "") if os.environ.get("PS_TOY_STOP", "").startswith("PUSH-") == pushed else ""
if how and (pushed or sys.argv[2].endswith("-b")):
    p = os.getppid()
    while p > 1:
        with open(f"/proc/{p}/cmdline", "rb") as f:
            args = f.read().split(b"\\0")
        if args[1:3] == [b"-I", b"-"] and b"--morceau" in args:
            os.kill(p, signal.SIGTERM if how == "1" else getattr(signal, "SIG" + how))
            time.sleep(3)
            break
        with open(f"/proc/{p}/stat") as f:
            p = int(f.read().rsplit(")", 1)[1].split()[1])
"""

def folders():
    """The working folder of every process that can be read."""
    for p in os.listdir("/proc"):
        try:
            yield os.readlink(f"/proc/{p}/cwd")
        except OSError:
            pass


# The judge's stand-in reads the summary as the real one does (« unsealed »), and says whether the boost reaches it.
JUDGE = """

if __name__ == "__main__":
    import subprocess, sys
    moved = os.environ.get("PS_TOY_MOVE")  # (a team commits on this zone's branch while the traces run)
    if moved and not os.path.exists(os.environ["PS_TOY_CALLS"] + ".new"):
        made = subprocess.run(["git", "commit-tree", moved + "^{tree}", "-p", moved, "-m", "team works"], capture_output=True, text=True, check=True).stdout.strip()
        subprocess.run(["git", "update-ref", "refs/heads/" + moved, made], check=True)
        with open(os.environ["PS_TOY_CALLS"] + ".new", "w") as f:
            f.write(made)
    with open(os.environ["PS_TOY_CALLS"], "a") as f:
        f.write(f"juge boost={os.environ.get('PS_JUGE_BOOST', '')}\\n")
    why = unsealed(".", sys.argv[sys.argv.index("--resume") + 1]) if "--resume" in sys.argv else None
    if why:
        print(f"résumé refusé : {why}")
    gaps = merge_trace_gaps(".")
    for g in gaps:
        print(g)
    print(f"chantier : {len(gaps)} écarts")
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
        for f in ("tampon.sh", "entree-paquet.sh", "selftest-attendus.py", "selftest-verdict.py", "selftest-quarantaine.txt",
                  "selftest-sauts-connus.txt"):
            shutil.copy(os.path.join(HERE, f), os.path.join(bench, f))
        with open(os.path.join(HERE, "verifie-chantier.py"), encoding="utf-8") as f:
            write(os.path.join(bench, "verifie-chantier.py"), f.read().split('\nif __name__ == "__main__":', 1)[0] + JUDGE)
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

    def pieces(self, root=None):
        code, out, _ = self.do(root or self.shop, ENTRY, "--morceaux", PACKET)
        self.assertEqual(code, 0, out)
        return re.findall(r"--morceau (\S+) " + re.escape(PACKET) + "$", out, re.M)

    def machine(self, name):
        """Another machine: a clone of the packet's branch alone."""
        root = os.path.join(self.d, name)
        subprocess.run(["git", "clone", "-q", "--single-branch", "--branch", PACKET, self.origin, root], check=True, env=ENV)
        return root

    def follow(self, root):
        git(root, "fetch", "-q", "origin", f"+refs/heads/{PACKET}:refs/remotes/origin/{PACKET}")
        git(root, "reset", "-q", "--hard", f"origin/{PACKET}")

    def play(self, piece, root=None, **env):
        return self.do(root or self.shop, ENTRY, "--morceau", piece, PACKET, **env)

    def played(self, *pieces, root=None, **env):
        for p in pieces:
            code, out, _ = self.play(p, root, **env)
            self.assertEqual(code, 0, p + "\n" + out)

    ALL = ("rejeux-1", "rejeux-2", "filtres", "traces", "prevol-garde", "prevol-modele", "prevol-classes", "prevol-controles")

    def whole(self):
        """A packet whose every piece is green, on one workshop."""
        self.opened("a", "b", "c", "--", "*FooTest")
        self.played(*self.ALL)
        return self.there(PACKET)

    def stamp_ref(self, piece, packet="paquet-jouet"):
        return f"eq/porte/{packet}/{piece}"

    def stamp(self, piece):
        """{file: text} of a stamp, read on origin."""
        ref = "refs/heads/" + self.stamp_ref(piece)
        names = git(self.origin, "ls-tree", "--name-only", ref).split()
        return {n: subprocess.run(["git", "-C", self.origin, "cat-file", "blob", f"{ref}:{n}"], capture_output=True, check=True,
                                  env=ENV).stdout.decode("utf-8", "surrogateescape") for n in names}

    def forge(self, piece, change, tete=None):
        """The stamp of a piece with its proofs changed by [change] (a dict of the files), sealed again by hand."""
        files = self.stamp(piece)
        change(files)
        text = files.pop("tampon.txt")
        if tete:
            text = re.sub(r"(?m)^tete: .*$", "tete: " + tete, text)
        lines = [x for x in text.splitlines() if not x.startswith(("fichier: ", "date: ", "sceau: "))]
        lines += [f"fichier: {n} {hashlib.sha256(t.encode('utf-8', 'surrogateescape')).hexdigest()}" for n, t in sorted(files.items())] + ["date: x"]
        body = "\n".join(lines) + "\n"
        self.restamp(piece, dict(files, **{"tampon.txt": body + "sceau: " + hashlib.sha256(body.encode()).hexdigest() + "\n"}))

    def submodule(self):
        """A submodule on the integration, not fetched here: (its repository, its commit)."""
        sub = os.path.join(self.d, "sub")
        subprocess.run(["git", "init", "-q", sub], check=True, env=ENV)
        git(sub, "commit", "-q", "--allow-empty", "-m", "one")
        sha = self.sha(sub)
        git(self.shop, "update-index", "--add", "--cacheinfo", f"160000,{sha},third")
        os.makedirs(os.path.join(self.shop, "third"), exist_ok=True)
        return sub, sha

    def to_integration(self, subject):
        git(self.shop, "commit", "-q", "-m", subject)
        git(self.shop, "push", "-q", "origin", "HEAD:fx-int")
        self.base = self.sha(self.shop)

    def restamp(self, piece, files, onto=None):
        """Puts these files as the stamp of a piece, by hand (a copy, a forgery)."""
        rows = ""
        for n, text in files.items():
            blob = subprocess.run(["git", "-C", self.origin, "hash-object", "-w", "--stdin"], input=text.encode("utf-8", "surrogateescape"),
                                  capture_output=True, check=True, env=ENV).stdout.decode().strip()
            rows += f"100644 blob {blob}\t{n}\n"
        tree = subprocess.run(["git", "-C", self.origin, "mktree"], input=rows, text=True, capture_output=True, check=True, env=ENV).stdout.strip()
        commit = git(self.origin, "commit-tree", tree, "-m", "by hand").strip()
        git(self.origin, "update-ref", "refs/heads/" + (onto or self.stamp_ref(piece)), commit)

    def push_docs(self, path, text="x\n"):
        write(os.path.join(self.shop, path), text)
        git(self.shop, "add", path)
        git(self.shop, "commit", "-q", "-m", "change " + path)
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")

    def enter(self, *args, **env):
        self.ci()
        return self.do(self.shop, ENTRY, *(args or ("--large",)), PACKET, **env)

    def ci(self):
        """GitHub's stand-in: the packet's CI is green, the base has its proof."""
        base, head = self.there("fx-int"), self.there(PACKET)
        run = {"event": "workflow_dispatch", "attempt": 1, "polls": 0, "plan": ["success"]}
        write(os.path.join(self.gh_dir, "etat.json"), json.dumps(
            {"heads": {PACKET: head, "fx-int": base}, "plan": ["success"], "polls": 0, "nights": [],
             "runs": [dict(run, id=400, run_number=400, head_sha=base), dict(run, id=500, run_number=500, head_sha=head)]}))

    def assertRefused(self, result, *words, code=2):
        got, out, called = result
        self.assertEqual(got, code, out)
        self.assertIn("REFUSÉ", out)
        refusal = out[out.index("REFUSÉ"):]  # never the lines before it: they name the green pieces too
        for w in words:
            self.assertIn(w, refusal)
        return refusal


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


class Sentence2(Wide):
    """Each piece leaves a stamp that names the packet, the piece, the code played and its verdict, on an eq/… branch."""

    def test_a_piece_plays_alone_on_another_machine_and_its_stamp_reaches_origin(self):
        head = self.opened("a", "b", "c", "--", "*FooTest")
        other = self.machine("m2")
        code, out, called = self.play("filtres", other)
        self.assertEqual(code, 0, out)
        self.assertEqual(called, "gradle :app:testDebugUnitTest --tests *FooTest --tests FooTest\n")  # FooTest: the class a team touched, added by the portal
        stamp = self.stamp("filtres")
        code_tree = subprocess.run(["bash", "scripts/bench/tampon.sh", "code"], cwd=other, capture_output=True, text=True, env=ENV).stdout.strip()
        for line in (f"paquet: {PACKET}", "morceau: filtres", f"tete: {head}", f"code: {code_tree}", "verdict: vert"):
            self.assertIn(line + "\n", stamp["tampon.txt"])
        self.assertIn("--tests '*FooTest'", stamp["joue.txt"])
        self.assertRegex(stamp["joue.txt"], r"(?m)^duree: \d+ s$")
        self.assertEqual(git(other, "status", "--porcelain"), "")
        self.assertEqual(self.there(PACKET), head)

    def test_a_replay_piece_plays_its_ids_with_one_selftest_and_joins_the_proofs(self):
        self.opened()
        code, out, called = self.play("rejeux-1", self.machine("m2"))
        self.assertEqual(code, 0, out)
        self.assertEqual(called.count("selftest\n"), 1)
        stamp = self.stamp("rejeux-1")
        ids = re.search(r"^rejeux (.*)$", called, re.M).group(1).split()
        self.assertEqual(re.findall(r"^(\S+) : oracle tenu$", stamp["rejeux.txt"], re.M), ids)
        self.assertIn("selftest.ok", stamp)
        self.assertIn("selftest-resume.txt", stamp)

    def test_a_red_piece_leaves_a_red_stamp(self):
        self.opened()
        code, out, _ = self.play("prevol-garde", PS_TOY_GARDE_RED="1")
        self.assertEqual(code, 1, out)
        self.assertIn("ROUGE", out)
        self.assertIn("verdict: rouge\n", self.stamp("prevol-garde")["tampon.txt"])
        self.played("prevol-garde")
        self.assertIn("verdict: vert\n", self.stamp("prevol-garde")["tampon.txt"])

    def test_a_replay_that_said_nothing_is_a_red_piece(self):
        self.opened()
        code, out, _ = self.play("rejeux-1", PS_TOY_REJEU_MUET="r01-cas")
        self.assertEqual(code, 1, out)
        self.assertIn("r01-cas", out)

    def test_a_piece_is_refused_off_the_pushed_head_or_with_changes(self):
        self.opened()
        kt = os.path.join(self.shop, "app/src/test/java/com/toy/FooTest.kt")
        with open(kt, "a") as f:
            f.write("// changed\n")
        self.assertRefused(self.play("prevol-garde"), "FooTest.kt")
        git(self.shop, "checkout", "-q", "--", ".")
        write(os.path.join(self.shop, "app", "New.kt"), "class New\n")
        self.assertRefused(self.play("prevol-garde"), "app/New.kt")
        os.unlink(os.path.join(self.shop, "app", "New.kt"))
        git(self.shop, "commit", "-q", "--allow-empty", "-m", "not pushed")
        self.assertRefused(self.play("prevol-garde"), "tête poussée")
        git(self.shop, "reset", "-q", "--hard", "HEAD^")
        self.assertRefused(self.play("inconnu"), "inconnu")
        self.assertEqual(self.there(self.stamp_ref("prevol-garde")), "")

    def test_a_code_that_moves_during_the_piece_leaves_no_stamp(self):
        self.opened()
        self.assertRefused(self.play("prevol-modele", PS_TOY_GRADLE_EDITS="1"), "a changé pendant")
        self.assertEqual(self.there(self.stamp_ref("prevol-modele")), "")

    def test_a_document_that_moves_during_the_piece_leaves_no_stamp(self):
        self.opened()
        self.assertRefused(self.play("prevol-classes", PS_TOY_DOC_EDITS="1"), "a changé pendant", "docs/LU.md")
        self.assertEqual(self.there(self.stamp_ref("prevol-classes")), "")

    def test_the_self_test_s_load_cannot_be_turned_off(self):
        self.opened("a")
        self.played("rejeux-1", PS_SELFTEST_LOAD="00")
        self.assertNotIn("charge:", self.stamp("rejeux-1")["joue.txt"])

    def test_the_environment_cannot_narrow_a_piece(self):
        self.opened()
        code, out, called = self.play("prevol-modele", PS_ENTREE_PREVOL="true", GRADLE_ARGS="--dry-run", PS_TOY_GRADLE_ARGS_SEEN="1")
        self.assertEqual(code, 0, out)
        self.assertEqual(called, "gradle :project-model:test\nargs=\n")

    def test_a_gradle_piece_never_takes_an_old_result(self):
        """The tests read documents Gradle does not know of: its cache, or the results left here, would answer for them."""
        self.opened("a", "--", "*FooTest")
        write(os.path.join(self.shop, ".git", "info", "exclude"), "build/\n")
        for piece in ("filtres", "prevol-modele", "prevol-classes"):
            write(os.path.join(self.shop, "app/build/test-results/testDebugUnitTest/TEST-Old.xml"), "<testsuite/>\n")
            code, out, called = self.play(piece, PS_TOY_GRADLE_FRESH_SEEN="1", GRADLE_OPTS="-Dx=y")
            self.assertEqual(code, 0, out)
            self.assertIn("opts=-Dx=y -Dorg.gradle.caching=false old=\n", called, piece)

    def repaired(self, zone):
        """The team of a zone repairs its branch after its merge, with a fresh review."""
        git(self.shop, "checkout", "-q", f"eq/tour-9-{zone}")
        write(os.path.join(self.shop, "zones", f"{zone}.txt"), f"{zone} repaired\n")
        git(self.shop, "commit", "-q", "-am", f"repair {zone}")
        write(os.path.join(self.shop, f"docs/audits/ultra/tour-9-{zone}-relecture.md"),
              f"Relu : {self.sha(self.shop)}\n\nVerdict : 0 bloquant, 0 grave\n")
        git(self.shop, "commit", "-q", "-am", f"review {zone}")
        git(self.shop, "checkout", "-q", "fx-int")

    def test_a_zone_repaired_after_a_red_piece_comes_back_and_the_packet_enters(self):
        self.opened("a", "b", "--", "*FooTest")
        self.assertEqual(self.play("filtres", PS_TOY_GRADLE_RED="1")[0], 1)
        self.repaired("a")
        team = self.sha(self.shop, "eq/tour-9-a")
        self.opened("a", "--", "*FooTest")
        self.played(*self.ALL)
        merges = git(self.origin, "log", "--format=%H", "--grep", "^Merge team a of", self.there(PACKET)).split()
        self.assertEqual(len(merges), 2)
        for m in merges:
            self.assertIn("fusion.txt", git(self.origin, "grep", "-lE", f"^fusion: *{m}", self.there(PACKET), "--", "docs/audits/ultra/portail"))
        self.assertEqual(self.sha(self.shop, "eq/tour-9-a"), team)
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)

    def test_a_team_s_commit_during_the_traces_is_never_lost(self):
        self.opened("a", "b", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres")
        out = self.play("traces", PS_TOY_MOVE="eq/tour-9-a")[1]
        with open(os.path.join(self.shop, ".git", "toy-calls.txt.new"), encoding="utf-8") as f:
            self.assertEqual(self.sha(self.shop, "eq/tour-9-a"), f.read())
        self.assertIn("eq/tour-9-a a bougé", out)

    def test_red_traces_after_a_green_zone_leave_a_red_stamp_and_a_clean_workshop(self):
        shutil.copy(os.path.join(HERE, "alerte-repetition.py"), os.path.join(self.shop, "scripts", "bench"))
        registry = os.path.join(self.shop, "docs", "audits", "registre-echecs.tsv")
        if not os.path.exists(registry):
            write(registry, "date\tchantier\tsujet\tresultat\tcause\tsource\n")
        git(self.shop, "add", "scripts/bench/alerte-repetition.py", "docs/audits/registre-echecs.tsv")
        self.to_integration("toy: registry")
        head = self.opened("a", "b", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres")
        git(self.shop, "update-ref", "refs/toy/b", "eq/tour-9-b")
        with open(registry, "a", encoding="utf-8") as f:
            f.write("2026-01-01\tx\told row\techec\t\tportail\n")
        code, out, _ = self.play("traces", PS_TOY_MOVE="eq/tour-9-b")
        self.assertEqual(code, 1, out)
        self.assertEqual(self.sha(self.shop), head)
        self.assertIn("verdict: rouge", self.stamp("traces")["tampon.txt"])
        with open(registry, encoding="utf-8") as f:
            rows = f.read()
        self.assertEqual(rows.count("old row"), 1, rows)
        self.assertEqual(rows.count("\techec\t"), 2, rows)
        self.assertNotIn("\tok\t", rows)  # (zone a's entry went away with its traces)
        # The same refusal the same day is one more row: the alert counts them.
        git(self.shop, "update-ref", "refs/heads/eq/tour-9-b", "refs/toy/b")
        os.remove(os.path.join(self.shop, ".git", "toy-calls.txt.new"))
        write(registry, "".join(r for r in rows.splitlines(keepends=True) if "old row" not in r))
        self.assertEqual(self.play("traces", PS_TOY_MOVE="eq/tour-9-b")[0], 1)
        with open(registry, encoding="utf-8") as f:
            self.assertEqual(f.read().count("\techec\t"), 2)
        git(self.shop, "update-ref", "refs/heads/eq/tour-9-b", "refs/toy/b")
        self.assertEqual(self.play("traces")[0], 0)

    def test_traces_stopped_half_way_leave_a_clean_workshop(self):
        write(os.path.join(self.shop, "scripts", "bench", "alerte-repetition.py"), STOPS)
        registry = os.path.join(self.shop, "docs", "audits", "registre-echecs.tsv")
        write(registry, "date\tchantier\tsujet\tresultat\tcause\tsource\n")
        git(self.shop, "add", "scripts/bench/alerte-repetition.py", "docs/audits/registre-echecs.tsv")
        self.to_integration("toy: registry")
        head = self.opened("a", "b", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres")
        code, out, _ = self.play("traces", PS_TOY_STOP="1")
        self.assertEqual(code, 143, out)
        self.assertEqual(self.sha(self.shop), head)
        self.assertEqual(git(self.shop, "status", "--porcelain", "-uall"), "")
        self.assertEqual(self.play("traces")[0], 0)

    # PORTE-COUPEE (lot « rep-banc-restes-2 »): a zone with its decisions file, so that the portal has written
    # docs/DECISIONS.md when the stop comes, just before the commit of its traces.
    def cut(self, how, before=b""):
        """The gate opened, its replays green, its traces stopped that way: (the packet's head, the exit code, the words)."""
        write(os.path.join(self.shop, "scripts", "bench", "alerte-repetition.py"), STOPS)
        write(os.path.join(self.shop, "docs", "DECISIONS.md"), "# Decisions\n")
        self.registry = os.path.join(self.shop, "docs", "audits", "registre-echecs.tsv")
        write(self.registry, "date\tchantier\tsujet\tresultat\tcause\tsource\n")
        git(self.shop, "add", "scripts/bench/alerte-repetition.py", "docs/DECISIONS.md", "docs/audits/registre-echecs.tsv")
        self.to_integration("toy: registry and decisions")
        git(self.shop, "checkout", "-q", "eq/tour-9-b")
        write(os.path.join(self.shop, "docs", "decisions", "tour-9-b.md"), "- a choice\n")
        git(self.shop, "add", "docs/decisions/tour-9-b.md")
        git(self.shop, "commit", "-q", "-m", "decisions of b")
        write(os.path.join(self.shop, "docs/audits/ultra/tour-9-b-relecture.md"),
              f"Relu : {self.sha(self.shop)}\n\nVerdict : 0 bloquant, 0 grave\n")
        git(self.shop, "commit", "-q", "-am", "review b")
        git(self.shop, "push", "-q", "origin", "eq/tour-9-b")
        git(self.shop, "checkout", "-q", "fx-int")
        self.heads = {z: self.sha(self.shop, f"eq/tour-9-{z}") for z in "ab"}
        head = self.opened("a", "b", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres")
        if before:
            with open(self.registry, "ab") as f:
                f.write(before)
        code, out, _ = self.play("traces", PS_TOY_STOP=how)
        return head, code, out

    def assertBack(self, head, rows=b""):
        self.assertEqual(self.sha(self.shop), head)
        self.assertEqual(git(self.shop, "status", "--porcelain", "-uall").strip(), "M docs/audits/registre-echecs.tsv" if rows else "")
        with open(self.registry, "rb") as f:
            self.assertEqual(f.read().split(b"\n", 1)[1], rows)
        self.assertEqual({z: self.sha(self.shop, f"eq/tour-9-{z}") for z in "ab"}, self.heads)

    def assertWhole(self, head):
        """The traces of the two zones are on origin, once each, and their stamp is green."""
        now = self.there(PACKET)
        subjects = git(self.origin, "log", "--format=%s", f"{head}..{now}").splitlines()
        self.assertEqual(sorted(subjects), [f"Portal traces of the merge of {z} (tour-9)" for z in "ab"])
        self.assertEqual(git(self.origin, "show", f"{now}:docs/DECISIONS.md").count("tour-9-b.md"), 1)
        stamp = self.stamp("traces")["tampon.txt"]
        self.assertIn(f"tete: {now}\n", stamp)
        self.assertIn("vert", stamp)

    def test_traces_stopped_just_before_their_commit_start_again_alone(self):
        row = "2026-01-01\tother\t".encode() + b"\xe9 not utf-8\techec\tx\ty\n"
        head, code, out = self.cut("TERM", before=row)
        self.assertEqual(code, 143, out)
        self.assertBack(head, row)
        code, out, _ = self.play("traces")
        self.assertEqual(code, 0, out)
        self.assertWhole(head)

    def test_traces_stopped_by_the_keyboard_or_a_closed_terminal_start_again_alone(self):
        head, code, out = self.cut("INT")
        self.assertEqual(code, 130, out)
        self.assertNotIn("Traceback", out)
        self.assertBack(head)
        self.assertEqual(self.play("traces", PS_TOY_STOP="HUP")[0], 129)
        self.assertBack(head)
        code, out, _ = self.play("traces")
        self.assertEqual(code, 0, out)
        self.assertWhole(head)

    def test_a_gate_killed_during_its_traces_is_repaired_by_the_next_launch(self):
        head, code, out = self.cut("KILL")
        self.assertNotEqual(code, 0, out)
        code, out, _ = self.play("prevol-garde")            # any piece of the gate repairs, not the traces alone
        self.assertEqual(code, 0, out)
        self.assertIn("traces coupées", out)
        self.assertBack(head)
        code, out, _ = self.play("traces")
        self.assertEqual(code, 0, out)
        self.assertNotIn("traces coupées", out)
        self.assertWhole(head)

    def test_a_workshop_moved_on_by_hand_after_a_kill_is_left_as_it_is(self):
        self.cut("KILL")
        end = time.time() + 60                              # (the portal, left alone, ends by itself)
        while any(os.path.realpath(self.shop) == there for there in folders()) and time.time() < end:
            time.sleep(0.2)
        git(self.shop, "commit", "-q", "--allow-empty", "-m", "somebody's own commit")
        mine = self.sha(self.shop)
        self.assertRefused(self.play("traces"), "tête poussée du paquet")
        self.assertEqual(self.sha(self.shop), mine)

    def test_traces_cut_just_after_their_push_are_kept(self):
        hook = os.path.join(self.origin, "hooks", "post-receive")
        write(hook, "#!/usr/bin/env python3\n" + STOPS)
        os.chmod(hook, 0o755)
        for how in ("TERM", "KILL"):
            with self.subTest(how):
                if how == "TERM":
                    head, code, out = self.cut("PUSH-TERM")
                    self.assertEqual(code, 143, out)
                else:
                    git(self.shop, "push", "-q", "-f", "origin", f"{head}:refs/heads/{PACKET}")
                    git(self.shop, "reset", "-q", "--hard", head)
                    code, out, _ = self.play("traces", PS_TOY_STOP="PUSH-KILL")
                    self.assertNotEqual(code, 0, out)
                self.assertNotEqual(self.there(PACKET), head)
                self.assertEqual(self.sha(self.shop), self.there(PACKET))
                code, out, _ = self.play("traces")
                self.assertEqual(code, 0, out)
                self.assertWhole(head)

    def test_the_traces_are_a_piece_too(self):
        head = self.opened("a", "b", "c", "--", "*FooTest")
        other = self.machine("m2")
        self.assertRefused(self.play("traces", other), "rejeux-1", "rejeux-2", "filtres")
        self.played("rejeux-1", "rejeux-2", "filtres")
        code, out, _ = self.play("traces", other)
        self.assertEqual(code, 0, out)
        now = self.there(PACKET)
        self.assertNotEqual(now, head)
        self.assertEqual(git(self.origin, "diff", "--name-only", head, now, "--", ".", ":!docs"), "")
        for z in "abc":
            merge = git(self.origin, "log", "--format=%H", "--grep", f"^Merge team {z} of", now).strip()
            self.assertIn(f"-tour-9-{z}/fusion.txt", git(self.origin, "grep", "-l", f"^fusion: *{merge}", now, "--", "docs/audits/ultra/portail"))
        self.assertIn(f"tete: {now}\n", self.stamp("traces")["tampon.txt"])

    def trace_files(self, *names):
        """The texts of the committed portal traces."""
        out = ""
        for path in git(self.origin, "ls-tree", "-r", "--name-only", self.there(PACKET), "--", "docs/audits/ultra/portail").splitlines():
            if os.path.basename(path) in names:
                out += git(self.origin, "show", f"{self.there(PACKET)}:{path}")
        return out

    def test_the_traces_carry_a_self_test_the_judge_accepts(self):
        self.opened("a", "b", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres")
        self.played("traces", root=self.machine("m2"))
        text = self.trace_files("selftest-chantier.txt")
        self.assertIn("chantier : ", text)
        self.assertNotIn("résumé refusé", text)

    def test_the_boost_reaches_the_traces_alone_and_is_written(self):
        write(os.path.join(self.shop, "docs/audits/ultra/EN-COURS.md"), "- boost: actif 2026-01-01 jusqu'à 2099-12-31 23:59 (raison : jouet)\n")
        git(self.shop, "add", "docs/audits/ultra/EN-COURS.md")
        self.to_integration("toy: boost")
        self.opened("a", "--", "*FooTest")
        self.played("rejeux-1", "rejeux-2", "filtres", PS_JUGE_BOOST="1")
        code, out, called = self.play("traces", PS_JUGE_BOOST="1")
        self.assertEqual(code, 0, out)
        self.assertIn("juge boost=1", called)
        self.assertIn("boost: actif", self.stamp("traces")["joue.txt"])
        self.assertNotIn("boost", self.stamp("rejeux-1")["joue.txt"])

    def other_tour(self):
        """A second round's zone, eq/tour-8-c, reviewed."""
        ultra = os.path.join(self.shop, "docs", "audits", "ultra")
        git(self.shop, "checkout", "-q", "-b", "eq/tour-8-c", "fx-int")
        write(os.path.join(self.shop, "zones", "c8.txt"), "c8\n")
        write(os.path.join(ultra, "tour-8-c-rapport.md"), "# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\n")
        git(self.shop, "add", "zones", "docs")
        git(self.shop, "commit", "-q", "-m", "team c8")
        write(os.path.join(ultra, "tour-8-c-relecture.md"), f"Relu : {self.sha(self.shop)}\n\nVerdict : 0 bloquant, 0 grave\n")
        git(self.shop, "add", "docs")
        git(self.shop, "commit", "-q", "-m", "review c8")
        git(self.shop, "checkout", "-q", "fx-int")

    def test_a_packet_of_two_rounds_gets_all_its_traces(self):
        # (A first zone already on the integration, with its trace: the next traces are compared with it.)
        self.assertEqual(self.do(self.shop, "scripts/bench/fusion-equipes.sh", "tour-9", "b")[0], 0)
        git(self.shop, "push", "-q", "origin", "HEAD:fx-int")
        self.ci()
        self.other_tour()
        self.opened("a")
        code, out, _ = self.do(self.shop, GATE, "--large", PACKET, "tour-8", "c")
        self.assertEqual(code, 0, out)
        self.played(*self.ALL)
        self.assertEqual(self.enter()[0], 0)

    def test_traces_kept_from_before_are_said(self):
        self.whole()
        self.push_docs("docs/note.md")
        self.played("rejeux-1", "rejeux-2", "filtres")
        code, out, _ = self.play("traces")
        self.assertEqual(code, 0, out)
        self.assertIn("traces gardées", out)


class Sentence3(Wide):
    """Green only when every expected piece is green on the same code; else the piece is named and the entry refused."""

    def test_every_piece_green_from_three_machines_lets_the_packet_go_to_its_ci(self):
        self.opened("a", "b", "c", "--", "*FooTest")
        m1, m2, m3 = (self.machine(f"m{i}") for i in (1, 2, 3))
        self.played("rejeux-1", "prevol-garde", root=m1)
        self.played("rejeux-2", "prevol-modele", root=m2)
        self.played("filtres", "prevol-classes", root=m3)
        self.played("traces", root=m1)
        self.follow(m2)
        self.played("prevol-controles", root=m2)
        self.follow(self.shop)
        code, out, called = self.enter()
        self.assertEqual(code, 0, out)
        self.assertIn("VERT", out)
        self.assertEqual(called, "", "the entry itself plays nothing")
        for p in self.ALL:
            self.assertIn(p, out)

    def test_a_missing_piece_is_named(self):
        self.whole()
        for piece in self.ALL:
            tip = self.there(self.stamp_ref(piece))
            git(self.origin, "update-ref", "-d", "refs/heads/" + self.stamp_ref(piece))
            out = self.assertRefused(self.enter(), f"{piece} : pas joué")
            self.assertNotIn("CI 500", out)
            git(self.origin, "update-ref", "refs/heads/" + self.stamp_ref(piece), tip)
        self.assertEqual(self.enter()[0], 0)

    def test_a_red_piece_is_named(self):
        self.whole()
        self.assertEqual(self.play("prevol-garde", PS_TOY_GARDE_RED="1")[0], 1)
        self.assertRefused(self.enter(), "prevol-garde : rouge", code=1)

    def test_pieces_played_on_an_older_code_are_named(self):
        self.whole()
        self.push_docs("app/build.txt")
        out = self.assertRefused(self.enter(), "autre code")
        for piece in self.ALL:
            self.assertIn(piece, out)

    def test_notes_alone_keep_the_pieces_but_the_quick_checks(self):
        self.whole()
        self.push_docs("docs/notes.md")
        out = self.assertRefused(self.enter(), "prevol-controles")
        for piece in self.ALL[:-1]:
            self.assertNotIn(f"  - {piece} :", out)
        self.played("prevol-controles")
        self.assertEqual(self.enter()[0], 0)

    def test_a_submodule_fetched_by_a_piece_or_not_is_the_same_code(self):
        sub, _ = self.submodule()
        path = os.path.join(self.shop, "scripts", "bench", "selftest.sh")
        with open(path, encoding="utf-8") as f:
            text = f.read()
        fetch = f'[ -e third/.git ] || git clone -q "{sub}" third\n'
        write(path, text.replace('} > "$1/selftest.ok"\n', '} > "$1/selftest.ok"\n' + fetch), 0o755)
        git(self.shop, "add", "scripts/bench/selftest.sh")
        self.to_integration("toy: a submodule, fetched on the way")
        self.opened("a", "b", "c", "--", "*FooTest")
        other = self.machine("m2")
        self.played("rejeux-1", "rejeux-2", "filtres", root=other)
        self.assertTrue(os.path.exists(os.path.join(other, "third", ".git")))
        self.played(*self.ALL[3:])
        self.assertFalse(os.path.exists(os.path.join(self.shop, "third", ".git")))
        self.assertEqual(self.enter()[0], 0)

    def test_a_submodule_moved_after_the_pieces_is_another_code(self):
        self.submodule()
        self.to_integration("toy: a submodule, never fetched")
        self.whole()
        git(self.shop, "update-index", "--cacheinfo", "160000," + "12" * 20 + ",third")
        git(self.shop, "commit", "-q", "-m", "bump")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        self.played("prevol-controles")
        self.assertRefused(self.enter(), "prevol-garde : joué sur un autre code", "rejeux-1 : joué sur un autre code")

    def test_a_card_line_that_is_not_read_is_refused(self):
        self.opened("a", "b", "c", "--", "*FooTest")
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, card.replace("filtre: ", "filtre "))
        self.assertRefused(self.play("prevol-garde"), "filtre tour-9 a")
        self.assertRefused(self.enter(), "filtre tour-9 a")

    def test_a_red_piece_whose_stamp_does_not_leave_says_red(self):
        self.whole()
        write(os.path.join(self.origin, "hooks", "pre-receive"), "#!/bin/sh\nexit 1\n", 0o755)
        code, out, _ = self.play("prevol-garde", PS_TOY_GARDE_RED="1")
        self.assertEqual(code, 1, out)
        self.assertIn("ROUGE", out)
        self.assertIn("n'a pas pu être poussé", out)

    def test_a_red_self_test_says_its_red_line(self):
        self.opened()
        code, out, _ = self.play("rejeux-1", PS_TOY_SELFTEST_RED="1")
        self.assertEqual(code, 1, out)
        self.assertIn("rouge : ToyTest#works", out)

    def test_a_document_named_by_a_built_path_sends_the_gradle_pieces_back(self):
        write(os.path.join(self.shop, "app/src/test/java/com/toy/TwoTest.kt"),
              'package com.toy\n\nclass TwoTest {\n    val n = 1\n    val f = "../docs/tour-$n.md"\n}\n')
        git(self.shop, "add", "app/src/test/java/com/toy/TwoTest.kt")
        self.to_integration("toy: a built path")
        self.whole()
        self.push_docs("docs/tour-1.md")
        self.played("prevol-controles")
        self.assertRefused(self.enter(), "prevol-classes : un document lu par les tests a changé depuis (docs/tour-1.md)")

    def test_a_team_branch_that_went_on_here_is_said_and_leaves_no_red_stamp(self):
        self.opened()
        self.played("rejeux-1", "rejeux-2", "filtres")
        git(self.shop, "branch", "-f", "eq/tour-9-a", self.base)
        self.assertRefused(self.play("traces"), "eq/tour-9-a")
        self.assertEqual(self.there(self.stamp_ref("traces")), "")

    def test_stamps_that_cannot_be_fetched_are_refused(self):
        self.whole()
        other = self.machine("m2")
        self.assertEqual(self.play("prevol-garde", other, PS_TOY_GARDE_RED="1")[0], 1)
        lock = os.path.join(self.shop, ".git", "refs", "remotes", "origin", *self.stamp_ref("prevol-garde").split("/")) + ".lock"
        write(lock, "")
        self.assertRefused(self.enter(), "n'ont pas pu être lus")
        os.unlink(lock)
        self.assertRefused(self.enter(), "prevol-garde : rouge", code=1)

    def test_a_git_that_fails_is_never_read_as_nothing_to_say(self):
        self.whole()
        real = shutil.which("git")
        for verb, words in (("grep -hoIE", "documents lus"), ("log --first-parent --format=%H %s", "histoire")):
            fake = os.path.join(self.d, "bin", "git")
            write(fake, f'#!/usr/bin/env bash\ncase " $* " in *" {verb} "*) exit 128 ;; esac\nexec "{real}" "$@"\n', 0o755)
            self.assertRefused(self.enter(PATH=os.path.dirname(fake) + ":" + ENV.get("PATH", os.environ["PATH"])), words)

    def test_a_document_read_by_a_test_sends_the_gradle_pieces_back(self):
        self.whole()
        self.push_docs("docs/LU.md", "changed\n")
        out = self.assertRefused(self.enter(), "docs/LU.md")
        for piece in ("filtres", "prevol-garde", "prevol-modele", "prevol-classes"):
            self.assertIn(piece + " :", out)
        self.assertNotIn("  - rejeux-1 :", out)

    def test_a_new_replay_is_never_left_out(self):
        self.whole()
        self.push_docs("docs/audits/ultra/rejeux/z99-neuf/start.txt")
        self.assertRefused(self.enter(), "rejeux-1", "rejeux-2")

    def test_a_replay_whose_scenario_changed_is_played_again(self):
        self.whole()
        self.push_docs("docs/audits/ultra/rejeux/r01-cas/start.txt", "lang=en\n")
        self.assertRefused(self.enter(), "rejeux-1 : un rejeu a changé depuis", "rejeux-2 : un rejeu a changé depuis")

    def test_a_filter_added_to_the_card_is_never_left_out(self):
        self.whole()
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, card + "filtre: tour-9 a *OneTest\n")
        self.assertRefused(self.enter(), "filtres : n'a pas joué la liste attendue")

    def test_a_line_taken_off_the_card_is_named(self):
        self.opened("a", "b", "--", "*FooTest")
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, "".join(x + "\n" for x in card.splitlines() if not x.startswith("filtre: ")))
        self.played(*(p for p in self.ALL if p != "filtres"))
        self.assertRefused(self.enter(), "filtre: tour-9 a *FooTest", "a disparu de la fiche")

    def test_a_replay_taken_off_or_changed_by_a_direct_commit_is_named(self):
        self.opened("a", "b", "--", "*FooTest")
        git(self.shop, "rm", "-rq", "docs/audits/ultra/rejeux/r05-cas")
        git(self.shop, "commit", "-q", "-m", "docs: tidy")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        gone = self.sha(self.shop)
        self.played(*self.pieces())
        self.assertRefused(self.enter(), gone[:9], "docs/audits/ultra/rejeux/r05-cas")
        self.push_docs(CARD, git(self.shop, "show", f"HEAD:{CARD}") + f"\ncorrection: {gone} cas remplacé\n")
        self.played("prevol-controles")
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)

    def test_a_filter_whose_class_is_gone_may_leave_the_card(self):
        self.opened("a", "b", "--", "*FooTest")
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, card + "filtre: tour-9 a *GoneTest\n")
        self.push_docs(CARD, card)
        self.played(*self.ALL)
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)

    def test_a_zone_merged_by_hand_beside_the_card_is_refused(self):
        self.opened("a", "b", "--", "*FooTest")
        git(self.shop, "merge", "-q", "--no-ff", "-m", "Merge team c of tour-9 (audit ultra)", "eq/tour-9-c")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        self.assertRefused(self.enter(), "zone c")

    def test_code_that_came_neither_by_a_zone_nor_by_the_integration_is_refused(self):
        self.opened("a", "b", "--", "*FooTest")
        git(self.shop, "merge", "-q", "--no-ff", "-m", "Merge branch 'eq/tour-9-c'", "eq/tour-9-c")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        merge = self.sha(self.shop)
        self.played(*self.ALL)
        self.assertRefused(self.enter(), merge[:9], "zones/c.txt", "sans relecture")

    def test_notes_with_an_accent_in_their_name_are_notes(self):
        self.whole()
        self.push_docs("docs/audits/relevé.md")
        self.played("prevol-controles")
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)

    def test_a_correction_written_on_the_card_is_accepted_and_said(self):
        self.opened("a", "--", "*FooTest")
        write(os.path.join(self.shop, "zones", "a.txt"), "fixed\n")
        git(self.shop, "commit", "-q", "-am", "fix of the packet")
        fix = self.sha(self.shop)
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, card + f"correction: {fix} un rouge de paquet\n")
        self.played(*self.ALL)
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)
        self.assertIn(f"correction directe {fix[:9]}", out)
        self.assertIn("un rouge de paquet", out)

    def test_the_integration_merged_into_the_packet_is_not_a_stray(self):
        self.opened("a", "--", "*FooTest")
        git(self.shop, "checkout", "-q", "-B", "work", "origin/fx-int")
        write(os.path.join(self.shop, "zones", "new.txt"), "x\n")
        git(self.shop, "add", "zones/new.txt")
        self.to_integration("the integration goes on")
        git(self.shop, "checkout", "-q", "fx-int")
        git(self.shop, "merge", "-q", "--no-edit", "work")
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        self.played(*self.ALL)
        code, out, _ = self.enter()
        self.assertEqual(code, 0, out)

    def test_a_red_piece_that_changed_the_code_replaces_its_green_stamp(self):
        self.whole()
        code, out, _ = self.play("filtres", PS_TOY_GRADLE_EDITS="1", PS_TOY_GRADLE_RED="1")
        self.assertEqual(code, 1, out)
        self.assertIn("FooTest > works FAILED", out)
        git(self.shop, "checkout", "-q", "--", "app")
        self.assertRefused(self.enter(), "filtres : ", "rouge", code=1)

    def test_a_filter_without_any_class_is_refused(self):
        self.opened("a", "--", "*FooTest")
        card = git(self.shop, "show", f"HEAD:{CARD}")
        self.push_docs(CARD, card + "filtre: tour-9 a *NullePart\n")
        self.assertRefused(self.play("filtres"), "sans aucune classe", "*NullePart")
        self.assertRefused(self.enter(), "sans aucune classe", "*NullePart")

    def test_an_integration_that_cannot_be_read_again_is_refused(self):
        self.whole()
        other = self.machine("m9")
        self.ci()
        self.assertEqual(self.do(other, ENTRY, "--large", PACKET)[0], 0)
        git(self.shop, "checkout", "-q", "-B", "work", "origin/fx-int")
        write(os.path.join(self.shop, "zones", "new.txt"), "x\n")
        git(self.shop, "add", "zones/new.txt")
        self.to_integration("the integration goes on")
        write(os.path.join(other, ".git", "refs", "remotes", "origin", "fx-int.lock"), "")
        self.ci()
        self.assertRefused(self.do(other, ENTRY, "--large", PACKET), "origin ne donne pas fx-int")

    def test_a_document_read_by_the_self_test_sends_the_replays_back(self):
        self.whole()
        self.push_docs("docs/audits/ultra/verdicts.tsv")
        self.assertRefused(self.enter(), "rejeux-1 : un document lu par le self-test a changé depuis (docs/audits/ultra/verdicts.tsv)")

    def test_a_packet_without_a_card_is_refused(self):
        git(self.shop, "push", "-q", "origin", f"HEAD:refs/heads/{PACKET}")
        self.assertRefused(self.enter(), CARD)

    def test_the_wide_entry_and_the_side_by_side_ci_do_not_mix(self):
        self.whole()
        self.assertEqual(self.enter("--large", "--ensemble")[0], 2)


class Sentence4(Wide):
    """A stamp copied from another packet or another commit is refused."""

    def test_a_stamp_of_another_packet_is_refused(self):
        self.whole()
        mine = self.stamp("prevol-garde")
        text = mine["tampon.txt"].replace(PACKET, "eq/paquet-autre")
        self.restamp("prevol-garde", dict(mine, **{"tampon.txt": text}))
        self.assertRefused(self.enter(), "prevol-garde", "sceau")
        body = text[:text.index("sceau: ")]
        sealed = body + "sceau: " + hashlib.sha256(body.encode()).hexdigest() + "\n"
        self.restamp("prevol-garde", dict(mine, **{"tampon.txt": sealed}))
        self.assertRefused(self.enter(), "prevol-garde", "eq/paquet-autre")

    def test_a_stamp_of_another_piece_is_refused(self):
        self.whole()
        self.restamp("prevol-garde", self.stamp("prevol-modele"))
        self.assertRefused(self.enter(), "prevol-garde", "prevol-modele")

    def test_a_stamp_of_another_commit_is_refused(self):
        self.whole()
        old = self.stamp("prevol-garde")
        self.push_docs("app/build.txt")
        self.played("prevol-garde")
        self.restamp("prevol-garde", old)
        self.assertRefused(self.enter(), "prevol-garde : joué sur un autre code")

    def test_a_proof_changed_after_the_stamp_is_refused(self):
        self.whole()
        s = self.stamp("rejeux-1")
        self.restamp("rejeux-1", dict(s, **{"rejeux.txt": s["rejeux.txt"] + "r99 : oracle tenu\n"}))
        self.assertRefused(self.enter(), "rejeux-1", "rejeux.txt")
        self.restamp("rejeux-1", {k: v for k, v in s.items() if k != "selftest.ok"})
        self.assertRefused(self.enter(), "rejeux-1", "selftest.ok")


    def test_a_stamp_from_a_commit_out_of_the_packet_is_refused(self):
        self.whole()
        tree = git(self.shop, "rev-parse", "HEAD^{tree}").strip()
        alien = git(self.shop, "commit-tree", tree, "-m", "same files, elsewhere").strip()
        self.forge("prevol-garde", lambda files: None, tete=alien)
        self.assertRefused(self.enter(), "prevol-garde : joué sur un commit absent du paquet")

    def test_replays_whose_proofs_do_not_hold_are_refused(self):
        self.whole()
        good = self.stamp("rejeux-1")

        def other_code(files):
            files["selftest.ok"] = re.sub(r"(?m)^code: .*$", "code: " + "0" * 40, files["selftest.ok"])

        def twice(files):
            files["rejeux.txt"] += "r01-cas : oracle tenu\n"

        def no_results(files):
            files.pop("junit.tar.gz", None)

        def no_archive(files):
            files["junit.tar.gz"] = "x"

        def red_summary(files):
            files["selftest-resume.txt"] = files["selftest-resume.txt"].replace("0 rouges", "1 rouges")
        for change, words in ((other_code, "le self-test joint n'est pas celui de ce code"), (twice, "r01-cas"),
                              (red_summary, "pas de résumé vert du self-test"), (no_results, "junit"), (no_archive, "junit")):
            self.forge("rejeux-1", change)
            self.assertRefused(self.enter(), "rejeux-1 : ", words)
            self.restamp("rejeux-1", good)
        self.assertEqual(self.enter()[0], 0)


class Sentence5(Wide):
    """No step of the pre-flight and no replay in zero piece or in two."""

    def test_the_pieces_play_what_one_machine_plays_each_step_once(self):
        self.opened("a", "b", "c", "--", "*FooTest")
        names = self.pieces()
        self.assertEqual(sorted(names), sorted(self.ALL))
        one = self.enter("--ensemble")[2]
        wide = "".join(self.play(p)[2] for p in names if p.startswith("prevol-"))
        self.assertEqual(sorted(wide.splitlines()), sorted(one.splitlines()))
        self.assertEqual(len(one.splitlines()), 4)

    def test_every_replay_is_in_one_piece(self):
        self.opened()
        ids = []
        for p in self.pieces():
            if p.startswith("rejeux-"):
                got = re.search(r"^rejeux (.*)$", self.play(p)[2], re.M).group(1).split()
                self.assertLessEqual(len(got), 18)
                ids += got
        self.assertEqual(sorted(ids), sorted(IDS + ["t1-clavier"]))

    def test_the_real_repository_is_covered(self):
        """The same two proofs on this repository's own lists, read without playing anything."""
        real = os.path.normpath(os.path.join(HERE, "..", ".."))
        r = subprocess.run(["bash", os.path.join(HERE, "entree-paquet.sh"), "--couverture"], capture_output=True, text=True, env=ENV)
        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        rows = [json.loads(line) for line in r.stdout.splitlines()]
        steps = [c for x in rows for c in x["commandes"] if x["morceau"].startswith("prevol-")]
        one = [c for x in rows for c in x["commandes"] if x["morceau"] == "une seule machine"]
        self.assertEqual(sorted(steps), sorted(one))
        self.assertEqual(len(steps), len({json.dumps(c) for c in steps}))
        played = [i for x in rows for c in x["commandes"] if x["morceau"].startswith("rejeux-") for i in c[2:]]
        folder = os.path.join(real, "docs", "audits", "ultra", "rejeux")
        want = [n for n in os.listdir(folder) if not n.startswith("_") and os.path.isdir(os.path.join(folder, n))]
        self.assertEqual(sorted(played), sorted(want))


class Sentence6(Wide):
    """Without an option, one machine does what it did: the old tests stay as they are; the two ways do not mix."""

    def test_without_large_the_entry_reads_no_stamp_and_plays_the_preflight(self):
        self.opened()
        code, out, called = self.enter("--ensemble")
        self.assertEqual(code, 0, out)
        self.assertEqual([c.split()[0] for c in called.splitlines()], ["controles", "garde", "gradle", "gradle"])


class Sentence7(Wide):
    """Neither merge nor push on the integration."""

    def test_the_wide_gate_never_moves_the_integration(self):
        self.opened()
        self.assertEqual(self.there("fx-int"), self.base)
        self.played("rejeux-1", "rejeux-2", "filtres", "traces", "prevol-garde", "prevol-modele", "prevol-classes", "prevol-controles")
        self.assertEqual(self.enter()[0], 0)
        self.assertEqual(self.there("fx-int"), self.base)
        heads = {line.split("refs/heads/")[1] for line in git(self.shop, "ls-remote", "--heads", self.origin).splitlines()}
        self.assertEqual({h for h in heads if not h.startswith("eq/porte/paquet-jouet/")},
                         {"fx-int", PACKET, "eq/tour-9-a", "eq/tour-9-b", "eq/tour-9-c"})


if __name__ == "__main__":
    unittest.main()
