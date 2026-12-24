#!/usr/bin/env bash
# Tour 6, lot « stable »: the red unit tests of a CI run, each with its place in the run.
#   scripts/bench/ci-rouge.sh <run id>            (downloads the run's « unit-test-reports » artifact with gh)
#   scripts/bench/ci-rouge.sh --dossier <dir>     (an artifact already downloaded and unzipped: its JUnit XML files)
# For each red test: its message (first line), the rank of its class in the run (the classes ordered by the timestamps
# of their JUnit XML, i.e. the order they ran in the one test process), the three classes run just before it (a red
# test is often another class's leftover: BenchPristine names what was left), and its duration.
# Lot « ci-rapide »: the tests run in shards, one process each, and the artifact holds one folder « shard-k » per shard:
# rank and neighbours are then those of the test's own shard, named on a line « lot ». Without such folders, one process.
# A test played again (lot REP-BANC-FUSION): « INSTABLE » = red, then green on its rerun, in the same job or at a later
# attempt (« Rerun failed jobs »: the shards' own artifacts, kept 3 days); « ROUGE » = a true red, among them a test
# red, then skipped or absent. An attempt that cannot be read is said, and clears nothing. The verdicts are the CI's
# (scripts/ci/tests-relances.py). --dossier reads the attempts from the folders' names (« tests-shard-3-essai-2 »).
# Beyond the app's reports (lot REP-BANC-RESTES, CI-SONS), a run read with gh also gives: the jobs « Sound benches (…) »,
# with the red step and its cause taken from the job's log; :project-model:test at the first attempt (its results are in
# « tests-shard-1-essai-1 » only, kept 3 days). What is not read is said: another red job, a log or a list out of reach.
# Exit 0 when the reports were read (red tests or not), or when the run is red elsewhere than in its unit tests;
# 2 on a missing artifact or folder.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
dir=""
tries=""      # the attempts' own artifacts, one folder each
note=""       # why a later attempt is not read
missing=""    # why the app's reports are not there
repo="" run=""
case "${1:-}" in
  --dossier)
    dir="${2:-}"
    [ -n "$dir" ] && [ -d "$dir" ] || { echo "ci-rouge: no folder « ${2:-} »" >&2; exit 2; }
    ;;
  ""|-h|--help)
    sed -n '2,18p' "$0" | sed 's/^# \{0,1\}//'
    exit 2
    ;;
  *)
    run="$1"
    root="$(cd "$(dirname "$0")/../.." && pwd)"
    repo="$(git -C "$root" remote get-url origin | sed -E 's#.*github.com[:/]##; s#\.git$##')"
    tmp="$(mktemp -d)"
    trap 'rm -rf "$tmp"' EXIT
    dir="$tmp/last" tries="$tmp/tries"
    mkdir "$dir" "$tries"
    if ! gh run download "$run" -R "$repo" -n unit-test-reports -D "$dir" >/dev/null 2>&1; then
      missing="no « unit-test-reports » artifact for run $run (green run, gh not signed in, or expired): try --dossier"
    fi
    # Each red attempt's reports (the bare name holds the last one's only), and the shards of the later attempts.
    if why="$(gh run download "$run" -R "$repo" -p 'unit-test-reports-essai-*' -p 'tests-shard-*-essai-[2-9]*' \
        -p 'tests-shard-*-essai-1[0-9]*' -D "$tries" 2>&1 >/dev/null)"; then
      if compgen -G "$tries/*-essai-*" >/dev/null; then
        attempts="$(gh api "repos/$repo/actions/runs/$run" --jq .run_attempt 2>/dev/null || true)"
        case "$attempts" in
          ""|*[!0-9]*) note="relances : nombre de tentatives inconnu ; un rouge sans vert lu reste un rouge" ;;
          *) if [ "$attempts" -gt 1 ] && ! compgen -G "$tries/*-essai-$attempts" >/dev/null; then
               note="tentative $attempts : aucun résultat lu (en cours, ou artefact expiré) ; un rouge sans vert lu reste un rouge"
             fi ;;
        esac
      fi
    elif [[ "$why" != *"no artifact matches"* ]]; then
      note="relances : pas lues (${why%%$'\n'*}) ; un rouge sans vert lu reste un rouge"
    else
      # A run from before the numbered artifacts: its reds may be those of an attempt that a later one made green.
      attempts="$(gh api "repos/$repo/actions/runs/$run" --jq .run_attempt 2>/dev/null || true)"
      case "$attempts" in
        ""|1|*[!0-9]*) ;;
        *) note="$attempts tentatives sans numéro dans leurs artefacts : un rouge ci-dessous a pu passer au vert à la relance" ;;
      esac
    fi
    # The first attempt's :project-model:test: apart, so that it changes nothing to what is said above of the attempts.
    gh run download "$run" -R "$repo" -p tests-shard-1-essai-1 -D "$tries" >/dev/null 2>&1 || true
    ;;
