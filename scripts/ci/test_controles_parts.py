#!/usr/bin/env python3
"""The bench's quick checks cut in parts (lot « rep-banc-marge »): nothing lost, nothing played twice.

    python3 -I scripts/ci/test_controles_parts.py

The job « outils » of ci.yml plays scripts/ci/controles-rapides.sh in parts, side by side on several machines
(« --part i/n »). Here the real script runs in a toy repository where every check is a stand-in that writes its name
and its arguments: without argument it plays the whole list, as entree-paquet.sh and the wide gate need it; the parts
together play each check of that list once and only once, in its order. A new check left out of the split is played by
no part or by all of them: red. The workflow must start every part, and publish only when all are green. Seconds.
"""
import os
import re
import subprocess
import tempfile
import unittest

import yaml

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SCRIPT = os.path.join("scripts", "ci", "controles-rapides.sh")
CHECK = re.compile(r"scripts/(?:[A-Za-z0-9_.-]+/)*[A-Za-z0-9_.-]+\.(?:sh|py)")
# The list before the split. A check may join the script without a line here; none of these may leave it in a new cut.
BEFORE = """
scripts/bench/pre-vol.sh --ci --rapide
scripts/ci/shards.py selftest
scripts/ci/shards.py policy
scripts/ci/test_shards_policy.py
scripts/ci/test_shards.py
scripts/ci/audio-thread-lint.py
scripts/ci/test_audio_thread_lint.py
scripts/ci/test_etendue.py
scripts/ci/test_sante_file.py
scripts/bench/test_entree_paquet.py
scripts/bench/test_selftest_couvre.sh
scripts/bench/test_garde_transverse.sh
scripts/bench/test_controles_rapides.sh
scripts/bench/test_gradle_file.sh
scripts/bench/test_juge_rapide.py
scripts/ci/garde-workflow.py
scripts/bench/garde-integration.sh --fetch
scripts/ci/test_garde_marbre.py
scripts/ci/garde-marbre.py
""".split("\n")[1:-1]
LAST = 'echo "$name : tout est vert"'
LIMIT = 15  # minutes, the job's limit before the split: a job that grows is cut again, its limit never goes up


def read(*path):
    with open(os.path.join(ROOT, *path), encoding="utf-8") as f:
        return f.read()


def named(text):
    """The checks the script's text names, comments aside."""
    return set(CHECK.findall("\n".join(l for l in text.splitlines() if not l.lstrip().startswith("#"))))


def workflow():
    return yaml.safe_load(read(".github", "workflows", "ci.yml"))["jobs"]


def parts_of(job):
    """[(i, n)] the workflow starts, from the matrix and the command of the job « outils »."""
    runs = [s["run"] for s in job["steps"] if "controles-rapides.sh" in s.get("run", "")]
    asked = re.fullmatch(r"scripts/ci/controles-rapides\.sh --part \$\{\{ matrix\.part \}\}/(\d+)", runs[0].strip()) \
        if len(runs) == 1 else None
    if not asked:
        return []
    return [(i, int(asked.group(1))) for i in job.get("strategy", {}).get("matrix", {}).get("part", [])]


class Toy:
    """The script's text in a repository of stand-ins."""

    def __init__(self, text, red=None):
        self.dir = tempfile.TemporaryDirectory()
        root = self.dir.name
        for path in named(text) | {SCRIPT}:
            full = os.path.join(root, path)
            os.makedirs(os.path.dirname(full), exist_ok=True)
            code = 1 if path == red else 0
            if path == SCRIPT:
                body = text
            elif path.endswith(".py"):
                body = f"import sys\nopen('joue.txt', 'a').write(' '.join(['{path}'] + sys.argv[1:]) + '\\n')\nsys.exit({code})\n"
            else:
                body = f'#!/usr/bin/env bash\necho "{path}${{*:+ $*}}" >> joue.txt\nexit {code}\n'
            with open(full, "w", encoding="utf-8") as f:
                f.write(body)
            os.chmod(full, 0o755)
        subprocess.run(["git", "init", "-q", root], check=True)

    def play(self, *args):
        """(exit code, what it said, [the checks played, in order])"""
        log = os.path.join(self.dir.name, "joue.txt")
        open(log, "w").close()
        env = {k: v for k, v in os.environ.items() if k != "CI" and not k.startswith("GIT_")}
        r = subprocess.run([os.path.join(self.dir.name, SCRIPT), *args], capture_output=True, text=True, env=env,
                           stdin=subprocess.DEVNULL)
        with open(log, encoding="utf-8") as f:
            return r.returncode, r.stdout + r.stderr, f.read().splitlines()


