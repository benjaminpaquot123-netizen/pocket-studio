#!/usr/bin/env bash
# Réglage 3 (docs/REGLES-CHEF.md, lot « file-rapide »): the check of a packet before it enters, by ONE command.
#   scripts/bench/entree-paquet.sh [--ensemble] <branche du paquet>     e.g. eq/paquet-t9-3d
#   scripts/bench/entree-paquet.sh --nuit
# Run it in the workshop that holds the packet's pushed head, in the background: its end is the wake-up, its last
# line is the verdict. In this order:
#   0. refusals, in seconds (« REFUSÉ : … », exit 2): the branch is not pushed; the packet does not hold the head of
#      the integration; the workshop is not on the pushed head, or has uncommitted changes; the base is known red
#      (python3 -I scripts/ci/etendue.py preuve <head of the integration>: the nearest finished full CI of its history);
#   1. the packet's pre-flight on its merged head: the CI's own quick list (scripts/ci/controles-rapides.sh: what
#      would be red in « Bench tests and pre-flight » is red here first), then the rule of CLAUDE.md (2026-12-08):
#      scripts/bench/garde-transverse.sh, :project-model:test whole, the classes of scripts/bench/garde-classes.txt.
#      Red = no CI, exit 1;
#   2. the CI: launched by hand (workflow_dispatch, full) unless a run that is or may become the packet's full CI is
#      already there for the head (a light run or a cancelled one is not);
#   3. the wait (scripts/bench/ci-attente.sh: every « CI » run of the head finished), then the packet's verdict
#      (scripts/bench/paquet-verifie.sh --tete: the CI job by job, the judge, the screenshots);
#   4. red: ONE rerun of the red jobs (never a second: a run already at its second attempt is not rerun), the wait
#      and the verdict again. Green at the rerun = an unstable test, said with the job to write in INSTABLES.md;
#   5. the night's real use (« Nightly real use ») launched on the head of the integration when none ran today and
#      that head was not played yet; its last result is said. It never changes the packet's verdict.
# --ensemble: step 2 before step 1, the CI runs beside the pre-flight; a red pre-flight cancels the runs still going.
#   Not the written rule (« pré-vol rouge = pas de CI »): only once the chief has written it (the lot's report).
# --nuit: step 5 alone; exit 1 when the last finished night is red.
# Exit: 0 green; 1 red (pre-flight, CI after its one rerun, judge, screenshots; with --nuit, a red night); 2 refused or
# usage; 3 the CI did not appear or is still running after PS_CI_ATTENTE_MAX minutes; 4 GitHub could not be read.
# Green: the last lines give the merge to type (« Merge package <branch> <sha> (CI <n> green) into integration »): the
# integration's guard (scripts/bench/garde-integration.sh) accepts that entry without a pardon line.
# Never merges, never pushes, never writes a rule. The verdict block paquet-verifie.sh writes in EN-COURS.md stays
# uncommitted, as before.
# Tests (scripts/bench/test_entree_paquet.py): PS_PAQUET_GH=<a fake gh>, PS_PAQUET_RACINE=<a toy repository>,
# PS_INTEGRATION=<branch>, PS_ENTREE_SANS_FETCH=1, PS_ENTREE_PREVOL=<a command instead of the pre-flight>,
# PS_CI_ATTENTE_PAUSE=<seconds>, PS_PAQUET_DATE=<day>.
set -uo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
root="${PS_PAQUET_RACINE:-$(cd "$here/../.." && pwd)}"
exec python3 -I - "$here" "$root" "$@" <<'PY'
import datetime
import json
import os
import re
import subprocess
import sys
import time

HERE, ROOT, ARGS = sys.argv[1], sys.argv[2], sys.argv[3:]
GH = os.environ.get("PS_PAQUET_GH") or "gh"
INTEGRATION = os.environ.get("PS_INTEGRATION") or "ccr-80af1a1b-mn0wec"
PAUSE = float(os.environ.get("PS_CI_ATTENTE_PAUSE") or 120)
APPEAR_S = float(os.environ.get("PS_ENTREE_APPARITION") or 300)
REQUIRED = ("Build, unit tests, screenshots", "Emulator smoke test")
RED = ("failure", "timed_out", "startup_failure")
START = time.time()


class Unread(Exception):
    pass


class Stop(Exception):
    def __init__(self, code, text):
        super().__init__(text)
        self.code, self.text = code, text


def say(text):
    print(f"entree-paquet : {text}", flush=True)


def git(*args):
    r = subprocess.run(["git", "-C", ROOT, *args], capture_output=True, text=True)
    return r.stdout.strip() if r.returncode == 0 else None