esac
# Not exec: the EXIT trap above removes a downloaded artifact (review M8); the reading's exit code is kept.
status=0
python3 -I - "$here/../ci/tests-relances.py" "$note" "$dir" "$tries" "$repo" "$run" "$missing" <<'PY' || status=$?
import glob, importlib.util, json, os, re, subprocess, sys, xml.etree.ElementTree as ET

spec = importlib.util.spec_from_file_location("relances", sys.argv[1])
relances = importlib.util.module_from_spec(spec)
spec.loader.exec_module(relances)
note, last, tries, repo, run, missing = sys.argv[2:8]
MODEL = os.sep + "project-model" + os.sep
PLACE = re.compile(r"(?:tests-shard-(\d+)-essai-(\d+)|(?:tests-)?shard-(\d+)|unit-test-reports-essai-(\d+))")


def read(root):
    """[(attempt, shard, folder, suite)] of every report under [root]; 0 when the path does not say."""
    found = []
    for d, _, files in os.walk(root):
        shard = attempt = 0
        for part in os.path.relpath(d, root).split(os.sep):
            m = PLACE.fullmatch(part)
            if m:
                shard = int(m.group(1) or m.group(3) or shard)
                attempt = int(m.group(2) or m.group(4) or attempt)
        for f in files:
            if f.startswith("TEST-") and f.endswith(".xml"):
                try:
                    found.append((attempt, shard, d, ET.parse(os.path.join(d, f)).getroot()))
                except ET.ParseError as e:
                    print(f"? {f}: unreadable ({e})")
    return found


def gh(path):
    """(the answer, why there is none) of one read of GitHub's API."""
    try:
        r = subprocess.run(["gh", "api", path], capture_output=True, text=True, errors="replace", timeout=120)
    except (OSError, subprocess.TimeoutExpired) as e:
        return None, str(e)[:200]
    return (r.stdout, "") if r.returncode == 0 else (None, ((r.stderr or r.stdout).strip().splitlines() or ["?"])[0][:200])


def run_jobs():
    """(every job of every attempt, why they are not read)."""
    jobs, page = [], 1
    while True:
        text, why = gh(f"repos/{repo}/actions/runs/{run}/jobs?filter=all&per_page=100&page={page}")
        if text is None:
            return None, why
        try:
            found = json.loads(text)["jobs"]
        except (ValueError, KeyError, TypeError):
            return None, "réponse illisible"
        jobs += found
        if len(found) < 100:
            return jobs, ""
        page += 1


# What the benches print of a failure: a test, a listening alert, a hard limit, the soak, the M4A.
CAUSE = re.compile(r"^(?!> Task |BUILD )[^|]*\bFAILED\b|\*\*à voir\*\*|^FLAG |^hard limit broken|cross-check failed|"
                   r"\*\*Écart trop grand|ÉCHEC|UNREADABLE|^\s+\S+(Error|Exception)\b|^- \*\*|^##\[error\](?!Process completed)")


