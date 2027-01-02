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
#
# Wide gate (lot REP-BANC-PORTE-LARGE), for a packet opened by scripts/bench/porte-paquet.sh --large:
#   scripts/bench/entree-paquet.sh --morceaux <packet>            the pieces of its gate, with the command of each
#   scripts/bench/entree-paquet.sh --morceau <piece> <packet>     plays one, on any machine whose workshop is on the
#                                                                 packet's pushed head; exit 0 green, 1 red, 2 refused
#   scripts/bench/entree-paquet.sh --large <packet>               the entry: step 1 is the reading of the stamps
# A piece leaves its stamp (scripts/bench/tampon.sh morceau-ecris) on the branch eq/porte/<packet>/<piece>, a commit that
# holds nothing else. --large plays nothing: every piece expected must be green on this very code, and have played the very
# list expected; else each fault is named (« REFUSÉ : … », exit 2, or 1 when a piece is red) and no CI is launched. The
# pieces: rejeux-1…n (18 replays at most each, with one self-test), filtres (the zones' test filters), traces (after
# those: the portal's traces, pushed on the packet), prevol-garde, prevol-modele, prevol-classes, and prevol-controles,
# last, on the final head (it reads docs/). A later commit of notes alone keeps the other pieces, unless a replay or a
# document that a Gradle test (or, for the replays, the self-test) reads changed.
# Code of the packet that came by no zone and not by the integration is refused, unless the packet's card says why:
# « correction: <sha> <raison> », a line written by hand in docs/audits/ultra/portes/<packet>.txt.
# Exit: 0 green; 1 red (pre-flight, CI after its one rerun, judge, screenshots; with --nuit, a red night); 2 refused or
# usage; 3 the CI did not appear or is still running after PS_CI_ATTENTE_MAX minutes; 4 GitHub could not be read.
# « traces » stopped before its end (SIGTERM, Ctrl-C, terminal closed) puts the workshop back by itself; killed, or on a
# machine that stopped, the next --morceau or --large does it first, from the mark left in the git folder
# (porte-traces.json), after a copy of what it takes away (porte-traces-<date>/, in the git folder too).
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
import contextlib
import datetime
import fcntl
import glob
import hashlib
import json
import os
import re
import shlex
import shutil
import signal
import subprocess
import sys
import tarfile
import tempfile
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


GIT = ("git", "-C", ROOT, "-c", "core.quotePath=false")  # (else « docs/relevé.md » is written with quotes: no longer in docs/)


def git(*args):
    r = subprocess.run([*GIT, *args], capture_output=True, text=True, errors="replace")
    return r.stdout.strip() if r.returncode == 0 else None


def read_git(what, *args, none=()):
    """git's answer, or a refusal: a git that fails is never read as « nothing there ». none: exit codes that say so."""
    r = subprocess.run([*GIT, *args], capture_output=True, text=True, errors="replace")
    if r.returncode != 0 and r.returncode not in none:
        raise Stop(2, f"REFUSÉ : git n'a pas pu lire {what} ({(r.stderr.strip().splitlines() or [f'code {r.returncode}'])[-1]}).")
    return r.stdout.strip()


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


def preflight_steps(text):
    """[(piece of the wide gate, name, command)]: the pre-flight's one list, for one machine or several."""
    classes = [line.strip() for line in text.splitlines() if line.strip() and not line.startswith("#")]
    tests = [a for c in classes for a in ("--tests", c)]
    return [("prevol-controles", "contrôles rapides de la CI", ["bash", "scripts/ci/controles-rapides.sh"]),
            ("prevol-garde", "garde transverse", ["bash", "scripts/bench/garde-transverse.sh"]),
            ("prevol-modele", ":project-model:test", ["bash", "scripts/bench/gradle-file.sh", ":project-model:test"]),
            ("prevol-classes", f"les {len(classes)} classes de garde-classes.txt",
             ["bash", "scripts/bench/gradle-file.sh", ":app:testDebugUnitTest", *tests, "--continue"])]


def last_lines(text, *also):
    lines = text.strip().splitlines()
    red = [line for line in lines if "ROUGE" in line or line.startswith(also) or line.rstrip().endswith("FAILED")]
    return "\n".join((red or lines)[-25:])


def preflight():
    """(green?, its last lines)."""
    custom = os.environ.get("PS_ENTREE_PREVOL")
    if custom:
        steps = [("pré-vol", ["bash", "-c", custom])]
    else:
        with open(os.path.join(ROOT, "scripts/bench/garde-classes.txt"), encoding="utf-8") as f:
            steps = [(name, cmd) for _, name, cmd in preflight_steps(f.read())]
    for name, cmd in steps:
        t = time.time()
        r = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True)
        if r.returncode != 0:
            return False, f"{name} (code {r.returncode})\n" + last_lines(r.stdout + r.stderr)
        say(f"pré-vol : {name} vert ({int((time.time() - t) // 60)} min)")
    return True, ""


# --- The wide gate -----------------------------------------------------------------------------------------------------
REPLAYS = "docs/audits/ultra/rejeux"
BATCH = 18  # one self-test (about 20 min) serves them all: a second piece pays another one
TRACES = "traces"
PORTAL = ["bash", "scripts/bench/fusion-equipes.sh"]
PROOFS = ("selftest.ok", "selftest-resume.txt", "selftest-chantier.txt")
GRADLE_RED, JUNIT = "selftest-gradle-echecs.txt", "junit.tar.gz"
# The repository's real documents that the self-test's own Python tests read (corrections.tsv, read too, is left out: the
# portal's traces write it).
SELFTEST_READS = ("docs/audits/ultra/verdicts.tsv", "docs/audits/ultra/carte-ecrans.tsv", "docs/AIDE-FUSIONS-TESTS.md",
                  "docs/audits/GABARIT-RAPPORT-TESTEUR.md", "docs/audits/ultra/tour-5-",
                  "docs/audits/ultra/tour-6-portail3-rapport.md")
# The gate's own knobs that change where a step waits, never what it plays (PS_TOY_: the tests' stand-ins). Every other
# PS_ variable is taken out of a piece's environment.
KEPT = ("PS_GRADLE_LOCK", "PS_MEM_MIN_GB", "PS_STALL_MIN", "PS_SILENT_MAX_MIN", "PS_SELFTEST_LOAD", "PS_INTEGRATION", "PS_PAQUET_DATE", "PS_TOY_")


def slug(branch):
    return re.sub(r"^eq/", "", branch)


def card_path(branch):
    return f"docs/audits/ultra/portes/{slug(branch)}.txt"


def stamp_ref(branch, piece):
    return f"eq/porte/{slug(branch)}/{piece}"


