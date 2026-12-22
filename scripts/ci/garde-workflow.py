#!/usr/bin/env python3
"""The rules .github/workflows/ci.yml itself must keep, one check per defect (lot L03, docs/lots/L03.md; lot « file-rapide »).

  python3 -I scripts/ci/garde-workflow.py [<root>]

Played by scripts/ci/controles-rapides.sh (the job « Bench tests and pre-flight »). Reads the workflows with PyYAML
(system package). Prints one « ::error:: » line per broken rule and exits 1.
"""
import os
import re
import subprocess
import sys

import yaml

ALWAYS = ("quick", "outils")  # the two jobs of every scope


def problems(root):
    def read(*parts):
        with open(os.path.join(root, *parts), encoding="utf-8") as f:
            return f.read()

    text = read(".github", "workflows", "ci.yml")
    ci = yaml.safe_load(text)
    jobs = ci["jobs"]
    bad, warn = [], []
    # EC-42: the catalogue's sounds should come by a fixed « sons- » tag, not by a commit of an eq/ branch. A warning
    # until those tags exist (they cannot be pushed from a work session: docs/lots/L03.md).
    if re.search(r"raw\.githubusercontent\.com/benjaminpaquot123-netizen/pocket-studio/[0-9a-f]{40}/", read("scripts", "packs", "libraries.json")):
        warn.append("EC-42: scripts/packs/libraries.json points at raw commits of eq/ branches, not sons- tags")
    pub = jobs["publish"]["steps"]
    runs = "\n".join(s.get("run", "") for s in pub)
    # LOT-AUDIT-0-2: R8's mapping goes with every Release.
    if not any(str(s.get("with", {}).get("name", "")).startswith("r8-mapping") for s in pub) or "mapping.txt" not in runs:
        bad.append("LOT-AUDIT-0-2: the publish job does not attach mapping.txt to the Release")
    # REV-3: one preview per branch.
    if "preview-${" not in runs:
        bad.append("REV-3: the preview is shared by every pull request")
    # REV-4: one version code per run, never below a published one (computed once, in the quick job).
    if text.count("GITHUB_RUN_NUMBER" + " + 100") > 1 or "version_code" not in jobs["quick"].get("outputs", {}):
        bad.append("REV-4: the version code is the bare run number in some job")
    # LOT-RESTES-2: one submodule fetch at a time when several ABIs configure together.
    if "file(LOCK" not in read("engine", "third_party", "open303.cmake"):
        bad.append("LOT-RESTES-2: open303.cmake fetches the submodules without a lock")
    # LOT-BANC-COMPO-1: a bench run without -Pbench.render exports the song through ps_render, not a test tone.
    if 'it.systemProperty("ps.bench.render", benchRenderBinary' not in read("app", "build.gradle.kts"):
        bad.append("LOT-BANC-COMPO-1: a bench without -Pbench.render still exports a test tone")
    # LOT-AUDIT-3-5: the audit's emulator steps (stage 3 « 4b ») run in CI, every night, not only by hand.
    nightly = yaml.safe_load(read(".github", "workflows", "nightly.yml"))
    if not any("scripts/audit-emulator.sh" in str(j) for j in nightly["jobs"].values()):
        bad.append("LOT-AUDIT-3-5: no CI job runs scripts/audit-emulator.sh (stage 3 emulator steps)")

    # Lot « file-rapide ». FR-1: the scope is computed once, in the quick job, and a failure of the tool that computes it
    # can only widen the run: never a job skipped because the scope is empty.
    quick = jobs["quick"]
    quick_runs = "\n".join(s.get("run", "") for s in quick["steps"])
    if "etendue" not in quick.get("outputs", {}) or "scripts/ci/etendue.py decide" not in quick_runs:
        bad.append("FR-1: the quick job does not compute the run's scope (scripts/ci/etendue.py decide)")
    elif not re.search(r"etendue\.py decide \|\| .*etendue=complet", quick_runs, re.S):
        bad.append("FR-1: a failure of etendue.py must fall back on « etendue=complet »")
    if "|| 'complet'" not in str(quick.get("outputs", {}).get("etendue", "")):
        bad.append("FR-1: a scope left empty must read « complet » (outputs: etendue: ${{ … || 'complet' }})")
    if quick.get("permissions", {}).get("actions") != "read":
        bad.append("FR-1: the quick job cannot read the past runs (permissions: actions: read)")
    # FR-2: every other job says in which scopes it runs, and runs in « complet ». A job without that line would
    # run for every text; a job that forgets « complet » would never run and nobody would see it.
    for name, job in jobs.items():
        if name in ALWAYS:
            if "if" in job or job.get("needs"):
                bad.append(f"FR-2: the job « {name} » runs in every scope, at once: no « if », no « needs »")
            continue
        cond = str(job.get("if", ""))
        if "needs.quick.outputs.etendue" not in cond or "complet" not in cond:
            bad.append(f"FR-2: the job « {name} » does not name its scopes (if: … needs.quick.outputs.etendue … 'complet')")
    # FR-3: the bench tests are one script, the same for the CI and for a packet's entry.
    outils = "\n".join(s.get("run", "") for s in jobs.get("outils", {}).get("steps", []))
    if "scripts/ci/controles-rapides.sh" not in outils:
        bad.append("FR-3: the job « outils » does not run scripts/ci/controles-rapides.sh")
    # FR-4: nothing is published when the bench tests are red, or when a job that ran is red.
    pub_if = str(jobs["publish"].get("if", ""))
    if "outils" not in (jobs["publish"].get("needs") or []) or "needs.outils.result == 'success'" not in pub_if or "!failure()" not in pub_if:
        bad.append("FR-4: the publish job must wait for « outils » and refuse any red job (!failure())")
    # FR-5: a run for a text never cancels a run for code. One group per scope asked by hand; a pull request's runs
    # replace one another (the newest holds everything the older ones held).
    group = str(ci.get("concurrency", {}).get("group", ""))
    if "inputs.etendue" not in group:
        bad.append("FR-5: the concurrency group does not tell a « tests » run from a full one")
    # FR-6: the in-job test retry (-Ptest.retry) is on only with what keeps it honest (lot REP-BANC-RELANCE; off until
    # then: CI 1159, assumed skips written without their reason). In the build: the reason of an assumed skip is kept, one
    # rerun only, a red then skipped test stays red, both runs in the XML. In the job: the list of the rerun tests, played
    # on a red job too, whose own red counts.
    gradle = re.sub(r"(?s)/\*.*?\*/", "", read("app", "build.gradle.kts"))
    gradle = [re.sub(r"(^|\s)//.*$", "", line).strip() for line in gradle.splitlines()]
    needed = ("it.doFirst { KeepAssumptionReason.install(this as Test) }", "maxRetries.set(1)", "maxFailures.set(10)",
              "failOnPassedAfterRetry.set(false)", "failOnSkippedAfterRetry.set(true)", "it.reports.junitXml.mergeReruns.set(true)")
    # A command whose exit code is the step's: nothing chained, piped or put in the background (outside ${{ }}).
    alone = lambda run: not re.search(r"[;&|\n#]", re.sub(r"\$\{\{.*?\}\}", "", str(run)).replace("\\\n", " ").strip())
    for name, job in jobs.items():
        steps = job.get("steps", [])
        at = [i for i, s in enumerate(steps) if "test.retry" in str(s.get("run", "")) + str(s.get("env", ""))]
        if not at:
            continue
        for line in needed:
            key = re.search(r"(\w+\.install|\w+(?=\.set))\(?", line).group(1)
            if [l for l in gradle if key in l] != [line]:
                bad.append(f"FR-6: the job « {name} » reruns its red tests, but app/build.gradle.kts does not hold « {line} », "
                           "once, alone on its line")
        if not all(alone(steps[i].get("run", "")) for i in at):
            bad.append(f"FR-7: the job « {name} » swallows a red: Gradle is not alone in the step that reruns the red tests")
        if len(at) > 1:
            bad.append(f"FR-6: the job « {name} » switches -Ptest.retry on in {len(at)} steps: one rerun per test in a job")
        if not any(str(s.get("run", "")).strip().startswith("python3 -I scripts/ci/tests-relances.py liste ")
                   and s.get("if") == "always()" and not s.get("continue-on-error") and alone(s["run"])
                   for s in steps[at[-1] + 1:]):
            bad.append(f"FR-6: the job « {name} » reruns its red tests without naming them (scripts/ci/tests-relances.py "
                       "liste, if: always(), its red not swallowed)")
    # FR-7: a rerun of the red jobs never publishes over the first attempt (same lot): each artifact's name carries its
    # attempt. One alias, the bare name scripts/bench/ci-rouge.sh downloads, beside the numbered one.
    essai, alias = "-essai-${{ github.run_attempt }}", "unit-test-reports"
    for name, job in jobs.items():
        up = [s.get("with", {}) for s in job.get("steps", []) if "actions/upload-artifact@" in str(s.get("uses", ""))]
        names = [str(w.get("name", "")) for w in up]
        for w in up:
            sent = str(w.get("name", ""))
            if sent == alias and alias + essai in names and w.get("overwrite") is True:
                continue
            if not sent.endswith(essai):
                bad.append(f"FR-7: the job « {name} » publishes « {sent} » without its attempt ({essai})")
        for w in (s.get("with", {}) for s in job.get("steps", []) if "actions/download-artifact@" in str(s.get("uses", ""))):
            if "-essai-" not in str(w.get("name") or w.get("pattern") or ""):
                bad.append(f"FR-7: the job « {name} » downloads « {w.get('name') or w.get('pattern')} » without its attempt")
    # A shard dead before its artifact leaves its older attempt to read: only its job's result says it is red. That
    # result, the reading and the check of the classes each redden the job « build » by themselves.
    for name in ("tests", "build"):
        job = jobs.get(name, {})
        if job.get("continue-on-error") or any(s.get("continue-on-error") for s in job.get("steps", [])):
            bad.append(f"FR-7: the job « {name} » swallows a red (continue-on-error)")
    steps = jobs.get("build", {}).get("steps", [])
    if not any(s.get("if") == "always()" and re.match(
            r'\[ "\$\{\{ needs\.tests\.result \}\}" = "success" \] \|\| \{ echo "[^"]*"; exit 1; \}$', str(s.get("run", "")).strip())
            for s in steps):
        bad.append("FR-7: the job « build » reads the shards' last attempts without the shards' own result")
    for command in ("scripts/ci/tests-relances.py reprise", "scripts/ci/shards.py check"):
        if not any(str(s.get("run", "")).strip().startswith(f"python3 -I {command} ") and alone(s["run"])
                   and s.get("if", "always()") == "always()" for s in steps):
            bad.append(f"FR-7: the job « build » does not play « {command} » alone in a step, its red not swallowed")
    return bad, warn


def main():
    here = os.path.dirname(os.path.abspath(__file__))
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(here, "..", "..")
    if len(sys.argv) == 1:  # lot REP-BANC-RELANCE: this guard's own test, and the test of the script FR-6 leans on
        for test in ("test_garde_workflow.py", "test_tests_relances.py"):
            if subprocess.run([sys.executable, "-I", os.path.join(here, test)]).returncode:
                print(f"::error::scripts/ci/{test} is red")
                return 1
    bad, warn = problems(root)
    for w in warn:
        print("::warning::" + w)
    for b in bad:
        print("::error::" + b)
    if not bad:
        print("garde-workflow : les règles du workflow tiennent")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