def cause(job):
    """The red step's own lines in the job's log: the ones that name a failure, else its last ones."""
    text, why = gh(f"repos/{repo}/actions/jobs/{job['id']}/logs")
    if text is None:
        return [f"  journal : pas lu ({why})"]
    rows = [re.sub(r"^\ufeff?\d{4}-\d\d-\d\dT\S+ ", "", row).rstrip() for row in text.splitlines()]
    end = next((i for i, row in enumerate(rows) if row.startswith("##[error]")), None)
    if end is None:
        return ["  journal : lu, sans ligne d'erreur"]
    start = max((i for i in range(end) if rows[i].startswith("##[group]Run ")), default=0)
    stop = next((i for i in range(end, len(rows)) if rows[i].startswith(("##[group]Run ", "##[error]Process completed"))), len(rows))
    step = [row for row in rows[start:stop] if row.strip()]
    named = list(dict.fromkeys(row for row in step if CAUSE.search(row)))
    shown = named[:12] or step[-5:]
    more = [f"  … et {len(named) - 12} autre(s) ligne(s)"] if len(named) > 12 else []
    return ["  journal : " + ("ce que l'étape nomme" if named else "aucune cause reconnue ; ses dernières lignes")] + ["    " + row.strip()[:300] for row in shown] + more


def step_of(job):
    return next((s.get("name", "?") for s in job.get("steps") or [] if is_red_job(s)), "inconnue")


def is_red_job(job):
    return job.get("conclusion") not in (None, "success", "skipped", "neutral")


def jobs_told(red_shards):
    """Tells the red jobs the reports do not hold; True when the run is red there, and in no unit test job."""
    if not run:
        print("bancs de son : pas lus (--dossier ne lit que des rapports de tests)")
        return False
    jobs, why = run_jobs()
    if jobs is None:
        print(f"jobs du passage : pas lus ({why})")
        print("bancs de son : pas lus")
        return False
    names = {}
    for job in sorted(jobs, key=lambda j: j.get("run_attempt") or 1):
        names.setdefault(job["name"], []).append(job)
    red = again = sound = 0
    others, units, waiting = [], False, []
    for name, played in names.items():
        end, bad = played[-1], [j for j in played if is_red_job(j)]
        now = end.get("run_attempt") or 1
        heard = name.startswith("Sound benches")
        sound += heard
        if heard and end.get("conclusion") is None:
            waiting.append(name)
        if not bad:
            continue
        worst, green = bad[-1], end.get("conclusion") == "success"
        shard = re.match(r"Unit tests \(shard (\d+)/", name)
        if heard:
            how = f"tentative {worst.get('run_attempt') or 1}"
            if worst["conclusion"] != "failure":
                how += f", arrêté : {worst['conclusion']}"
            if green:
                how += f", puis vert à la tentative {now}"
            elif worst is not end:
                how += f", {'pas fini' if end.get('conclusion') is None else 'sauté'} à la tentative {now}"
            print(f"{'INSTABLE' if green else 'ROUGE'} job « {name} » ({how})")
            print(f"  étape   : {step_of(worst)}")
            print("\n".join(cause(worst)))
            again += green
            red += not green
        elif green:
            continue
        elif shard or name.startswith("Build, unit tests"):
            units = True
            # Red with a red test told above: nothing to add. Without one, its reports do not explain it.
            if not (int(shard.group(1)) in red_shards if shard else red_shards):
                others.append((name, step_of(worst)))
        else:
            others.append((name, step_of(worst)))
    for name, step in others:
        print(f"autre job rouge, pas lu ici : « {name} » (étape : {step})")
    if waiting:
        print("bancs de son pas finis : " + ", ".join(f"« {n} »" for n in waiting))
    print(f"bancs de son : {red} job(s) rouge(s) sur {sound}" + (f" ; {again} rouge(s) puis vert(s) à la relance" if again else ""))
    return bool(red or again or others) and not units


# The bare-named artifact is a copy of the last red attempt's: read only when no attempt is there under its own name.
suites = []
for path in sorted(glob.glob(os.path.join(tries, "*-essai-*"))) if tries else []:
    # Of the first shard's first attempt, :project-model:test only: its app reds are in the job « build »'s reports.
    only = MODEL if os.path.basename(path) == "tests-shard-1-essai-1" else ""
    suites += [(a, k, d, s) for a, k, d, s in read(tries) if (d == path or d.startswith(path + os.sep)) and only in d]
if not any("unit-test-reports-essai-" in d for _a, _k, d, _s in suites):
    first = 1 if tries and all(a <= 1 for a, _k, _d, _s in suites) else 0   # a single attempt: the copy is its own
    suites += [(a or first, k, d, s) for a, k, d, s in read(last)]