def read_card(rev, branch):
    """The packet's card at that commit: {"zones": [(tour, zone, merge)], "filtres": [(tour, zone, filter)],
    "corrections": [(sha, reason)]}."""
    text = git("show", f"{rev}:{card_path(branch)}")
    if text is None:
        raise Stop(2, f"REFUSÉ : le paquet n'a pas de fiche ({card_path(branch)}) : l'ouvrir par scripts/bench/porte-paquet.sh --large {branch} <tour> <zones>.")
    lines = [line for line in text.splitlines() if line.strip() and not line.startswith("#")]
    odd = [line for line in lines if not re.match(r"(paquet|depart|zone|filtre|correction): \S", line)]
    if odd:
        raise Stop(2, f"REFUSÉ : la fiche {card_path(branch)} a une ligne qui ne se lit pas (« {odd[0]} »).")
    rows = [line.split(": ", 1) for line in lines]
    card = {"zones": [tuple(v.split()) for k, v in rows if k == "zone"],
            "filtres": [tuple(v.split(" ", 2)) for k, v in rows if k == "filtre"],
            "corrections": [tuple(v.split(" ", 1)) for k, v in rows if k == "correction"]}
    vague = [c for c in card["corrections"] if len(c) != 2 or not re.fullmatch(r"[0-9a-f]{7,40}", c[0]) or not c[1].strip()]
    if vague:
        raise Stop(2, f"REFUSÉ : la fiche {card_path(branch)} a une correction sans son commit ou sans sa raison (« correction: {' '.join(vague[0])} »).")
    if [v for k, v in rows if k == "paquet"] != [branch] or not card["zones"] or any(len(z) != 3 for z in card["zones"] + card["filtres"]):
        raise Stop(2, f"REFUSÉ : la fiche {card_path(branch)} n'est pas celle de {branch}, ou elle est illisible.")
    return card


def replay_ids(rev):
    rows = read_git("les rejeux", "ls-tree", f"{rev}:{REPLAYS}").splitlines()
    return sorted(name for meta, name in (r.split("\t", 1) for r in rows) if meta.split()[1] == "tree" and not name.startswith("_"))