def gh(*args):
    try:
        r = subprocess.run([GH, "api", *args], capture_output=True, text=True, timeout=120)
    except (OSError, subprocess.TimeoutExpired) as e:
        raise Unread(str(e))
    if r.returncode != 0:
        raise Unread((r.stderr or "gh api a échoué").strip().splitlines()[-1] if (r.stderr or "").strip() else "gh api a échoué")
    return r.stdout


def gh_json(path):
    try:
        return json.loads(gh(path))
    except ValueError as e:
        raise Unread(f"réponse illisible ({e})")


def ci_runs(head):
    return [r for r in gh_json(f"repos/{REPO}/actions/runs?head_sha={head}&per_page=100").get("workflow_runs", [])
            if r.get("name") == "CI"]


def packet_runs(head):
    """The runs that are, or may become, this head's full CI. Not a cancelled run; not a narrow run (a light run, or
    a team's « tests » run), green or red: it skipped a required job, it proves nothing about the packet. A red run
    whose quick checks failed is kept: they run in every scope, the head is red."""
    out = []
    for r in ci_runs(head):
        if r.get("conclusion") == "cancelled":
            continue
        if r.get("status") == "completed":
            jobs = gh_json(f"repos/{REPO}/actions/runs/{r['id']}/jobs?per_page=100").get("jobs", [])
            by = {j.get("name"): j.get("conclusion") for j in jobs}
            if r.get("conclusion") == "success":
                if not all(by.get(name) == "success" for name in REQUIRED):
                    continue
            elif (any(c == "success" for n, c in by.items() if (n or "").startswith("Quick checks"))
                  and any(by.get(name) == "skipped" for name in REQUIRED)):
                continue
        out.append(r)
    return out


def launch(branch, head):
    gh("-X", "POST", f"repos/{REPO}/actions/workflows/ci.yml/dispatches", "-f", f"ref={branch}")
    say(f"CI lancée sur {branch} ({head[:9]})")
    end = time.time() + APPEAR_S
    while True:
        if packet_runs(head):
            return
        if time.time() >= end:
            raise Stop(3, f"la CI de {head[:9]} n'est pas apparue {int(APPEAR_S // 60)} min après son lancement : regarder Actions")
        time.sleep(min(PAUSE, 15))


def wait_and_verdict(head):
    """ci-attente.sh: (exit code, its lines)."""
    r = subprocess.run(["bash", os.path.join(HERE, "ci-attente.sh"), head], capture_output=True, text=True,
                       env=dict(os.environ, PS_PAQUET_RACINE=ROOT))
    return r.returncode, (r.stdout + r.stderr).strip()


def preflight():
    """(green?, its last lines)."""
    custom = os.environ.get("PS_ENTREE_PREVOL")
    if custom:
        steps = [("pré-vol", ["bash", "-c", custom])]
    else:
        with open(os.path.join(ROOT, "scripts/bench/garde-classes.txt"), encoding="utf-8") as f:
            classes = [line.strip() for line in f if line.strip() and not line.startswith("#")]
        tests = [a for c in classes for a in ("--tests", c)]
        steps = [("contrôles rapides de la CI", ["bash", "scripts/ci/controles-rapides.sh"]),
                 ("garde transverse", ["bash", "scripts/bench/garde-transverse.sh"]),
                 (":project-model:test", ["bash", "scripts/bench/gradle-file.sh", ":project-model:test"]),
                 (f"les {len(classes)} classes de garde-classes.txt",
                  ["bash", "scripts/bench/gradle-file.sh", ":app:testDebugUnitTest", *tests, "--continue"])]
    for name, cmd in steps:
        t = time.time()
        r = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True)
        if r.returncode != 0:
            lines = (r.stdout + r.stderr).strip().splitlines()
            red = [line for line in lines if "ROUGE" in line or line.rstrip().endswith("FAILED")]
            return False, f"{name} (code {r.returncode})\n" + "\n".join((red or lines)[-25:])
        say(f"pré-vol : {name} vert ({int((time.time() - t) // 60)} min)")
    return True, ""


