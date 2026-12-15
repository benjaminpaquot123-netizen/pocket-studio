#!/usr/bin/env python3
"""The rules .github/workflows/ci.yml itself must keep, one check per defect (lot L03, docs/lots/L03.md; lot « file-rapide »).

  python3 -I scripts/ci/garde-workflow.py [<root>]

Played by scripts/ci/controles-rapides.sh (the job « Bench tests and pre-flight »). Reads the workflows with PyYAML
(system package). Prints one « ::error:: » line per broken rule and exits 1.
"""
import os
import re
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
    if not any(s.get("with", {}).get("name") == "r8-mapping" for s in pub) or "mapping.txt" not in runs:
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
    # FR-6: no step switches the in-job test retry on. With retries on, Gradle 9.8.1 + test-retry 1.6.6 write a test
    # skipped by an assumption as a bare <skipped/> (its reason is lost), and « shards.py check » then reads thousands
    # of new @Ignore (CI 1159: 152 classes refused, 0 red test). Back only with a proof that the reason survives
    # (recipe: docs/audits/ultra/tour-9-file-rapide-rapport.md); a red job is rerun once by scripts/bench/entree-paquet.sh.
    for name, job in jobs.items():
        if any("-Ptest.retry" in str(s.get("run", "")) for s in job.get("steps", [])):
            bad.append(f"FR-6: the job « {name} » runs its tests with -Ptest.retry (assumed skips lose their reason: the @Ignore count goes blind)")
    return bad, warn


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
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