if not suites and not missing:
    print(f"ci-rouge: no JUnit XML (TEST-*.xml) under {last}", file=sys.stderr)
    sys.exit(2)
# One process (per shard) runs the classes one after the other: the timestamp of each class's report is its start.
suites.sort(key=lambda t: (t[0], t[1], t[2], t[3].get("timestamp", ""), t[3].get("name", "")))
ran, cases, kept = {}, [], {}   # folder -> its classes; every case, in order; (shard, attempt) -> {test: verdict}
for a, k, d, s in suites:
    ran.setdefault(d, []).append(s.get("name", "?"))
    verdicts = kept.setdefault((k, a), {})
    for c in s.iter("testcase"):
        test = f"{c.get('classname') or s.get('name')}#{c.get('name')}"
        now = "rouge" if relances.is_red(c) else None if c.find("skipped") is not None else "vert"
        if verdicts.get(test) != "rouge":
            verdicts[test] = now
        cases.append((a, k, d, len(ran[d]), s, c, test))
final = {}  # shard -> its last attempt read
for k, a in kept:
    final[k] = max(a, final.get(k, 0))

told = {}   # (shard, test) -> (red?, lines): a test red at two attempts is told once, as the last one saw it
for a, k, d, rank, s, c, test in cases:
    half = relances.first_message(c)    # red, then played again in the same job
    if not relances.is_red(c) and half is None:
        continue
    end = final[k]
    if not relances.is_red(c) and c.find("skipped") is None:
        if a != end and told.get((k, test), (False,))[0]:
            continue    # red at an older attempt, and not green at the last one: this green in between clears nothing
        now, how = "vert", "rouge puis vert à la relance (dans le même job)"
    elif a == end:
        now, how = "rouge", "" if relances.is_red(c) else "rouge puis sauté à sa relance : toujours un rouge"
    else:
        now, how = relances.replays(test, kept[(k, end)]), f"rouge puis vert à la relance (tentative {end})"
    if now is None:
        how = f"rouge à la tentative {a or 1}, puis sauté ou absent à la tentative {end} : toujours un rouge"
    elif now == "rouge" and a != end:
        how = f"rouge à la tentative {a or 1}, et encore à la tentative {end}"
    bad = c.find("failure")
    if bad is None:
        bad = c.find("error")
    msg = [half] if bad is None else (bad.get("message") or (bad.text or "").strip()).splitlines()
    names = ran[d]
    before = names[max(0, rank - 4):rank - 1]
    lines = [f"{'INSTABLE' if now == 'vert' else 'ROUGE'} {s.get('name')}#{c.get('name')} ({c.get('time', '?')} s)",
             f"  message : {(msg[0] if msg else '?')[:400]}"]
    if how:
        lines.append(f"  relance : {how}")
    if k:
        lines.append(f"  lot     : {k} (job « Unit tests (shard {k}/…) »)")
    lines.append(f"  rang    : classe {rank}/{len(names)}, partie à {s.get('timestamp', '?')}")
    lines.append(f"  avant   : {' > '.join(before) if before else '(aucune : première classe)'}")
    told[(k, test)] = (now != "vert", lines)
for _red, lines in sorted(told.values(), key=lambda t: not t[0]):   # the true reds first
    print("\n".join(lines))
if note:
    print(note)
if not any(MODEL in d + os.sep and a <= 1 for a, _k, d, _s in suites):
    print("project-model : pas lu à la tentative 1 (ses résultats sont dans « tests-shard-1-essai-1 », gardé 3 jours)")
elsewhere = jobs_told({k for (k, _t), (r, _l) in told.items() if r})
if missing:
    if not elsewhere:
        print(f"ci-rouge: {missing}", file=sys.stderr)
        sys.exit(2)
    print("aucun rapport de tests de l'appli : pas d'artefact « unit-test-reports » (aucun rouge dans ses tests, ou artefact expiré)")
red = sum(1 for r, _lines in told.values() if r)
again = len(told) - red
print(f"{red} test(s) rouge(s), {len({s.get('name') for _a, _k, _d, s in suites})} classes lues"
      + (f" ; {again} test(s) rouge(s) puis vert(s) à la relance" if again else ""))
PY
exit "$status"