def night(launch_it=True):
    """The night's real use on the integration: launched once a day at most, its last result said. True unless the
    last finished night is red."""
    tip = git("rev-parse", "-q", "--verify", f"origin/{INTEGRATION}^{{commit}}")
    try:
        runs = gh_json(f"repos/{REPO}/actions/workflows/nightly.yml/runs?branch={INTEGRATION}&per_page=20").get("workflow_runs", [])
    except Unread as e:
        say(f"nuit non lue ({e})")
        return True
    today = os.environ.get("PS_PAQUET_DATE") or datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%d")
    runs.sort(key=lambda r: -(r.get("run_number") or 0))
    done = [r for r in runs if r.get("status") == "completed" and r.get("conclusion") != "cancelled"]
    going = [r for r in runs if r.get("status") != "completed"]
    if launch_it and tip:
        if any((r.get("created_at") or "")[:10] == today for r in runs):
            say("nuit : déjà lancée aujourd'hui, pas de second passage")
        elif any(r.get("head_sha") == tip for r in runs if r.get("conclusion") != "cancelled"):
            say(f"nuit : la tête de l'intégration ({tip[:9]}) est déjà jouée, rien à relancer")
        else:
            try:
                gh("-X", "POST", f"repos/{REPO}/actions/workflows/nightly.yml/dispatches", "-f", f"ref={INTEGRATION}")
                say(f"nuit : « Nightly real use » lancée sur {INTEGRATION} ({tip[:9]})")
            except Unread as e:
                say(f"nuit : lancement refusé ({e})")
    if going:
        say(f"nuit : passage {going[0].get('run_number')} en cours")
    if not done:
        say("nuit : aucun passage fini sur l'intégration")
        return True
    last = done[0]
    where = f"passage {last.get('run_number')}, {(last.get('head_sha') or '')[:9]}"
    if last.get("conclusion") == "success":
        say(f"nuit verte ({where})")
        return True
    say(f"nuit ROUGE ({where}) : à écrire dans « Ce qui n'est pas vert »")
    return False


