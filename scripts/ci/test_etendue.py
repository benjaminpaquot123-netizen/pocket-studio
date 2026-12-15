#!/usr/bin/env python3
"""Tests of scripts/ci/etendue.py: which files are « light », and how much of the CI one run needs.
Run: python3 -I scripts/ci/test_etendue.py"""
import importlib.util
import os
import subprocess
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
spec = importlib.util.spec_from_file_location("etendue", os.path.join(HERE, "etendue.py"))
etendue = importlib.util.module_from_spec(spec)
spec.loader.exec_module(etendue)

REPO = "moi/appli"
BUILD, SMOKE = etendue.REQUIRED
A, B, C, G, OLD = ("a" * 40, "b" * 40, "c" * 40, "9" * 40, "0" * 39 + "1")

WORKFLOW = """name: CI
jobs:
  quick:
    steps:
      - run: python3 -I scripts/ci/etendue.py decide
  outils:
    steps:
      - run: scripts/ci/controles-rapides.sh
      - run: python3 -I scripts/bench/test_outil.py
  live:
    needs: quick
    steps:
      - run: ./scripts/live.sh
      - run: python3 -I scripts/bench/test_banc.py
      - run: python3 -I scripts/bench/test_deux.py
"""


class LightFiles(unittest.TestCase):
    """A toy checkout: what the heavy jobs can read is heavy, the rest of the texts is light."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = self.tmp.name
        subprocess.run(["git", "init", "-q", self.root], check=True)
        self.put(".github/workflows/ci.yml", WORKFLOW)
        self.put("scripts/ci/controles-rapides.sh", "grep -q regle docs/REGLES.md\nscripts/bench/pre.sh --rapide\n")
        self.put("scripts/bench/pre.sh", "for t in scripts/bench/test_deux.py; do python3 -I $t; done\n# not scripts/bench/test_banc.py\n")
        self.put("scripts/bench/test_deux.py", 'open("docs/banc/deux.md")\n')
        self.put("scripts/live.sh", "# reads docs/COMMENTAIRE.md, says this comment\ncat docs/son/cible.md\nscripts/outil.py\npython3 -I scripts/bench/test_trois.py\n")
        self.put("scripts/bench/test_trois.py", 'open("docs/banc/trois.md")\n')
        self.put("scripts/outil.py", 'open("docs/plan/niveaux.md")  # not docs/APRES-DIESE.md\n')
        self.put("scripts/jamais-appele.sh", "cat docs/ORPHELIN.md\n")
        self.put("scripts/bench/test_banc.py", 'open("docs/banc/attendu.md")\nimport mesure\n')
        self.put("scripts/bench/mesure.py", 'open("docs/banc/seuils.md")\n')
        self.put("scripts/bench/test_outil.py", 'open("docs/banc/outil.md")\n')
        self.put("app/src/test/java/LicencesTest.kt",
                 'val a = File("../THIRD_PARTY.md")\n// see docs/DECISIONS.md\nval b = File(root, "docs/lots")\n'
                 'val c = "docs/gabarits/${name}.md"\nval hint = "run scripts/jamais-appele.sh first"\n')
        for doc in ("docs/REGLES.md", "docs/COMMENTAIRE.md", "docs/son/cible.md", "docs/plan/niveaux.md", "docs/APRES-DIESE.md",
                    "docs/ORPHELIN.md", "THIRD_PARTY.md", "docs/DECISIONS.md", "docs/lots/L01.md", "docs/gabarits/fiche.md",
                    "docs/EN-COURS.md", "README.md", "docs/copie/THIRD_PARTY.md", "docs/donnees.tsv", "app/NOTES.md",
                    "docs/banc/attendu.md", "docs/banc/seuils.md", "docs/banc/outil.md", "docs/banc/deux.md", "docs/banc/trois.md"):
            self.put(doc, "texte\n")
        self.light = etendue.Light(self.root)

    def tearDown(self):
        self.tmp.cleanup()

    def put(self, rel, text):
        path = os.path.join(self.root, rel)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w", encoding="utf-8") as f:
            f.write(text)
        subprocess.run(["git", "-C", self.root, "add", rel], check=True)

    def test_a_text_nothing_reads_is_light(self):
        for doc in ("docs/EN-COURS.md", "README.md"):
            self.assertTrue(self.light(doc), self.light.why(doc))

    def test_a_text_named_in_a_string_of_a_test_is_heavy(self):
        self.assertIn("LicencesTest.kt", self.light.why("THIRD_PARTY.md"))

    def test_a_text_with_the_same_file_name_elsewhere_is_heavy_too(self):
        self.assertFalse(self.light("docs/copie/THIRD_PARTY.md"))

    def test_a_folder_named_by_a_test_makes_its_texts_heavy(self):
        self.assertFalse(self.light("docs/lots/L01.md"))

    def test_a_path_built_with_a_variable_makes_its_folder_heavy(self):
        self.assertFalse(self.light("docs/gabarits/fiche.md"))

    def test_a_text_named_only_in_a_comment_of_the_code_stays_light(self):
        self.assertTrue(self.light("docs/DECISIONS.md"), self.light.why("docs/DECISIONS.md"))

    def test_a_text_read_by_a_script_of_a_heavy_job_is_heavy(self):
        self.assertIn("scripts/live.sh", self.light.why("docs/son/cible.md"))

    def test_a_script_called_by_such_a_script_counts(self):
        self.assertIn("scripts/outil.py", self.light.why("docs/plan/niveaux.md"))

    def test_a_comment_of_a_script_does_not_count(self):
        for doc in ("docs/COMMENTAIRE.md", "docs/APRES-DIESE.md"):
            self.assertTrue(self.light(doc), self.light.why(doc))

    def test_what_only_the_every_scope_jobs_read_stays_light(self):
        self.assertTrue(self.light("docs/REGLES.md"), self.light.why("docs/REGLES.md"))

    def test_a_test_script_a_heavy_job_runs_is_read_as_any_script(self):
        """Review of the lot: the sound benches run bench test scripts themselves; what those read is heavy."""
        self.assertIn("scripts/bench/test_banc.py", self.light.why("docs/banc/attendu.md") or "light")
        self.assertIn("scripts/bench/mesure.py", self.light.why("docs/banc/seuils.md") or "light")

    def test_a_test_script_a_script_of_a_heavy_job_runs_is_read_too(self):
        """Second review: the path written in a script a heavy job reaches is a call as well."""
        self.assertIn("scripts/bench/test_trois.py", self.light.why("docs/banc/trois.md") or "light")

    def test_a_test_script_only_the_every_scope_jobs_run_stays_out(self):
        self.assertTrue(self.light("docs/banc/outil.md"), self.light.why("docs/banc/outil.md"))

    def test_a_test_script_a_heavy_job_runs_stays_out_when_the_every_scope_jobs_run_it_too(self):
        """What it reads is tested in every scope: a red there is seen without a full CI (the real sound benches)."""
        self.assertTrue(self.light("docs/banc/deux.md"), self.light.why("docs/banc/deux.md"))

    def test_a_script_named_in_a_sentence_is_not_a_call(self):
        self.assertTrue(self.light("docs/ORPHELIN.md"), self.light.why("docs/ORPHELIN.md"))

    def test_only_a_markdown_file_of_the_root_or_of_docs_can_be_light(self):
        for path in ("docs/donnees.tsv", "app/NOTES.md", "scripts/live.sh", "app/src/test/java/LicencesTest.kt"):
            self.assertFalse(self.light(path), path)


class TheRealCheckout(unittest.TestCase):
    """The promise of the lot: the files the chef writes every day never cost a full CI. If this turns red, a source
    now names one of them: read the message, then move the mention or accept the cost, knowingly."""

    @classmethod
    def setUpClass(cls):
        cls.light = etendue.Light(ROOT)

    def test_the_chefs_daily_files_are_light(self):
        for doc in ("docs/audits/ultra/EN-COURS.md", "docs/PROGRESS.md", "docs/DECISIONS.md", "docs/RETOURS.md",
                    "docs/audits/ultra/ERREURS-PASSEES.md", "docs/REGLES-CHEF.md", "CLAUDE.md"):
            self.assertIsNone(self.light.why(doc), f"{doc} would now cost a full CI at every push")

    def test_the_texts_the_tests_read_are_heavy(self):
        for doc in ("THIRD_PARTY.md", "docs/KAAMELOTT.md", "docs/PROMESSES.md", "docs/audits/CARTE-FONCTIONS.md",
                    "docs/audits/ultra/FILE-COULOIRS.md", "docs/tuto/AUTHORING.md"):
            self.assertIsNotNone(self.light.why(doc), doc)
        lots = [f for f in etendue.tracked(ROOT) if f.startswith("docs/lots/") and f.endswith(".md")]
        self.assertTrue(lots)
        self.assertEqual([f for f in lots if self.light(f)], [])

    def test_no_code_and_no_data_is_light(self):
        light = [f for f in etendue.tracked(ROOT) if self.light(f)]
        self.assertEqual([f for f in light if not f.endswith(".md") or ("/" in f and not f.startswith("docs/"))], [])

    def test_the_required_jobs_are_the_ones_of_the_packet_verdict_and_of_the_workflow(self):
        with open(os.path.join(ROOT, "scripts", "bench", "paquet-verifie.sh"), encoding="utf-8") as f:
            verdict = f.read()
        with open(os.path.join(ROOT, ".github", "workflows", "ci.yml"), encoding="utf-8") as f:
            workflow = f.read()
        for name in etendue.REQUIRED:
            self.assertIn(f'"{name}"', verdict)
            self.assertIn(f"name: {name}", workflow)
        self.assertRegex(workflow, r"(?m)^name: %s$" % etendue.WORKFLOW)


def run(number, conclusion="success", status="completed", event="pull_request", name="CI", bases=(OLD,)):
    """A pull request run lists the open pull requests of its branch, each with its base as it stands today."""
    out = {"id": number * 10, "run_number": number, "name": name, "status": status, "conclusion": conclusion, "event": event}
    if event == "pull_request":
        out["pull_requests"] = [{"number": 60 + i, "base": {"ref": "main", "sha": b}} for i, b in enumerate(bases)]
    return out


def jobs(**states):
    full = {BUILD: "success", SMOKE: "success"}
    full.update({{"build": BUILD, "smoke": SMOKE}[k]: v for k, v in states.items()})
    return {"jobs": [{"name": n, "status": "completed", "conclusion": c} for n, c in full.items()]}


def files(*names):
    return [{"filename": n} for n in names]


class Api:
    """GitHub, canned: a path that was not prepared is an error, as a network failure would be."""

    def __init__(self):
        self.answers = {}
        self.asked = []

    def __call__(self, path):
        self.asked.append(path)
        if path not in self.answers:
            raise KeyError(path)
        return self.answers[path]

    def history(self, head, *older, message="docs: note"):
        self.answers[f"repos/{REPO}/commits?sha={head}&per_page={etendue.LOOK_BACK}"] = (
            [{"sha": head, "commit": {"message": message}}] + [{"sha": s, "commit": {"message": "x"}} for s in older])

    def runs(self, sha, *runs_, **job_states):
        self.answers[f"repos/{REPO}/actions/runs?head_sha={sha}&per_page=100"] = {"workflow_runs": list(runs_)}
        for r in runs_:
            self.answers[f"repos/{REPO}/actions/runs/{r['id']}/jobs?per_page=100"] = jobs(**job_states)
            for pr in r.get("pull_requests", []):  # unless a test says otherwise, the commit holds its base
                self.answers.setdefault(f"repos/{REPO}/compare/{pr['base']['sha']}...{sha}", {"status": "ahead", "behind_by": 0, "files": []})

    def compare(self, base, head, *names, status="ahead", behind=0, **more):
        self.answers[f"repos/{REPO}/compare/{base}...{head}"] = {"status": status, "behind_by": behind, "files": files(*names), **more}


def pull_request(head=A, base=OLD, action="opened", before=None, fork=False):
    event = {"action": action, "repository": {"full_name": REPO},
             "pull_request": {"head": {"sha": head, "repo": {"full_name": "autre/appli" if fork else REPO}}, "base": {"sha": base}}}
    if before:
        event["before"] = before
    return event


def light(path):
    return path.startswith("docs/") and path.endswith(".md")


class Scope(unittest.TestCase):
    def setUp(self):
        self.api = Api()
        self.api.compare(OLD, A)  # the pull request holds the head of its base

    def decide(self, event_name="pull_request", event=None):
        return etendue.decide(event_name, pull_request() if event is None else event, self.api, light)

    def green_before(self, *changed, **more):
        """A is the head; G, just before, has a green full CI; « changed » is what G...A lists."""
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41, event="workflow_dispatch"))
        self.api.compare(G, A, *changed, **more)

    # -- never narrow without a proof -------------------------------------------------------------------------------

    def test_a_push_is_a_full_ci(self):
        self.assertEqual(etendue.decide("push", {}, self.api, light)[0], "complet")
        self.assertEqual(self.api.asked, [])

    def test_a_run_by_hand_is_full_unless_it_asks_for_the_tests_only(self):
        self.assertEqual(etendue.decide("workflow_dispatch", {"inputs": {}}, self.api, light)[0], "complet")
        self.assertEqual(etendue.decide("workflow_dispatch", {"inputs": {"etendue": "tests"}}, self.api, light)[0], "tests")
        self.assertEqual(etendue.decide("workflow_dispatch", {"inputs": {"etendue": "leger"}}, self.api, light)[0], "complet")

    def test_a_pull_request_from_a_fork_is_a_full_ci(self):
        self.assertEqual(self.decide(event=pull_request(fork=True))[0], "complet")

    def test_a_branch_behind_its_base_is_a_full_ci(self):
        self.api.compare(OLD, A, behind=2)
        self.green_before("docs/NOTE.md")
        self.assertEqual(self.decide()[0], "complet")

    def test_no_green_ci_in_the_history_is_a_full_ci(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41, conclusion="failure"))
        scope, reason = self.decide()
        self.assertEqual(scope, "complet")
        self.assertIn("no green full CI", reason)

    def test_code_changed_since_the_green_ci_is_a_full_ci_and_names_the_file(self):
        self.green_before("docs/NOTE.md", "app/src/main/java/Ecran.kt")
        scope, reason = self.decide()
        self.assertEqual(scope, "complet")
        self.assertIn("app/src/main/java/Ecran.kt", reason)

    def test_a_text_renamed_from_a_heavy_name_is_a_full_ci(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41))
        self.api.answers[f"repos/{REPO}/compare/{G}...{A}"] = {
            "status": "ahead", "behind_by": 0, "files": [{"filename": "docs/NOTE.md", "previous_filename": "scripts/outil.md"}]}
        self.assertEqual(self.decide()[0], "complet")

    def test_a_green_run_that_skipped_a_required_job_proves_nothing(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41), smoke="skipped")
        self.assertEqual(self.decide()[0], "complet")

    def test_a_green_pull_request_run_of_a_commit_that_did_not_hold_its_base_proves_nothing(self):
        """Review of the lot: such a run tested the merge of the commit into its base, another code than the commit's."""
        self.api.compare(OLD, G, behind=3, status="diverged")
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41))
        self.api.compare(G, A, "docs/NOTE.md")
        scope, reason = self.decide()
        self.assertEqual(scope, "complet", reason)
        self.assertIn("no green full CI", reason)

    def test_a_green_pull_request_run_whose_pull_request_is_gone_proves_nothing(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41, bases=()))
        self.api.compare(G, A, "docs/NOTE.md")
        self.assertEqual(self.decide()[0], "complet")

    def test_a_green_run_by_hand_needs_no_pull_request(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41, event="workflow_dispatch"))
        self.api.compare(G, A, "docs/NOTE.md")
        self.assertEqual(self.decide()[0], "apercu")

    def test_github_that_answers_too_slowly_is_a_full_ci(self):
        """Review of the lot: the quick job has five minutes; the decision gives up long before, on the wide side."""
        if not hasattr(etendue, "budgeted"):
            self.fail("etendue.budgeted is not there yet")
        self.green_before("docs/NOTE.md")
        clock = iter([0, 10, 20, 1000, 1001, 1002, 1003, 1004])
        api = etendue.budgeted(self.api, 150, clock=lambda: next(clock))
        scope, reason = etendue.decide("pull_request", pull_request(), api, light)
        self.assertEqual(scope, "complet", reason)
        self.assertIn("too slowly", reason)
        self.assertEqual(len(self.api.asked), 2, self.api.asked)  # nothing more is asked once the time is spent

    def test_a_green_commit_that_is_not_an_ancestor_is_a_full_ci(self):
        self.green_before("docs/NOTE.md", status="diverged")
        self.assertEqual(self.decide()[0], "complet")

    def test_three_hundred_changed_files_are_a_full_ci(self):
        self.green_before(*[f"docs/n{i}.md" for i in range(etendue.MAX_FILES)])
        self.assertEqual(self.decide()[0], "complet")

    def test_github_unreadable_is_a_full_ci(self):
        scope, reason = self.decide()  # nothing but the first compare is prepared
        self.assertEqual(scope, "complet")
        self.assertIn("not computed", reason)

    def test_an_event_without_its_fields_is_a_full_ci(self):
        self.assertEqual(self.decide(event={})[0], "complet")

    def test_the_words_ci_complet_in_the_message_force_a_full_ci(self):
        self.green_before("docs/NOTE.md")
        self.api.history(A, G, message="docs: rules\n\n[ci complet]")
        self.assertEqual(self.decide()[0], "complet")

    # -- the two narrow scopes --------------------------------------------------------------------------------------

    def test_texts_only_since_a_green_ci_rebuild_the_preview_and_test_nothing(self):
        self.green_before("docs/NOTE.md", "docs/audits/ETAT.md")
        scope, reason = self.decide()
        self.assertEqual(scope, "apercu", reason)
        self.assertIn("CI 41", reason)

    def test_a_head_whose_own_full_ci_is_green_only_rebuilds_the_preview(self):
        self.api.history(A, G)
        self.api.runs(A, run(50, event="workflow_dispatch"))
        self.assertEqual(self.decide()[0], "apercu")

    def test_the_nearest_green_commit_is_searched_further_back(self):
        self.api.history(A, B, C, G)
        for sha in (A, B, C):
            self.api.runs(sha)
        self.api.runs(G, run(41))
        self.api.compare(G, A, "docs/NOTE.md")
        self.assertEqual(self.decide()[0], "apercu")

    def test_a_second_push_of_texts_runs_the_quick_checks_only(self):
        self.green_before("docs/NOTE.md", "docs/SUITE.md")
        self.api.compare(B, A, "docs/SUITE.md")
        self.api.runs(B, run(60))
        scope, reason = self.decide(event=pull_request(action="synchronize", before=B))
        self.assertEqual(scope, "leger", reason)

    def test_a_second_push_of_texts_rebuilds_the_preview_when_the_run_before_was_cancelled(self):
        self.green_before("docs/NOTE.md", "docs/SUITE.md")
        self.api.compare(B, A, "docs/SUITE.md")
        self.api.runs(B, run(60, conclusion="cancelled"))
        self.assertEqual(self.decide(event=pull_request(action="synchronize", before=B))[0], "apercu")

    def test_a_push_after_a_rewritten_history_rebuilds_the_preview(self):
        self.green_before("docs/NOTE.md")
        self.api.compare(B, A, "docs/NOTE.md", status="diverged")
        self.api.runs(B, run(60))
        self.assertEqual(self.decide(event=pull_request(action="synchronize", before=B))[0], "apercu")


