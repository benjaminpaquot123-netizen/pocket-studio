#!/usr/bin/env python3
"""garde-workflow.py's rules on the in-job retry (FR-6) and on the artifacts' names (FR-7), lot REP-BANC-RELANCE.

  python3 -I scripts/ci/test_garde_workflow.py

Each case copies the files the guard reads, breaks one thing the way a later edit could, and expects the guard to say it.
Played by garde-workflow.py itself (so by scripts/ci/controles-rapides.sh).
"""
import importlib.util
import os
import re
import shutil
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
spec = importlib.util.spec_from_file_location("garde_workflow", os.path.join(HERE, "garde-workflow.py"))
garde = importlib.util.module_from_spec(spec)
spec.loader.exec_module(garde)

CI = ".github/workflows/ci.yml"
GRADLE = "app/build.gradle.kts"
READ = (CI, ".github/workflows/nightly.yml", "scripts/packs/libraries.json", "engine/third_party/open303.cmake", GRADLE)
LISTE = "scripts/ci/tests-relances.py liste"


class Workflow(unittest.TestCase):
    def setUp(self):
        self.root = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.root)
        for rel in READ:
            os.makedirs(os.path.dirname(os.path.join(self.root, rel)), exist_ok=True)
            shutil.copy(os.path.join(ROOT, rel), os.path.join(self.root, rel))

    def change(self, rel, old, new):
        path = os.path.join(self.root, rel)
        with open(path, encoding="utf-8") as f:
            text = f.read()
        self.assertIn(old, text, f"{rel} no longer holds what this test breaks")
        with open(path, "w", encoding="utf-8") as f:
            f.write(text.replace(old, new))

    def refused(self, rule):
        bad, _ = garde.problems(self.root)
        self.assertTrue([b for b in bad if b.startswith(rule)], f"{rule} says nothing: {bad}")

    def test_the_committed_workflow_reruns_a_red_test_once_and_keeps_every_rule(self):
        with open(os.path.join(ROOT, CI), encoding="utf-8") as f:
            self.assertRegex(f.read(), r"(?m)^ *[^#\n]*-Ptest\.retry")
        self.assertEqual(garde.problems(self.root)[0], [])

    # FR-6: the retry is on only with what keeps it honest.
    def test_the_retry_without_the_kept_reason_is_refused(self):
        self.change(GRADLE, "it.doFirst { KeepAssumptionReason.install(this as Test) }", "")
        self.refused("FR-6")

    def test_the_kept_reason_in_a_comment_only_is_refused(self):
        self.change(GRADLE, "it.doFirst { KeepAssumptionReason", "// it.doFirst { KeepAssumptionReason")
        self.refused("FR-6")

    def test_a_second_rerun_is_refused(self):
        self.change(GRADLE, "maxRetries.set(1)", "maxRetries.set(2)")
        self.refused("FR-6")

    def test_a_red_then_skipped_test_left_green_is_refused(self):
        self.change(GRADLE, "failOnSkippedAfterRetry.set(true)", "failOnSkippedAfterRetry.set(false)")
        self.refused("FR-6")

    def test_a_rerun_without_its_xml_trace_is_refused(self):
        self.change(GRADLE, "mergeReruns.set(true)", "mergeReruns.set(false)")
        self.refused("FR-6")

    def test_the_retry_without_the_list_is_refused(self):
        self.change(CI, LISTE, "true || " + "echo")
        self.refused("FR-6")

    def test_a_list_whose_red_is_swallowed_is_refused(self):
        self.change(CI, "- name: Tests rerun once (flaky)\n", "- name: Tests rerun once (flaky)\n        continue-on-error: true\n")
        self.refused("FR-6")

    def test_a_list_played_on_a_green_job_only_is_refused(self):
        self.change(CI, "- name: Tests rerun once (flaky)\n        if: always()\n", "- name: Tests rerun once (flaky)\n")
        self.refused("FR-6")

    def test_the_retry_in_another_job_without_the_list_is_refused(self):
        self.change(CI, "./gradlew :app:assembleRelease", "./gradlew :app:testDebugUnitTest -Ptest.retry :app:assembleRelease")
        self.refused("FR-6")

    # The fresh review's altered copies (rep-banc-relance-relecture.md, 2).
    def altered(self, rule, *changes):
        for rel, old, new in changes:
            with self.subTest(new):
                self.setUp()
                self.change(rel, old, new)
                self.refused(rule)

    def test_a_setting_hidden_doubled_or_dead_is_refused(self):
        self.altered("FR-6",
                     (GRADLE, "maxRetries.set(1)", "maxRetries.set(3) // maxRetries.set(1)"),
                     (GRADLE, "maxRetries.set(1)", "/* maxRetries.set(1) */ maxRetries.set(3)"),
                     (GRADLE, "maxRetries.set(1)", "maxRetries.set(1)\n                        maxRetries.set(3)"),
                     (GRADLE, "maxRetries.set(1)", "maxRetries.set(1)\n                        maxRetries = 3"),
                     (GRADLE, "failOnSkippedAfterRetry.set(true)", "if (false) failOnSkippedAfterRetry.set(true)"))

    def test_a_list_whose_red_is_lost_in_its_command_is_refused(self):
        end = "--source app/src/sharedTest/java"
        self.altered("FR-6", (CI, f"{end}\n", f"{end}; true\n"), (CI, f"{end}\n", f"{end} | cat\n"))

    def test_the_retry_flag_in_two_words_is_seen(self):
        self.altered("FR-6", (CI, "./gradlew :app:assembleRelease", "./gradlew -P test.retry :app:assembleRelease"))

    def test_a_red_of_the_shards_or_of_their_check_swallowed_is_refused(self):
        line = '[ "${{ needs.tests.result }}" = "success" ]'
        check = "--ignores-from-source app/src/test/java --ignores-from-source app/src/sharedTest/java"
        self.altered("FR-7",
                     (CI, "\n  tests:\n", "\n  tests:\n    continue-on-error: true\n"),
                     (CI, "- name: Unit tests and screenshots (this shard)\n",
                      "- name: Unit tests and screenshots (this shard)\n        continue-on-error: true\n"),
                     (CI, "- name: Every shard green\n", "- name: Every shard green\n        continue-on-error: true\n"),
                     (CI, line, "# " + line), (CI, line, "true || " + line),
                     (CI, check, check + " || true"),
                     (CI, "red tests by name\n        if: always()\n", "red tests by name\n        if: false\n"),
                     (CI, "build/shard/classes.txt\n      # The tests that", "build/shard/classes.txt || true\n      # The tests that"))

    # FR-7: an attempt's artifacts carry its number.
    def test_an_artifact_without_its_attempt_is_refused(self):
        with open(os.path.join(ROOT, CI), encoding="utf-8") as f:
            names = re.findall(r"name: (\S.*)-essai-\$\{\{ github\.run_attempt \}\}", f.read())
        self.assertGreaterEqual(len(names), 11)
        for name in names:
            with self.subTest(name):
                self.setUp()
                self.change(CI, f"name: {name}-essai-${{{{ github.run_attempt }}}}", f"name: {name}")
                self.refused("FR-7")

    def test_the_alias_alone_is_refused(self):
        self.change(CI, "name: unit-test-reports-essai-${{ github.run_attempt }}", "name: autre-essai-${{ github.run_attempt }}")
        self.refused("FR-7")

    def test_a_download_by_a_bare_name_is_refused(self):
        self.change(CI, "name: apk-essai-${{ needs.apk.outputs.essai }}", "name: apk")
        self.refused("FR-7")

    def test_an_older_attempt_read_without_the_shards_verdict_is_refused(self):
        self.change(CI, '[ "${{ needs.tests.result }}" = "success" ]', "true")
        self.refused("FR-7")


if __name__ == "__main__":
    unittest.main()