def entry(branch, together):
    if os.environ.get("PS_ENTREE_SANS_FETCH") != "1":
        r = subprocess.run(["git", "-C", ROOT, "fetch", "-q", "origin", INTEGRATION, branch], capture_output=True, text=True)
        if r.returncode != 0:
            raise Stop(2, f"REFUSÉ : origin ne donne pas {INTEGRATION} et {branch} ({(r.stderr.strip().splitlines() or ['git fetch'])[-1]}).")
    head = git("rev-parse", "-q", "--verify", f"origin/{branch}^{{commit}}")
    if not head:
        raise Stop(2, f"REFUSÉ : la branche {branch} n'est pas poussée (origin/{branch} introuvable).")
    base = git("rev-parse", "-q", "--verify", f"origin/{INTEGRATION}^{{commit}}")
    if not base:
        raise Stop(2, f"REFUSÉ : origin/{INTEGRATION} introuvable (PS_INTEGRATION ?).")
    if subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", base, head]).returncode != 0:
        raise Stop(2, f"REFUSÉ : le paquet ne contient pas la tête de l'intégration ({base[:9]}) : y fusionner l'intégration, pousser, relancer.")
    if git("rev-parse", "HEAD") != head:
        raise Stop(2, f"REFUSÉ : l'atelier n'est pas sur la tête poussée du paquet ({head[:9]}) : le pré-vol jouerait autre chose que ce que la CI jouera.")
    dirty = [line for line in (git("status", "--porcelain", "--untracked-files=no") or "").splitlines()
             if line[3:] not in ("docs/audits/ultra/EN-COURS.md", "docs/audits/registre-echecs.tsv")]
    if dirty:
        raise Stop(2, f"REFUSÉ : l'atelier a des changements non commités ({dirty[0][3:]}).")

    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "..", "ci", "etendue.py"), "--root", ROOT, "preuve", base, "--repo", REPO],
                       capture_output=True, text=True, env=dict(os.environ, GITHUB_TOKEN=""))
    proof = r.stdout.strip() or r.stderr.strip()[-300:]
    if r.returncode == 1:
        raise Stop(2, f"REFUSÉ : base rouge : {proof}. Rien n'entre sur une base rouge : réparer l'intégration d'abord.")
    if r.returncode == 4 or r.returncode not in (0, 3):
        raise Stop(4, f"GitHub illisible : la base n'est pas lue ({proof}). Rien n'est lancé.")
    say(f"base {base[:9]} : {proof}" + (" ; on continue, la CI du paquet la jouera" if r.returncode == 3 else ""))

    launched = False
    if together and not packet_runs(head):
        launch(branch, head)
        launched = True
    green, lines = preflight()
    if not green:
        if together:
            for run in ci_runs(head):
                if run.get("status") != "completed":
                    try:
                        gh("-X", "POST", f"repos/{REPO}/actions/runs/{run['id']}/cancel")
                        say(f"CI {run.get('run_number')} annulée")
                    except Unread as e:
                        say(f"CI {run.get('run_number')} non annulée ({e})")
        raise Stop(1, f"ROUGE : pré-vol rouge, pas de CI : {lines}")

    code, out, reran = 1, "", None
    for _ in range(2):
        if not packet_runs(head):
            if launched:
                break
            launch(branch, head)
            launched = True
        code, out = wait_and_verdict(head)
        if code != 1 or packet_runs(head):
            break
        # only a light or a « tests » run was there: it is not the packet's CI, the full one is launched
    if code == 1:
        red = [r for r in packet_runs(head) if r.get("status") == "completed" and r.get("conclusion") in RED]
        if red:
            run = max(red, key=lambda r: r.get("run_number") or 0)
            attempt = run.get("run_attempt") or 1
            if attempt == 1:
                first = out
                gh("-X", "POST", f"repos/{REPO}/actions/runs/{run['id']}/rerun-failed-jobs")
                say(f"CI {run.get('run_number')} rouge, une seule relance de ses jobs rouges : {first.splitlines()[-1] if first else ''}")
                end = time.time() + APPEAR_S
                while time.time() < end:
                    now = gh_json(f"repos/{REPO}/actions/runs/{run['id']}")
                    if (now.get("run_attempt") or 1) > attempt or now.get("status") != "completed":
                        break
                    time.sleep(min(PAUSE, 15))
                code, out = wait_and_verdict(head)
                reran = (run.get("run_number"), first)
            else:
                say(f"CI {run.get('run_number')} déjà relancée une fois ({attempt} passages) : pas de seconde relance")
    print(out, flush=True)
    minutes = int((time.time() - START) // 60)
    if code == 0 and reran:
        m = re.search(r"rouge \((.*?)\)", reran[1])
        say(f"CI {reran[0]} verte à la relance : test instable ({m.group(1) if m else 'job à lire dans Actions'}) : une ligne dans docs/audits/ultra/INSTABLES.md")
    health = os.path.join(HERE, "..", "ci", "sante-file.py")
    if os.path.isfile(health):
        h = subprocess.run([sys.executable, "-I", health, "--court", "--repo", REPO], capture_output=True, text=True, cwd=ROOT,
                           env=dict(os.environ, GITHUB_TOKEN=""))
        if h.stdout.strip():
            print(h.stdout.strip(), flush=True)
    night()
    if code == 0:
        say(f"VERT : {branch} ({head[:9]}) peut entrer, en {minutes} min")
        # The entry merge the integration's guard accepts without a pardon (scripts/bench/garde-integration.sh): it
        # names the package and its green CI, and brings exactly this head.
        greens = [r.get("run_number") for r in packet_runs(head) if r.get("conclusion") == "success" and r.get("run_number")]
        if greens:
            say(f'à fusionner ainsi dans l\'intégration : git merge --no-ff -m "Merge package {branch} {head[:9]} '
                f'(CI {max(greens)} green) into integration [skip ci]" {head[:9]}')
    elif code == 1:
        say(f"ROUGE : {branch} ({head[:9]}) n'entre pas, en {minutes} min ; l'extrait : scripts/bench/ci-rouge.sh")
    return code


def main():
    global REPO
    args = list(ARGS)
    together = "--ensemble" in args
    night_only = "--nuit" in args
    args = [a for a in args if a not in ("--ensemble", "--nuit")]
    if any(a.startswith("-") for a in args) or len(args) != (0 if night_only else 1):
        print("usage : entree-paquet.sh [--ensemble] <branche du paquet> | entree-paquet.sh --nuit", file=sys.stderr)
        return 2
    url = git("remote", "get-url", "origin") or ""
    REPO = re.sub(r"\.git$", "", re.sub(r".*github\.com[:/]", "", url))
    if not REPO:
        print("entree-paquet : pas de dépôt GitHub (remote origin)", file=sys.stderr)
        return 4
    try:
        if night_only:
            if os.environ.get("PS_ENTREE_SANS_FETCH") != "1":
                subprocess.run(["git", "-C", ROOT, "fetch", "-q", "origin", INTEGRATION], capture_output=True)
            return 0 if night() else 1
        return entry(args[0], together)
    except Stop as e:
        print(e.text if e.text.startswith("REFUSÉ") else f"entree-paquet : {e.text}", file=sys.stderr, flush=True)
        return e.code
    except Unread as e:
        print(f"entree-paquet : GitHub illisible ({e}) : rien n'est vert", file=sys.stderr, flush=True)
        return 4


REPO = ""
sys.exit(main())
PY