class Proof(unittest.TestCase):
    """« preuve <sha> » (scripts/bench/entree-paquet.sh): is a packet's base known red? The nearest finished full CI says."""

    def setUp(self):
        self.api = Api()

    def proof(self, sha=A):
        if not hasattr(etendue, "proof"):
            self.fail("etendue.proof is not there yet")
        return etendue.proof(self.api, REPO, sha, light)

    def test_a_head_whose_full_ci_is_green_is_a_green_base(self):
        self.api.history(A, G)
        self.api.runs(A, run(50, event="workflow_dispatch"))
        code, text = self.proof()
        self.assertEqual(code, 0, text)
        self.assertIn("CI 50", text)

    def test_texts_since_the_green_ci_are_a_green_base(self):
        self.api.history(A, B, G)
        self.api.runs(A)
        self.api.runs(B)
        self.api.runs(G, run(41))
        self.api.compare(G, A, "docs/NOTE.md")
        code, text = self.proof()
        self.assertEqual(code, 0, text)
        self.assertIn("rien que des textes depuis", text)

    def test_code_since_the_green_ci_is_said_and_is_not_a_known_red(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G, run(41))
        self.api.compare(G, A, "docs/NOTE.md", "scripts/bench/garde-classes.txt")
        code, text = self.proof()
        self.assertEqual(code, 0, text)
        self.assertIn("scripts/bench/garde-classes.txt", text)

    def test_the_nearest_full_ci_red_is_a_red_base(self):
        self.api.history(A, B, G)
        self.api.runs(A)
        self.api.runs(B, run(45, conclusion="failure"), smoke="failure")
        self.api.runs(G, run(41))
        code, text = self.proof()
        self.assertEqual(code, 1, text)
        self.assertIn("CI 45", text)

    def test_a_red_run_whose_required_job_was_skipped_is_still_a_red_base(self):
        self.api.history(A, G)
        self.api.runs(A, run(45, conclusion="failure"), smoke="skipped")
        self.api.runs(G, run(41))
        self.assertEqual(self.proof()[0], 1)

    def test_a_light_run_and_a_cancelled_run_prove_nothing_and_hide_nothing(self):
        self.api.history(A, B, G)
        self.api.runs(A, run(47), build="skipped", smoke="skipped")
        self.api.runs(B, run(46, conclusion="cancelled"))
        self.api.runs(G, run(41, conclusion="failure"), build="failure")
        code, text = self.proof()
        self.assertEqual(code, 1, text)
        self.assertIn("CI 41", text)

    def test_a_later_green_full_run_on_the_same_commit_wins_over_the_red_one(self):
        self.api.history(A)
        self.api.answers[f"repos/{REPO}/actions/runs?head_sha={A}&per_page=100"] = {
            "workflow_runs": [run(45, conclusion="failure"), run(46)]}
        self.api.answers[f"repos/{REPO}/actions/runs/450/jobs?per_page=100"] = jobs(smoke="failure")
        self.api.answers[f"repos/{REPO}/actions/runs/460/jobs?per_page=100"] = jobs()
        self.api.compare(OLD, A)
        self.assertEqual(self.proof()[0], 0)

    def test_no_finished_full_ci_in_the_history_is_no_proof(self):
        self.api.history(A, G)
        self.api.runs(A)
        self.api.runs(G)
        code, text = self.proof()
        self.assertEqual(code, 3, text)

    def test_a_green_pull_request_run_that_tested_another_code_is_no_proof(self):
        self.api.compare(OLD, A, behind=2, status="diverged")
        self.api.history(A)
        self.api.runs(A, run(50))
        code, text = self.proof()
        self.assertEqual(code, 3, text)

    def test_github_that_cannot_be_read_is_said_never_green(self):
        code, text = self.proof()
        self.assertEqual(code, 4, text)


if __name__ == "__main__":
    unittest.main()