def replay_pieces(ids):
    n = -(-len(ids) // BATCH)
    return [(f"rejeux-{i + 1}", [["bash", "scripts/bench/rejeu-defauts.sh", *ids[i * len(ids) // n:(i + 1) * len(ids) // n]]]) for i in range(n)]


def preflight_pieces(rev):
    return [(piece, [cmd]) for piece, _, cmd in preflight_steps(read_git("garde-classes.txt", "show", f"{rev}:scripts/bench/garde-classes.txt"))]


def pieces_of(rev, card):
    """{piece: its commands}, in the order to play them on one machine."""
    ids = replay_ids(rev)
    if not ids:
        raise Stop(2, f"REFUSÉ : aucun rejeu lu dans {REPLAYS}.")
    out = replay_pieces(ids)
    union = list(dict.fromkeys(f for _, _, f in card["filtres"]))
    if union:
        out.append(("filtres", [["bash", "scripts/bench/gradle-file.sh", ":app:testDebugUnitTest", *(a for f in union for a in ("--tests", f))]]))
    out.append((TRACES, [[*PORTAL, tour, *dict.fromkeys(z for t, z, _ in card["zones"] if t == tour)]
                         for tour in dict.fromkeys(t for t, _, _ in card["zones"])]))
    pre = preflight_pieces(rev)
    out += [p for p in pre if p[0] != "prevol-controles"] + [p for p in pre if p[0] == "prevol-controles"]
    return dict(out)


def fetch_packet(branch):
    r = subprocess.run(["git", "-C", ROOT, "fetch", "-q", "origin", f"+refs/heads/{branch}:refs/remotes/origin/{branch}"],
                       capture_output=True, text=True)
    head = git("rev-parse", "-q", "--verify", f"origin/{branch}^{{commit}}")
    if r.returncode != 0 or not head:
        raise Stop(2, f"REFUSÉ : origin ne donne pas {branch} ({(r.stderr.strip().splitlines() or ['branche introuvable'])[-1]}).")
    return head


def fetch_stamps(branch):
    r = subprocess.run(["git", "-C", ROOT, "fetch", "-q", "--prune", "origin",
                        f"+refs/heads/{stamp_ref(branch, '*')}:refs/remotes/origin/{stamp_ref(branch, '*')}"], capture_output=True, text=True)
    if r.returncode != 0:
        raise Stop(2, f"REFUSÉ : les tampons de {branch} n'ont pas pu être lus sur origin ({(r.stderr.strip().splitlines() or ['git fetch'])[-1]}).")


def clean_workshop(during=False):
    """A piece plays the pushed head and nothing else: no change, no new file (the failures' own logs aside)."""
    out = subprocess.run([*GIT, "status", "--porcelain", "--untracked-files=all"], capture_output=True, text=True, errors="replace")
    if out.returncode != 0:
        raise Stop(2, "REFUSÉ : git status a échoué dans l'atelier.")
    odd = [line[3:] for line in out.stdout.splitlines()
           if line[3:] != "docs/audits/registre-echecs.tsv" and not line[3:].startswith(REPLAYS + "/_")]
    if odd and during:
        raise Stop(2, f"REFUSÉ : l'atelier a changé pendant le morceau ({odd[0]}) : pas de tampon, le remettre propre et rejouer.")
    if odd:
        raise Stop(2, f"REFUSÉ : l'atelier a des changements ou des fichiers non commités ({odd[0]}).")


def tampon(*args):
    return subprocess.run(["bash", os.path.join(ROOT, "scripts/bench/tampon.sh"), *args], capture_output=True, text=True)


def tampon_line(verb):
    r = tampon(verb)
    if r.returncode != 0 or not r.stdout.strip():
        raise Stop(2, f"REFUSÉ : tampon.sh {verb} a échoué ({(r.stderr.strip().splitlines() or ['sans message'])[-1]}).")
    return r.stdout


def stamp_files(ref, folder):
    """Writes the files of a stamp's commit in that folder, byte for byte."""
    for row in read_git(f"le tampon {ref}", "ls-tree", ref).splitlines():
        meta, name = row.split("\t", 1)
        if meta.split()[1] == "blob":
            with open(os.path.join(folder, name), "wb") as f:
                f.write(subprocess.run(["git", "-C", ROOT, "cat-file", "blob", meta.split()[2]], capture_output=True).stdout)


def unpack(folder, lot):
    """A lot as the self-test left it, from the proofs of a stamp; False without its JUnit results."""
    for name in (*PROOFS, GRADLE_RED):
        if os.path.isfile(os.path.join(folder, name)):
            shutil.copy(os.path.join(folder, name), os.path.join(lot, name))
    try:
        with tarfile.open(os.path.join(folder, JUNIT)) as t:
            t.extractall(lot, filter="data")
    except (OSError, EOFError, tarfile.TarError):
        return False
    return os.path.isdir(os.path.join(lot, "junit"))


def replays_fault(folder, ids, code):
    """Why the proofs of a replay piece do not hold, or None."""
    def text(name):
        p = os.path.join(folder, name)
        return open(p, encoding="utf-8", errors="replace").read() if os.path.isfile(p) else ""
    held = re.findall(r"^(\S+) : oracle tenu", text("rejeux.txt"), re.M)
    lost = [i for i in ids if held.count(i) != 1]
    if lost:
        return f"rejeu(x) sans « oracle tenu » : {' '.join(lost)}"
    seal = hashlib.sha256(text("selftest-resume.txt").encode()).hexdigest()
    if not re.match(r"[1-9]\d* verts, 0 rouges,", text("selftest-resume.txt")):
        return "pas de résumé vert du self-test (selftest-resume.txt)"
    if not {f"resume: {seal}", f"code: {code}"} <= set(text("selftest.ok").splitlines()):
        return "le self-test joint n'est pas celui de ce code (selftest.ok)"
    with tempfile.TemporaryDirectory() as lot:
        if not unpack(folder, lot) or tampon("resultats", lot).returncode != 0:
            return "les résultats du self-test (junit) manquent ou ne donnent pas ce résumé vert"
    return None


def empty_filters(rev, patterns):
    """The test filters no class of that commit answers to (the opening's own check, scripts/bench/porte-paquet.sh)."""
    found = read_git("les classes de tests", "grep", "-I", "-E",
                     r"^(package |\s*((abstract|open|internal|private|public|data|sealed|final|static)\s+)*(class|object)\s+[A-Z])",
                     rev, "--", "app/src/test*/**.kt", "app/src/test*/**.java", none=(1,))
    decl = re.compile(r"^\s*(?:(?:abstract|open|internal|private|public|data|sealed|final|static)\s+)*(?:class|object)\s+([A-Z]\w*)")
    rows = [line.split(":", 2)[1:] for line in found.splitlines()]
    package = {path: text[8:].strip().rstrip(";").strip("`") + "." for path, text in rows if text.startswith("package ")}
    classes = {package.get(path, "") + m.group(1) for path, text in rows for m in [decl.match(text)] if m}

    def matches(p):
        head, _, last = p.rpartition(".")
        forms = [p] + ([head] if head and last[:1].islower() and "*" not in last else [])  # « class.method »: the class part
        regexes = [re.compile(".*".join(re.escape(x) for x in f.split("*"))) for f in forms]
        simple = p.split(".")[0] if "*" not in p and p[:1].isupper() else None
        return any(any(r.fullmatch(c) for r in regexes) or simple == c.rsplit(".", 1)[-1] for c in classes)
    return [p for p in dict.fromkeys(patterns) if not matches(p)]


def empty_words(patterns):
    return "filtre(s) de tests sans aucune classe : " + " ".join(f"« {p} »" for p in patterns)


def documents_read(rev):
    """The paths under docs/ that the Gradle tests' own sources name in a string: whole, or the start of a built one."""
    text = read_git("les documents lus par les tests", "grep", "-hoIE", r'"[^"]*docs[^"]*"', rev, "--", "*/src/test*/*", none=(1,))
    return {m.rstrip("./") for m in re.findall(r'(?<![\w-])docs(?=[/"])[\w./-]*', text)}


def piece_fault(branch, piece, cmds, head, code):
    """(why this piece does not count, is it red?), or (None, a word on it)."""
    ref = f"origin/{stamp_ref(branch, piece)}"
    if not git("rev-parse", "-q", "--verify", f"{ref}^{{commit}}"):
        return "pas joué", False
    with tempfile.TemporaryDirectory() as d:
        stamp_files(ref, d)
        r = tampon("morceau-verifie", d, branch, piece, code)
        if r.returncode != 0:
            return (r.stdout.strip() or r.stderr.strip() or "tampon illisible"), r.returncode == 3
        with open(os.path.join(d, "tampon.txt"), encoding="utf-8") as f:
            played_on = re.search(r"^tete: (\S+)$", f.read(), re.M).group(1)
        said = open(os.path.join(d, "joue.txt"), encoding="utf-8").read().splitlines() if os.path.isfile(os.path.join(d, "joue.txt")) else []
        if [line[6:] for line in said if line.startswith("joue: ")] != [shlex.join(c) for c in cmds]:
            return "n'a pas joué la liste attendue aujourd'hui : à rejouer", False
        if piece.startswith("rejeux-"):
            fault = replays_fault(d, cmds[0][2:], code)
            if fault:
                return fault, False
        took = next((line[7:] for line in said if line.startswith("duree: ")), "?")
        took += "".join(f", test de charge réglé à {line[8:]}" for line in said if line.startswith("charge: "))
        took += ", mode boost" if any(line.startswith("boost: ") for line in said) else ""
    if subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", played_on, head], capture_output=True).returncode != 0:
        return f"joué sur un commit absent du paquet ({played_on[:9]})", False
    if piece == "prevol-controles" and played_on != head:
        return f"joué avant les dernières notes ({played_on[:9]}) : à rejouer sur la tête {head[:9]}", False
    changed = read_git("les changements depuis un morceau", "diff", "--name-only", "--no-renames", played_on, head).splitlines()
    code_moved = [n for n in changed if not n.startswith("docs/")]
    if code_moved:
        return f"joué sur un autre code ({played_on[:9]}, {code_moved[0]} a changé depuis) : à rejouer sur la tête du paquet", False
    if piece.startswith("rejeux-"):
        moved = [n for n in changed if n.startswith(REPLAYS + "/") and not n.startswith(REPLAYS + "/_")]
        if moved:
            return f"un rejeu a changé depuis ({moved[0]}) : à rejouer", False
        read = [n for n in changed if n.startswith(SELFTEST_READS)]
        if read:
            return f"un document lu par le self-test a changé depuis ({read[0]}) : à rejouer", False
    elif piece != TRACES:
        read = documents_read(head)
        moved = [n for n in changed if n.startswith(tuple(read))]
        if moved:
            return f"un document lu par les tests a changé depuis ({moved[0]}) : à rejouer", False
    again = [s for s in read_git(f"l'histoire de {piece}", "log", "--first-parent", "-n", "20", "--format=%s", ref).splitlines()
             if s == stamp_subject(branch, piece, "rouge", code)]
    return None, f"vert, {took}" + (f", après {len(again)} passage(s) rouge(s) sur ce même code : une ligne dans INSTABLES.md" if again else "")


def stamp_subject(branch, piece, verdict, code):
    return f"Gate piece {piece} of {branch}: {verdict} (code {code[:12]})"


def lines_gone(branch, base, head):
    """The « zone: » and « filtre: » lines of the card's past versions that today's no longer has: a line taken off
    would take its piece off the list with it. A filter no class answers to any more may leave."""
    path = card_path(branch)
    today = set((git("show", f"{head}:{path}") or "").splitlines())
    gone = {}
    for sha in read_git("l'histoire de la fiche", "log", "--full-history", "--reverse", "--format=%H", f"{base}..{head}", "--", path).split():
        for line in (git("show", f"{sha}:{path}") or "").splitlines():
            if line.startswith(("zone: ", "filtre: ")) and line not in today:
                gone[line] = sha
    filters = [line.split(" ", 3)[-1] for line in gone if line.startswith("filtre: ")]
    empty = set(empty_filters(head, filters)) if filters else set()
    return [f"la ligne « {line} » a disparu de la fiche {path} (elle y était à {sha[:9]}) : l'y remettre"
            for line, sha in gone.items() if line.startswith("zone: ") or line.split(" ", 3)[-1] not in empty]


def replay_touched(name, before):
    """A file of a replay that was already there: taken off or changed, it proves less. (A new replay only adds.)"""
    m = re.match(re.escape(REPLAYS) + r"/([^_/][^/]*)/", name)
    return bool(m) and git("rev-parse", "-q", "--verify", f"{before}:{REPLAYS}/{m.group(1)}") is not None


def packet_faults(branch, card, base, head):
    """The card against the history: every zone of the packet is on the card, merged, and traced; no other
    code came in, save the integration's own and the corrections the card tells."""
    out = lines_gone(branch, base, head)
    known = set(card["zones"])
    merges = {m for _, _, m in card["zones"]}
    for line in read_git("l'histoire du paquet", "log", "--first-parent", "--format=%H %s", f"{base}..{head}").splitlines():
        m = re.match(r"(\w+) Merge team (\S+) of (\S+) \(audit ultra\)", line)
        if m and (m.group(3), m.group(2), m.group(1)) not in known:
            out.append(f"la zone {m.group(2)} ({m.group(3)}) est fusionnée ({m.group(1)[:9]}) sans être dans la fiche du paquet")
            continue
        sha, _, subject = line.partition(" ")
        if sha in merges:
            continue
        second = git("rev-parse", "-q", "--verify", f"{sha}^2")
        if second and subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", second, base], capture_output=True).returncode == 0:
            # The integration merged into the packet: only what the merge itself wrote (a conflict settled by hand) is new.
            moved = read_git("une fusion de l'intégration", "show", "--remerge-diff", "--format=", "--name-only", sha).splitlines()
        else:
            moved = read_git("le code d'un commit du paquet", "diff", "--name-only", "--no-renames", f"{sha}^1", sha).splitlines()
        moved = [n for n in moved if n and (not n.startswith("docs/") or replay_touched(n, f"{sha}^1"))]
        if not moved:
            continue
        if second and subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", f"{sha}^1", base], capture_output=True).returncode == 0:
            out.append(f"la fusion {sha[:9]} (« {subject} ») a mis le paquet dans l'intégration : refaire l'inverse, sur la branche "
                       "du paquet, « git merge » de l'intégration")
            continue
        why = next((reason for c, reason in card["corrections"] if sha.startswith(c)), None)
        if why:
            say(f"correction directe {sha[:9]} déclarée dans la fiche : {why}")
        else:
            out.append(f"le commit {sha[:9]} (« {subject} ») change du code ou un rejeu ({moved[0]}) sans relecture ni portail : le passer par "
                       f"une zone, ou le déclarer dans {card_path(branch)} (« correction: {sha[:9]} <raison> »)")
    none = empty_filters(head, [f for _, _, f in card["filtres"]])
    if none:
        out.append(empty_words(none))
    for tour, zone, merge in card["zones"]:
        if subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", merge, head], capture_output=True).returncode != 0:
            out.append(f"la zone {zone} ({tour}) de la fiche n'est pas dans le paquet")
        elif not traced(head, tour, zone, merge):
            out.append(f"la zone {zone} ({tour}) n'a pas ses traces du portail : morceau {TRACES} à jouer")
    return out


def traced(rev, tour, zone, merge):
    return bool(read_git("les traces du portail", "grep", "-lE", f"^fusion: *{merge}", rev, "--",
                         f"docs/audits/ultra/portail/*-{tour}-{zone}*/fusion.txt", none=(1,)))


def stamps(branch, base, head):
    """The wide gate's step 1: nothing is played, every piece expected must be green on this very code."""
    clean_workshop_but_notes()
    card = read_card(head, branch)
    fetch_stamps(branch)
    code = tampon_line("code").strip()
    faults, red = packet_faults(branch, card, base, head), False
    for piece, cmds in pieces_of(head, card).items():
        fault, more = piece_fault(branch, piece, cmds, head, code)
        if fault:
            faults.append(f"{piece} : {fault}")
            red = red or more
        else:
            say(f"morceau {piece} : {more}")
    if faults:
        raise Stop(1 if red else 2, f"REFUSÉ : la porte de {branch} ({head[:9]}) n'est pas verte, pas de CI :\n" + "\n".join("  - " + f for f in faults))


def clean_workshop_but_notes():
    odd = read_git("l'atelier", "ls-files", "-o", "--exclude-standard", "--", ".", ":!docs").splitlines()
    if odd:
        raise Stop(2, f"REFUSÉ : l'atelier a un fichier non commité ({odd[0]}) : son code n'est pas celui du paquet.")


def list_pieces(branch):
    head = fetch_packet(branch)
    pieces = pieces_of(head, read_card(head, branch))
    say(f"{branch} ({head[:9]}) : {len(pieces)} morceaux. Sur chaque machine, un clone sur cette tête, puis :")
    for piece in pieces:
        print(f"  scripts/bench/entree-paquet.sh --morceau {piece} {branch}")
    say(f"« {TRACES} » se joue après les rejeux et les filtres ; « prevol-controles » en dernier, sur la tête finale ; puis l'entrée : entree-paquet.sh --large {branch}")
    return 0


def coverage():
    """One JSON line per piece, and one for the pre-flight of a single machine: read by test_porte_large.py."""
    with open(os.path.join(ROOT, "scripts/bench/garde-classes.txt"), encoding="utf-8") as f:
        rows = [("une seule machine", [cmd for _, _, cmd in preflight_steps(f.read())])]
    for piece, cmds in rows + replay_pieces(replay_ids("HEAD")) + preflight_pieces("HEAD"):
        print(json.dumps({"morceau": piece, "commandes": cmds}, ensure_ascii=False))
    return 0


def push_stamp(branch, piece, folder, head, verdict, code):
    rows = ""
    for name in sorted(os.listdir(folder)):
        blob = git("hash-object", "-w", "--no-filters", os.path.join(folder, name))
        rows += f"100644 blob {blob}\t{name}\n"
    tree = subprocess.run(["git", "-C", ROOT, "mktree"], input=rows, capture_output=True, text=True).stdout.strip()
    ref, why = stamp_ref(branch, piece), ""
    for _ in range(4):
        fetch_stamps(branch)
        parent = git("rev-parse", "-q", "--verify", f"origin/{ref}^{{commit}}") or head
        commit = git("commit-tree", tree, "-p", parent, "-m", stamp_subject(branch, piece, verdict, code)) if tree else None
        if not commit:
            raise Stop(2, f"REFUSÉ : le tampon de {piece} n'a pas pu être commité (git config user.name ?).")
        r = subprocess.run(["git", "-C", ROOT, "push", "-q", "origin", f"{commit}:refs/heads/{ref}"], capture_output=True, text=True)
        if r.returncode == 0:
            return
        why = (r.stderr.strip().splitlines() or ["git push"])[-1]
        time.sleep(min(PAUSE, 5))
    raise Stop(2, f"REFUSÉ : le tampon de {piece} n'a pas pu être poussé sur {ref} ({why}) : le morceau est à rejouer.")


def piece_env(**more):
    env = {k: v for k, v in os.environ.items()
           if not (k.startswith(("PS_", "ORG_GRADLE_PROJECT_")) or k in ("GRADLE_ARGS", "langues")) or k.startswith(KEPT)}
    if not re.fullmatch(r"0*[1-9][0-9]*", env.get("PS_SELFTEST_LOAD", "")):  # (the self-test without its load test: not the whole piece)
        env.pop("PS_SELFTEST_LOAD", None)
    env["GRADLE_OPTS"] = (env.get("GRADLE_OPTS", "") + " -Dorg.gradle.caching=false").strip()
    return dict(env, **more)


def boost():
    return {"PS_JUGE_BOOST": "1"} if os.environ.get("PS_JUGE_BOOST") == "1" else {}


def forget_old_results():
    """The tests read documents (docs/) that Gradle does not know as their inputs: results left here by an earlier
    play would answer « up to date » for a test that never read today's text. (Its cache: piece_env, GRADLE_OPTS.)"""
    for folder in glob.glob(os.path.join(glob.escape(ROOT), "*", "build", "test-results")):
        try:
            shutil.rmtree(folder)
        except OSError as e:
            raise Stop(2, f"REFUSÉ : les anciens résultats de tests de cet atelier ne s'effacent pas ({e}).")


REGISTRY = "docs/audits/registre-echecs.tsv"


# What the portal's « traces » step writes, beside its trace folders (docs/audits/ultra/portail/): these files alone are
# ever put back by the gate; anything else that changed in the workshop is somebody's work.
WRITTEN = re.compile(r"docs/DECISIONS\.md|docs/audits/ultra/(corrections|base)\.tsv|docs/audits/ultra/portail/.+|docs/audits/ultra/sieges/"
                     r"[^/]+/(clusters\.md|clusters-complet\.md|promesses\.tsv|incidents-banc\.tsv|tableau-de-bord\.md)")
MARK, LOCK = "porte-traces.json", "porte-traces.lock"  # (in the workshop's git folder)
LOCK_S = 120  # (a gate killed leaves its portal behind, which ends by itself: the time left to it)


class Halt:
    """SIGTERM, SIGINT (Ctrl-C) and SIGHUP (terminal closed) during the traces: the piece ends by SystemExit, so that
    its work is undone. Inside « with halt: » the stop waits for the end of the block."""
    depth, asked = 0, None

    def listen(self):
        for name in ("SIGTERM", "SIGINT", "SIGHUP"):
            if name != "SIGHUP" or signal.getsignal(signal.SIGHUP) is not signal.SIG_IGN:  # (nohup keeps its meaning)
                signal.signal(getattr(signal, name), self.stop)

    def stop(self, number, _):
        self.asked = self.asked or 128 + number
        if not self.depth:
            sys.exit(self.asked)

    def __enter__(self):
        self.depth += 1

    def __exit__(self, kind, *_):
        self.depth -= 1
        if self.asked and not self.depth and kind is None:
            sys.exit(self.asked)


halt = Halt()


def in_git(name):
    return os.path.join(read_git("l'atelier", "rev-parse", "--absolute-git-dir"), name)


@contextlib.contextmanager
def traces_lock():
    """One « traces » at a time in this workshop. The portal holds the lock too: a gate killed leaves it running."""
    with open(in_git(LOCK), "a") as f:
        end, told = time.time() + LOCK_S, False
        while True:
            try:
                fcntl.flock(f, fcntl.LOCK_EX | fcntl.LOCK_NB)
                break
            except BlockingIOError:
                if time.time() >= end:
                    raise Stop(2, "REFUSÉ : des traces tournent encore dans cet atelier : attendre leur fin, puis relancer.")
                if not told:
                    say("des traces tournent encore dans cet atelier : attente de leur fin")
                told = True
                time.sleep(0.5)
        yield f


def read_mark():
    try:
        with open(in_git(MARK), encoding="utf-8") as f:
            return json.load(f)
    except FileNotFoundError:
        return None
    except (OSError, ValueError) as e:
        raise Stop(2, f"REFUSÉ : la marque des traces ({in_git(MARK)}) ne se lit pas ({e}).")


def write_mark(mark):
    """What the next launch needs to undo these traces if this one never gets to do it. On the disk before the act."""
    path = in_git(MARK)
    with open(path + ".neuf", "w", encoding="utf-8") as f:
        json.dump(mark, f)
        f.flush()
        os.fsync(f.fileno())
    os.replace(path + ".neuf", path)


def drop_mark():
    with contextlib.suppress(FileNotFoundError):
        os.remove(in_git(MARK))


def registry_rows(raw):
    """Its rows, each with its end of line; a byte that is not UTF-8 is kept as it is."""
    return re.findall(r"[^\n]*\n|[^\n]+$", raw.decode("utf-8", "surrogateescape"))


def registry_at(rev):
    return subprocess.run([*GIT, "show", f"{rev}:{REGISTRY}"], capture_output=True).stdout


def rows_since(rev):
    """The registry's rows added since this commit, committed or not; None when it changed otherwise than at its end."""
    try:
        with open(os.path.join(ROOT, REGISTRY), "rb") as f:
            now = registry_rows(f.read())
    except OSError:
        now = []
    old = registry_rows(registry_at(rev))
    return now[len(old):] if now[:len(old)] == old else None


def written_here():
    """The files of the portal's « traces » step that differ from the last commit, those not added yet too."""
    r = subprocess.run([*GIT, "status", "--porcelain", "-z", "--no-renames", "--untracked-files=all"], capture_output=True, text=True, errors="surrogateescape")
    if r.returncode != 0:
        raise Stop(2, "REFUSÉ : git status a échoué dans l'atelier.")
    return [row[3:] for row in r.stdout.split("\0") if WRITTEN.fullmatch(row[3:])]


def as_committed(path):
    """This file as in HEAD: gone when HEAD has none. False when git refuses."""
    if git("cat-file", "-e", f"HEAD:{path}") is not None:
        return git("checkout", "-q", "HEAD", "--", path) is not None
    if git("rm", "-q", "--cached", "--ignore-unmatch", "--", path) is None:
        return False
    with contextlib.suppress(FileNotFoundError):
        os.remove(os.path.join(ROOT, path))
    return True


def keep_rows(mark):
    """Writes down the registry's rows to give back, once: cut from here on, the next launch still knows them. The rows
    from before the piece and the portal's refusals; its « ok » rows go away with the traces they tell of."""
    if mark.get("gardees") is None:
        held, rows = mark["lignes"], rows_since(mark["tete"])
        if rows is None or rows[:len(held)] != held:
            return False
        mark["gardees"] = held + [row for row in rows[len(held):] if row.split("\t")[3:4] != ["ok"]]
        write_mark(mark)
    return True


def back_to(mark):
    """The workshop back on the commit where the traces began: local traces dropped, those half written too (it was
    clean then), the registry with the rows of keep_rows. False when git refuses: nothing is lost then."""
    head, full = mark["tete"], os.path.join(ROOT, REGISTRY)
    if not keep_rows(mark):
        return False
    was = None
    if os.path.exists(full):
        with open(full, "rb") as f:
            was = f.read()
    done = (all([as_committed(path) for path in (*written_here(), REGISTRY)])
            and git("reset", "-q", "--keep", head) is not None and git("clean", "-fdq", "--", "docs/audits/ultra/portail") is not None)
    text = registry_at(head) + "".join(mark["gardees"]).encode("utf-8", "surrogateescape") if done else was
    if text:
        with open(full, "wb") as f:
            f.write(text)
    if not done:
        mark["gardees"] = None  # (the rows are back in the registry: read again at the next try)
        write_mark(mark)
    return done


def branches_back(mark):
    """The zones' local branches where they stood: only what this piece itself wrote is taken back."""
    for name, (was, wrote) in mark["branches"].items():
        now = git("rev-parse", "-q", "--verify", f"refs/heads/{name}")
        if now == was:
            continue
        back = ("update-ref", f"refs/heads/{name}", was, now) if was else ("update-ref", "-d", f"refs/heads/{name}", now or "")
        if now not in wrote or git(*back) is None:
            say(f"la branche locale {name} a bougé pendant les traces : laissée où elle est")
    mark["branches"] = {}
    write_mark(mark)


def pushed(mark):
    """Are these traces on origin already (a stop just after their push)? They are not undone then."""
    if not mark.get("envoi"):
        return False
    there = fetch_packet(mark["paquet"])
    return subprocess.run([*GIT, "merge-base", "--is-ancestor", mark["envoi"], there], capture_output=True).returncode == 0


def undo_traces():
    """After a refusal or a stop asked for: no local traces left behind."""
    mark = read_mark()
    if mark is None:
        return
    branches_back(mark)
    try:
        if pushed(mark):
            drop_mark()
            return say("traces déjà poussées sur le paquet : gardées ; rejouer le morceau pousse leur tampon")
    except Stop as e:
        return say(f"origin ne dit pas si les traces sont arrivées ({e.text}) : le prochain lancement de la porte le dira et finira le retour")
    if back_to(mark):
        drop_mark()
    else:
        say(f"l'atelier n'a pas pu revenir à {mark['tete'][:9]} : le prochain lancement de la porte réessaiera")


def repair_workshop():
    """First thing of every launch: traces cut without a chance to undo themselves (killed, machine stopped) are undone
    here. What would be lost is copied aside first. A workshop that somebody moved on since is left as it is."""
    if read_mark() is None:
        return
    with traces_lock():
        mark = read_mark()  # (read again: the piece that held the lock may have ended well)
        if mark is None:
            return
        head, here = mark["tete"], git("rev-parse", "HEAD")
        branches_back(mark)
        if pushed(mark):
            drop_mark()
            return say("traces coupées juste après leur envoi : elles sont sur le paquet, gardées")
        since = git("log", "--first-parent", "--format=%s", f"{head}..HEAD")
        ours = (since is not None and (git("symbolic-ref", "-q", "HEAD") or "") == mark["ou"]
                and subprocess.run([*GIT, "merge-base", "--is-ancestor", head, here or ""], capture_output=True).returncode == 0
                and all(s.startswith("Portal traces of the merge of ") for s in since.splitlines()))
        if not ours:
            drop_mark()
            return say("traces coupées, mais l'atelier a été repris à la main depuis : laissé tel quel")
        aside, files = in_git(f"porte-traces-{datetime.datetime.now():%Y%m%d-%H%M%S-%f}"), []
        for path in (*written_here(), REGISTRY):
            if os.path.isfile(os.path.join(ROOT, path)) and (path != REGISTRY or git("status", "--porcelain", "--", path)):
                os.makedirs(os.path.dirname(os.path.join(aside, path)), exist_ok=True)
                shutil.copy2(os.path.join(ROOT, path), os.path.join(aside, path))
                files.append(path)
        if not back_to(mark):
            raise Stop(2, f"REFUSÉ : des traces coupées n'ont pas pu être défaites (retour à {head[:9]} refusé par git, ou {REGISTRY} "
                          f"changé ailleurs qu'à sa fin) : à régler à la main.")
        drop_mark()
        say(f"traces coupées avant leur fin, défaites : atelier revenu à {head[:9]}" + (f" (traces d'avant : {here[:9]})" if here != head else "")
            + (f" ; copie de {len(files)} fichier(s) dans {aside}" if files else ""))


def play_traces(branch, card, head, code, log, mark, lock):
    """The portal's own « traces » step on the packet's merges, from the stamps of the replays; pushes the packet.
    The boost mode (PS_JUGE_BOOST) reaches this piece alone: the portal itself wants its live line in EN-COURS.md."""
    fetch_stamps(branch)
    pieces = pieces_of(head, card)
    before = [p for p in pieces if p.startswith("rejeux-") or p == "filtres"]
    wrong = [(p, piece_fault(branch, p, pieces[p], head, code)[0]) for p in before]
    if any(w for _, w in wrong):
        raise Stop(2, f"REFUSÉ : {TRACES} se joue après les rejeux et les filtres, verts sur ce code : " + " ; ".join(f"{p} : {w}" for p, w in wrong if w))
    heads, was = {}, {}  # (each zone's branch: the heads merged, in order; where it stands here)
    for tour, zone, merge in card["zones"]:
        heads.setdefault(f"eq/{tour}-{zone}", []).append(git("rev-parse", f"{merge}^2"))
    for name, merged in heads.items():
        was[name] = git("rev-parse", "-q", "--verify", f"refs/heads/{name}")
        if was[name] and was[name] not in merged:
            raise Stop(2, f"REFUSÉ : la branche locale {name} ({was[name][:9]}) n'est pas à la tête fusionnée dans le paquet : la renommer ici, puis rejouer {TRACES}.")
    kept = [z for t, z, m in card["zones"] if traced("HEAD", t, z, m)]
    if kept:
        say(f"traces gardées, pas refaites (le self-test qu'elles portent est celui de leur premier passage) : {' '.join(kept)}")
    # (A zone repaired and merged again has two merges: the portal takes one per zone, so one pass per rank.)
    passes, rank = {}, {}
    for t, z, m in card["zones"]:
        rank[(t, z)] = rank.get((t, z), 0) + 1
        if not traced("HEAD", t, z, m):
            passes.setdefault((rank[(t, z)], t), []).append((z, m))
    mark["branches"] = {name: [to, []] for name, to in was.items()}
    write_mark(mark)
    try:
        for (_, tour), zones in sorted(passes.items(), key=lambda p: p[0][0]):
            for z, m in zones:
                name, to = f"eq/{tour}-{z}", git("rev-parse", f"{m}^2")
                now = (mark["branches"][name][1] or [was[name]])[-1]
                if now == to:
                    continue
                with halt:
                    mark["branches"][name][1].append(to)
                    write_mark(mark)
                    if git("update-ref", f"refs/heads/{name}", to, now or "0" * 40) is None:
                        raise Stop(2, f"REFUSÉ : la branche locale {name} a bougé pendant les traces : rejouer {TRACES}.")
            if not trace_pass(branch, card, before, tour, zones, log, mark, lock):
                return False
    finally:
        with halt:
            branches_back(mark)
    return True


def portal(cmd, env, log, mark, lock):
    """The portal's exit code. A stop ends it whole, with what it started: nothing writes in the workshop afterwards."""
    p = None
    try:
        with halt:
            p = subprocess.Popen(cmd, cwd=ROOT, stdout=log, stderr=subprocess.STDOUT, env=env, start_new_session=True, pass_fds=(lock.fileno(),))
        return p.wait()
    except BaseException:
        with halt:
            keep_rows(mark)  # (before the portal takes its own end for a refusal, and writes it)
            for how, wait in ((signal.SIGTERM, 5), (signal.SIGKILL, None)) if p else ():
                with contextlib.suppress(ProcessLookupError, PermissionError):
                    os.killpg(p.pid, how)
                with contextlib.suppress(subprocess.TimeoutExpired):
                    p.wait(wait)
        raise


def trace_pass(branch, card, before, tour, zones, log, mark, lock):
    """One call of the portal's « traces » step: one merge of each of these zones of one round. True when green."""
    now = [(tour, z, m) for z, m in zones]
    with tempfile.TemporaryDirectory() as lot:
        def put(name, text):
            with open(os.path.join(lot, name), "w", encoding="utf-8") as f:
                f.write(text)
        # (The other merges still without traces are owed too: the judge must not count them as new gaps.)
        put("fusions", "".join(f"{z} {m}\n" for z, m in zones)
            + "".join(f"{t}/{z} {m}\n" for t, z, m in card["zones"] if (t, z, m) not in now and not traced("HEAD", t, z, m)))
        put("tete", git("rev-parse", "HEAD") + "\n")
        put("rejeux.txt", "".join((git("show", f"origin/{stamp_ref(branch, p)}:rejeux.txt") or "") + "\n" for p in before if p != "filtres"))
        with tempfile.TemporaryDirectory() as got:
            stamp_files(f"origin/{stamp_ref(branch, 'rejeux-1')}", got)
            unpack(got, lot)
        for z, _ in zones:
            put(f"filtres-{z}", "".join(f + "\n" for t, zone, f in card["filtres"] if (t, zone) == (tour, z)))
        return portal([*PORTAL, tour, *(z for z, _ in zones), "--"], piece_env(PS_PAQUET_ETAPE="traces", PS_PAQUET_LOT=lot, **boost()), log, mark, lock) == 0


def send_traces(branch, code, mark, lock):
    if tampon_line("code").strip() != code:
        raise Stop(2, "REFUSÉ : les traces ont changé du code : rien n'est poussé.")
    # (A stop waits for the push's own answer: half way, nobody knows whether the traces arrived.)
    with halt:
        mark["envoi"] = git("rev-parse", "HEAD")
        write_mark(mark)
        r = subprocess.run(["git", "-C", ROOT, "push", "-q", "origin", f"HEAD:refs/heads/{branch}"], capture_output=True, text=True,
                           start_new_session=True, pass_fds=(lock.fileno(),))
        if r.returncode == 0:
            return drop_mark()
        raise Stop(2, f"REFUSÉ : la tête du paquet a bougé pendant les traces, rien n'est poussé ({(r.stderr.strip().splitlines() or ['git push'])[-1]}).")


def play(piece, branch):
    """Plays one piece of the packet's gate here and pushes its stamp. 0 green, 1 red."""
    repair_workshop()
    if piece != TRACES:
        return play_piece(piece, branch, None)
    with traces_lock() as lock:
        halt.listen()
        return play_piece(piece, branch, lock)


def play_piece(piece, branch, lock):
    head = fetch_packet(branch)
    if git("rev-parse", "HEAD") != head:
        raise Stop(2, f"REFUSÉ : l'atelier n'est pas sur la tête poussée du paquet ({head[:9]}).")
    card = read_card(head, branch)
    pieces = pieces_of(head, card)
    if piece not in pieces:
        raise Stop(2, f"REFUSÉ : « {piece} » n'est pas un morceau de {branch} (les morceaux : {' '.join(pieces)}).")
    none = empty_filters(head, [f for _, _, f in card["filtres"]]) if piece == "filtres" else []
    if none:
        raise Stop(2, "REFUSÉ : " + empty_words(none))
    clean_workshop()
    held = rows_since(head) if piece == TRACES else []
    if held is None:
        raise Stop(2, f"REFUSÉ : {REGISTRY} a une ligne d'avant changée ou retirée, non commitée : à régler avant les {TRACES}.")
    if piece != TRACES:
        forget_old_results()
    before, code = tampon_line("empreinte"), tampon_line("code").strip()
    say(f"{piece} de {branch} ({head[:9]}) : en route")
    t = time.time()
    with tempfile.TemporaryDirectory() as work:
        folder = os.path.join(work, "tampon")
        os.mkdir(folder)
        out = os.path.join(folder if piece.startswith("rejeux-") else work, "rejeux.txt")
        fault = None
        with open(out, "w", encoding="utf-8") as log:
            if piece == TRACES:
                mark = {"paquet": branch, "tete": head, "ou": git("symbolic-ref", "-q", "HEAD") or "", "lignes": held, "branches": {}}
                try:
                    write_mark(mark)
                    green = play_traces(branch, card, head, code, log, mark, lock)
                    if green:
                        send_traces(branch, code, mark, lock)
                except BaseException:  # (refused, a stop asked for, a fault of this script: no local traces left behind)
                    with halt:
                        undo_traces()
                    raise
            else:
                green = all(subprocess.run(cmd, cwd=ROOT, stdout=log, stderr=subprocess.STDOUT,
                                           env=piece_env(**({"PS_REJEUX_SELFTEST": work} if piece.startswith("rejeux-") else {}))).returncode == 0
                            for cmd in pieces[piece])
        with open(out, encoding="utf-8", errors="replace") as f:
            said = f.read()
        if piece.startswith("rejeux-"):
            for name in (*PROOFS, GRADLE_RED):
                if os.path.isfile(os.path.join(work, name)):
                    shutil.copy(os.path.join(work, name), os.path.join(folder, name))
            if os.path.isdir(os.path.join(work, "junit")):
                with tarfile.open(os.path.join(folder, JUNIT), "w:gz") as archive:
                    archive.add(os.path.join(work, "junit"), "junit", filter=lambda i: i if i.isdir() or i.name.endswith(".xml") else None)
            fault = replays_fault(folder, pieces[piece][0][2:], code) if green else None
            green = green and not fault
        else:
            with open(os.path.join(folder, "journal.txt"), "w", encoding="utf-8") as f:
                f.write("".join(line + "\n" for line in said.splitlines()[-80:]))
        if piece == TRACES:
            with halt:
                undone = green or back_to(mark)
                if undone:
                    drop_mark()
            if not undone:
                raise Stop(2, f"REFUSÉ : traces rouges, et le retour à {head[:9]} perdrait des changements : à régler à la main.\n" + last_lines(said, "rouge : "))
            before = tampon_line("empreinte")
        elif green:  # (the tests read documents too, and the stamp's own mark leaves docs/ out)
            clean_workshop(during=True)
        seconds = int(time.time() - t)
        load = piece_env().get("PS_SELFTEST_LOAD")
        with open(os.path.join(folder, "joue.txt"), "w", encoding="utf-8") as f:
            f.write("".join(f"joue: {shlex.join(c)}\n" for c in pieces[piece]) + f"duree: {seconds} s\n"
                    + ("boost: actif (PS_JUGE_BOOST)\n" if piece == TRACES and boost() else "")
                    + (f"charge: {load}\n" if piece.startswith("rejeux-") and load else ""))
        mark = os.path.join(work, "empreinte")
        with open(mark, "w", encoding="utf-8") as f:
            f.write(before)
        verdict = "vert" if green else "rouge"
        r = tampon("morceau-ecris", folder, mark, branch, piece, verdict, code)
        if r.returncode != 0:
            raise Stop(2, f"REFUSÉ : {(r.stderr.strip().splitlines() or ['tampon.sh a échoué'])[-1]}")
        try:
            push_stamp(branch, piece, folder, git("rev-parse", "HEAD"), verdict, code)
        except Stop as e:
            if green:
                raise
            raise Stop(1, f"ROUGE : {piece} de {branch}, en {seconds} s, et son tampon rouge n'est pas parti (un ancien tampon vert "
                          f"peut rester : ne pas lancer l'entrée avant de l'avoir rejoué).\n{e.text}\n" + (fault or last_lines(said, "rouge : ")))
    if not green:
        raise Stop(1, f"ROUGE : {piece} de {branch}, en {seconds} s, tampon rouge poussé :\n" + (fault or last_lines(said, "rouge : ")))
    say(f"VERT : {piece} de {branch}, en {seconds} s, tampon poussé sur {stamp_ref(branch, piece)}")
    return 0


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


def entry(branch, together, wide=False):
    if wide:
        repair_workshop()
        fetch_packet(branch)
        r = subprocess.run(["git", "-C", ROOT, "fetch", "-q", "origin", f"+refs/heads/{INTEGRATION}:refs/remotes/origin/{INTEGRATION}"],
                           capture_output=True, text=True)
        if r.returncode != 0:
            raise Stop(2, f"REFUSÉ : origin ne donne pas {INTEGRATION} ({(r.stderr.strip().splitlines() or ['git fetch'])[-1]}).")
    if wide or os.environ.get("PS_ENTREE_SANS_FETCH") != "1":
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
    green, lines = (stamps(branch, base, head) or (True, "")) if wide else preflight()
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
    wide = next((o for o in ("--large", "--morceaux", "--morceau", "--couverture") if o in args), None)
    if wide:
        args.remove(wide)
    expected = {"--morceau": 2, "--couverture": 0}.get(wide, 0 if night_only else 1)
    if any(a.startswith("-") for a in args) or len(args) != expected or (wide and (together or night_only)):
        print("usage : entree-paquet.sh [--ensemble | --large] <branche du paquet> | entree-paquet.sh --nuit"
              " | entree-paquet.sh --morceaux <paquet> | entree-paquet.sh --morceau <morceau> <paquet>", file=sys.stderr)
        return 2
    url = git("remote", "get-url", "origin") or ""
    REPO = re.sub(r"\.git$", "", re.sub(r".*github\.com[:/]", "", url))
    if not REPO:
        print("entree-paquet : pas de dépôt GitHub (remote origin)", file=sys.stderr)
        return 4
    try:
        if wide == "--couverture":
            return coverage()
        if wide == "--morceaux":
            return list_pieces(args[0])
        if wide == "--morceau":
            return play(*args)
        if night_only:
            if os.environ.get("PS_ENTREE_SANS_FETCH") != "1":
                subprocess.run(["git", "-C", ROOT, "fetch", "-q", "origin", INTEGRATION], capture_output=True)
            return 0 if night() else 1
        return entry(args[0], together, wide == "--large")
    except Stop as e:
        print(e.text if e.text.startswith("REFUSÉ") else f"entree-paquet : {e.text}", file=sys.stderr, flush=True)
        return e.code
    except Unread as e:
        print(f"entree-paquet : GitHub illisible ({e}) : rien n'est vert", file=sys.stderr, flush=True)
        return 4


REPO = ""
sys.exit(main())
PY