def split_problems(text, parts):
    """What the split loses, plays twice or moves; [] when the parts together are the whole list."""
    toy = Toy(text)
    code, said, whole = toy.play()
    problems = [f"without argument: exit {code}: {said.strip()[-300:]}"] if code else []
    problems += [f"named by the script, not played without argument: {p}"
                 for p in sorted(named(text) - {line.split()[0] for line in whole})]
    problems += [f"played twice without argument: {c}" for c in sorted(set(whole)) if whole.count(c) > 1]
    played = []
    for i, n in parts:
        code, said, got = toy.play("--part", f"{i}/{n}")
        if code:
            problems.append(f"part {i}/{n}: exit {code}: {said.strip()[-300:]}")
        if got != [c for c in whole if c in got]:
            problems.append(f"part {i}/{n}: not in the order of the whole list")
        if not got:
            problems.append(f"part {i}/{n}: plays nothing")
        played += got
    problems += [f"played by {played.count(c)} part(s): {c}" for c in whole if played.count(c) != 1]
    problems += [f"played by a part, not by the whole list: {c}" for c in sorted(set(played) - set(whole))]
    return problems


class ControlesPartsTest(unittest.TestCase):
    maxDiff = None

    def setUp(self):
        self.text = read(SCRIPT)
        self.outils = workflow()["outils"]
        self.parts = parts_of(self.outils)

    def test_the_workflow_starts_every_part(self):
        self.assertTrue(self.parts, "the job « outils » does not run « --part ${{ matrix.part }}/N » over a matrix « part »")
        n = self.parts[0][1]
        self.assertEqual([i for i, _ in self.parts], list(range(1, n + 1)), "a part the workflow never starts")
        self.assertGreater(n, 1)
        self.assertEqual(set(self.outils["strategy"]["matrix"]), {"part"}, "no include or exclude beside the parts")
        self.assertIs(self.outils["strategy"].get("fail-fast"), False, "a red part would cancel the others' answer")

    def test_a_red_part_is_a_red_job_and_no_limit_went_up(self):
        self.assertLessEqual(self.outils["timeout-minutes"], LIMIT)
        for where in [self.outils, *self.outils["steps"]]:
            self.assertNotIn("continue-on-error", where)
            self.assertNotIn("if", where)
        publish = workflow()["publish"]
        self.assertIn("outils", publish["needs"])
        self.assertIn("needs.outils.result == 'success'", publish["if"])

    def test_the_parts_play_each_check_once(self):
        self.assertEqual(split_problems(self.text, self.parts or [(1, 2), (2, 2)]), [])

    def test_no_check_of_the_list_before_the_split_is_gone(self):
        _, _, whole = Toy(self.text).play()
        self.assertEqual([c for c in BEFORE if c not in whole], [])

    def test_a_check_left_out_of_the_split_is_seen(self):
        self.assertEqual(self.text.count(LAST), 1, "the script's last line moved: this test adds its new checks before it")
        new = "python3 -I scripts/ci/test_neuf.py"
        self.assertIn("played by 2 part(s): scripts/ci/test_neuf.py",
                      split_problems(self.text.replace(LAST, f"{new}\n{LAST}"), [(1, 2), (2, 2)]), "outside every part")
        self.assertIn("played by 0 part(s): scripts/ci/test_neuf.py",
                      split_problems(self.text.replace(LAST, f"if part 3; then {new}; fi\n{LAST}"), [(1, 2), (2, 2)]),
                      "in a part nobody starts")

    def test_a_red_check_is_a_red_part_and_a_red_whole(self):
        for check in sorted(named(self.text)):
            toy = Toy(self.text, red=check)
            codes = [toy.play(*args)[0] for args in [(), *(("--part", f"{i}/{n}") for i, n in self.parts)]]
            self.assertNotEqual(codes[0], 0, f"{check} red, the whole list green")
            self.assertEqual(sum(1 for c in codes[1:] if c), 1, f"{check} red: {codes[1:]}")

    def test_a_part_that_does_not_exist_is_refused_before_any_check(self):
        toy = Toy(self.text)
        n = self.parts[0][1] if self.parts else 2
        for args in (("--part",), ("--part", f"0/{n}"), ("--part", f"{n + 1}/{n}"), ("--part", f"1/{n + 1}"),
                     ("--part", "1"), ("--part", ""), ("--part", f"1/{n}", "x"), ("--parts", f"1/{n}"), ("",)):
            code, said, played = toy.play(*args)
            self.assertEqual((code, played), (2, []), f"{args}: {said}")


if __name__ == "__main__":
    unittest.main()
