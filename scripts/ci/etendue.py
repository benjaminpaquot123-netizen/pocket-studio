#!/usr/bin/env python3
"""How much of the CI one run really needs (lot « file-rapide », Réglage 5: no full CI for a text).

  python3 -I scripts/ci/etendue.py decide            the CI's first job: prints the scope and writes it to $GITHUB_OUTPUT
  python3 -I scripts/ci/etendue.py legers [<file>…]  which of these files (default: every tracked one) are « light »
  python3 -I scripts/ci/etendue.py pourquoi <file>   why a file is not light (the sources that name it)
  python3 -I scripts/ci/etendue.py preuve <sha>      is this commit a known red base? (scripts/bench/entree-paquet.sh)

Four scopes, from the widest to the narrowest:
  complet  every job. The default, and the answer to every doubt: an error here must never hide a red.
  tests    quick checks, bench tests, the unit test shards and their check. Only on request (workflow_dispatch,
           input « etendue »): a team's own branch before « fini ».
  apercu   quick checks, bench tests, the APK and its preview. A pull request whose code is, file for file, the code
           of a commit whose full CI is green: only texts changed since, the preview APK is rebuilt, nothing is retested.
  leger    quick checks and bench tests only. As « apercu », when the push before this one already published its
           preview and only texts changed since.

A « light » file is a Markdown file, at the root or under docs/, that nothing the heavy jobs run can read: no source
of the app, of the model, of the engine or of the build names it (in a quoted string, by its path, by its file name or
by one of its folders), and no script those jobs or those sources call names it either. Everything else is heavy: a
file that is not Markdown, a Markdown file a test opens (docs/lots, THIRD_PARTY.md…), any file outside docs/.
What stays possible: a path built piece by piece (« aud » + « its ») that no literal shows. The full CI before any
merge to main, before any APK and on every packet, and the nightly run, still see such a file.
"""
import argparse
import fnmatch
import json
import os
import re
import subprocess
import time
import sys
import urllib.error
import urllib.request

SCOPES = ("complet", "tests", "apercu", "leger")
DISPATCH_SCOPES = ("complet", "tests")
WORKFLOW = "CI"
# The two jobs a packet's verdict reads (scripts/bench/paquet-verifie.sh, REQUIRED): a run is « full and green » only
# when both really ran and passed.
REQUIRED = ("Build, unit tests, screenshots", "Emulator smoke test")
FORCE = "[ci complet]"
LOOK_BACK = 30  # commits of the head's history searched for a green full run
MAX_FILES = 300  # GitHub's compare lists 300 files at most on its first page: more than that is never « texts only »

# Where the code the heavy jobs build and test lives. Tracked files only; a submodule's content is not ours.
SOURCE_DIRS = ("app/", "project-model/", "engine/", "separation/", "buildSrc/", "gradle/")
ROOT_BUILD_FILES = re.compile(r"^[^/]+\.(kts|gradle|properties|toml)$")
# Read as code: only a quoted string can open a file. A shell-like file is read whole, without its comment lines; anything
# else is data, read whole.
CODE = (".kt", ".kts", ".java", ".c", ".cc", ".cpp", ".h", ".hpp", ".inc", ".gradle", ".py")
SHELL = (".sh", ".bash", ".cmake", ".yml", ".yaml")
BINARY = (".png", ".jpg", ".jpeg", ".webp", ".gif", ".flac", ".wav", ".mp3", ".ogg", ".m4a", ".mid", ".sf2", ".sfz",
          ".zip", ".jar", ".bin", ".ttf", ".otf", ".so", ".keystore", ".jks", ".pdf", ".ico", ".onnx", ".tflite")
# The jobs of ci.yml that run in every scope: what they read needs no full CI, they run anyway.
EVERY_SCOPE_JOBS = ("quick", "outils")
# Scripts of those jobs. One of them is read as a script of the heavy jobs only when its path is written out (by a
# heavy job, a source, or a script they reach) and the every-scope jobs do not name it themselves: the sound benches
# run bench test scripts the quick controls run too, what those read is tested in every scope. A neighbour in a folder
# is not a call. Limit: « name » is not « run » (a path behind a condition, or in a message, counts as run in every scope).
EVERY_SCOPE_SCRIPTS = re.compile(r"^scripts/(ci/controles-rapides\.sh|ci/etendue\.py|ci/sante-file\.py|ci/garde-workflow\.py"
                                 r"|ci/garde-marbre\.py|ci/test_[^/]+|bench/test_[^/]+)$")

# The scope is decided in the quick job (5 minutes at most, a 20 s wait per question): past this, « complet ».
DECIDE_BUDGET_S = 150

QUOTED = re.compile(r'"([^"\n]*)"|\'([^\'\n]*)\'')
DOC_TOKEN = re.compile(r"[\w./*${}-]*(?:\.md\b|\bdocs\b(?:/[\w./*${}-]*)?)")
SCRIPT_TOKEN = re.compile(r"scripts/[\w./-]+")
# A source runs or reads a script when one of its strings is that script's path and nothing else. A path inside a
# sentence (« run scripts/x.sh first ») or inside a data file is a hint for a person, not a call.
SCRIPT_LITERAL = re.compile(r"(?m)^(?:\.{0,2}/)*(scripts/[\w./-]+)$")


def tracked(root):
    out = subprocess.run(["git", "-C", root, "ls-files", "-z"], capture_output=True, text=True, check=True).stdout
    return [f for f in out.split("\0") if f]


def read(root, rel):
    try:
        with open(os.path.join(root, rel), encoding="utf-8", errors="replace") as f:
            return f.read()
    except OSError:
        return ""


def candidate(path):
    """Only a Markdown file at the root or under docs/ can be light."""
    return path.endswith(".md") and ("/" not in path or path.startswith("docs/"))


def without_comment_lines(text):
    return "\n".join(line for line in text.split("\n") if not line.lstrip().startswith("#"))


def heavy_jobs_text(workflow):
    """ci.yml without the jobs that run in every scope, and without its comments."""
    head, *jobs = re.split(r"(?m)^  (?=[A-Za-z_][\w-]*:\s*$)", workflow)
    kept = [j for j in jobs if j.split(":", 1)[0] not in EVERY_SCOPE_JOBS]
    return without_comment_lines("\n".join(kept))


def every_scope_jobs_text(workflow):
    """The jobs of ci.yml that run in every scope, without their comments."""
    head, *jobs = re.split(r"(?m)^  (?=[A-Za-z_][\w-]*:\s*$)", workflow)
    return without_comment_lines("\n".join(j for j in jobs if j.split(":", 1)[0] in EVERY_SCOPE_JOBS))


def run_in_every_scope(root, files, workflow):
    """The scripts the every-scope jobs name: written out in those jobs, then in one another (comment lines apart)."""
    known, found, todo = set(files), set(), []

    def add(rel):
        rel = rel.rstrip("./")
        if rel in known and rel not in found:
            found.add(rel)
            todo.append(rel)

    for token in SCRIPT_TOKEN.findall(every_scope_jobs_text(workflow)):
        add(token)
    while todo:
        if todo[-1].lower().endswith(BINARY):
            todo.pop()
            continue
        for token in SCRIPT_TOKEN.findall(without_comment_lines(read(root, todo.pop()))):
            add(token)
    return found


def doc_tokens(text):
    """The paths a text can name: « docs/lots », « THIRD_PARTY.md », « docs/audits/ultra/${name}.md »…"""
    out = set()
    for raw in DOC_TOKEN.findall(text):
        # A template (« ${name}.md », « $dir/x.md ») names what stands before its first variable, as a folder.
        cut = re.split(r"[${}]", raw, maxsplit=1)
        token = cut[0] if len(cut) > 1 else raw
        token = re.sub(r"^(\.{0,2}/)+", "", token).rstrip("/")
        if len(cut) > 1 and raw.endswith(".md"):
            tail = raw.rsplit("}", 1)[-1].rsplit("$", 1)[-1]
            if "/" in tail and tail.endswith(".md") and len(os.path.basename(tail)) > 3:
                out.add(os.path.basename(tail))  # « $dir/NOM.md »: the file name still counts
        if token and token != ".md":
            out.add(token)
    return out


def literals(text):
    return "\n".join(a or b for a, b in QUOTED.findall(text))


def openable(root, rel):
    """The part of a file that can name a path it opens."""
    text = read(root, rel)
    if rel.endswith(CODE):
        return literals(text)
    if rel.endswith(SHELL) or "." not in os.path.basename(rel):
        return without_comment_lines(text)
    return text


def names(token, path):
    """True when the token, found in a source, can designate the Markdown file « path »."""
    base = os.path.basename(path)
    if "*" in token:
        return fnmatch.fnmatch(path, token) or fnmatch.fnmatch(path, token.rstrip("/") + "/*") or fnmatch.fnmatch(base, os.path.basename(token))
    if token.endswith(".md"):
        return os.path.basename(token) == base
    if token == "docs":
        return path.startswith("docs/")
    if "docs/" in token:
        folder = token[token.index("docs/"):]
        return path.startswith(folder + "/") or path.startswith(folder)
    return False


def sources(files):
    return [f for f in files
            if (f.startswith(SOURCE_DIRS) or ROOT_BUILD_FILES.match(f)) and not f.lower().endswith(BINARY) and not f.endswith(".md")]


def script_closure(root, files, jobs_text, literal_lines, anyway=frozenset()):
    """Every script the heavy jobs can run: named by them, or alone in a string of a source, then by one another.
    « anyway »: the scripts the every-scope jobs name. A script of theirs enters only when its path is written out (not as
    a mere neighbour) and it is not in « anyway » (then what it reads is not tested in every scope)."""
    known = set(files)
    by_dir = {}
    for f in files:
        if f.startswith("scripts/"):
            by_dir.setdefault(os.path.dirname(f), []).append(f)
    found, todo = set(), []

    def add(rel, written=True):
        rel = rel.rstrip("./")
        if EVERY_SCOPE_SCRIPTS.match(rel) and (not written or rel in anyway):
            return
        if rel in known and rel not in found and not rel.lower().endswith(BINARY) and not rel.endswith(".md"):
            found.add(rel)
            todo.append(rel)

    for token in SCRIPT_TOKEN.findall(jobs_text) + SCRIPT_LITERAL.findall(literal_lines):
        add(token)
    while todo:
        rel = todo.pop()
        text = without_comment_lines(read(root, rel))
        for token in SCRIPT_TOKEN.findall(text):
            add(token)
        for sibling in by_dir.get(os.path.dirname(rel), []):  # « "$here/other.sh" », « import other »
            base = os.path.basename(sibling)
            if sibling != rel and (base in text or (base.endswith(".py") and re.search(r"\b(import|from)\s+%s\b" % re.escape(base[:-3]), text))):
                add(sibling, written=False)
    return found


def designations(root, files=None):
    """{token: the first source that names it}, for every path the heavy jobs can open."""
    files = tracked(root) if files is None else files
    where = {}
    workflow = read(root, ".github/workflows/ci.yml")
    jobs_text = heavy_jobs_text(workflow)
    strings = []
    for f in sources(files):
        text = openable(root, f)
        if f.endswith(CODE):
            strings.append(text)
        for token in doc_tokens(text):
            where.setdefault(token, f)
    for token in doc_tokens(jobs_text):
        where.setdefault(token, ".github/workflows/ci.yml")
    for f in sorted(script_closure(root, files, jobs_text, "\n".join(strings), run_in_every_scope(root, files, workflow))):
        for token in doc_tokens(openable(root, f)):
            where.setdefault(token, f)
    return where


def why_heavy(path, where):
    """None for a light file, else one line saying why it is heavy."""
    if not candidate(path):
        return "not a Markdown file of the root or of docs/"
    for token, source in sorted(where.items()):
        if names(token, path):
            return f"« {token} » in {source}"
    return None


class Light:
    """The light files of one checkout; the sources are read once."""

    def __init__(self, root):
        self.root = root
        self._where = None

    def why(self, path):
        if not candidate(path):
            return why_heavy(path, {})
        if self._where is None:
            self._where = designations(self.root)
        return why_heavy(path, self._where)

    def __call__(self, path):
        return self.why(path) is None


# -- the decision ------------------------------------------------------------------------------------------------------

class Doubt(Exception):
    """Anything that is not sure: the scope is « complet »."""


def changed(compare):
    files = compare.get("files")
    if files is None or len(files) >= MAX_FILES:
        raise Doubt("too many files changed to list them")
    out = []
    for f in files:
        out.append(f["filename"])
        if f.get("previous_filename"):
            out.append(f["previous_filename"])
    return out


def only_light(compare, is_light):
    if compare.get("status") not in ("ahead", "identical") or compare.get("behind_by") != 0:
        raise Doubt("the two commits are not on one line")
    heavy = [f for f in changed(compare) if not is_light(f)]
    return heavy


def tested_the_commit(api, repo, run, sha):
    """False for a run that may have tested another code than the commit's own. A pull request run tests the merge of
    the commit into its base: it is the commit's code only when the commit holds that base. The run lists the open pull
    requests of its branch with their base as it stands today; a base only moves forward, so a commit that holds it
    today held it then. No pull request left to read: nothing is proved."""
    if run.get("event") != "pull_request":
        return True
    prs = run.get("pull_requests") or []
    if not prs:
        return False
    return all(api(f"repos/{repo}/compare/{pr['base']['sha']}...{sha}").get("behind_by") == 0 for pr in prs)


def green_full_run(api, repo, sha):
    """The number of a finished, green « CI » run of this commit in which both required jobs really passed, or None."""
    runs = api(f"repos/{repo}/actions/runs?head_sha={sha}&per_page=100").get("workflow_runs", [])
    for run in sorted(runs, key=lambda r: -(r.get("run_number") or 0)):
        if run.get("name") != WORKFLOW or run.get("status") != "completed" or run.get("conclusion") != "success":
            continue
        if not tested_the_commit(api, repo, run, sha):
            continue
        jobs = api(f"repos/{repo}/actions/runs/{run['id']}/jobs?per_page=100").get("jobs", [])
        ok = {j.get("name") for j in jobs if j.get("status") == "completed" and j.get("conclusion") == "success"}
        if all(name in ok for name in REQUIRED):
            return run.get("run_number")
    return None


def last_pull_request_run_green(api, repo, sha):
    runs = [r for r in api(f"repos/{repo}/actions/runs?head_sha={sha}&per_page=100").get("workflow_runs", [])
            if r.get("name") == WORKFLOW and r.get("event") == "pull_request"]
    if not runs:
        return False
    last = max(runs, key=lambda r: (r.get("run_number") or 0, r.get("run_attempt") or 0))
    return last.get("status") == "completed" and last.get("conclusion") == "success"


def decide(event_name, event, api, is_light):
    """(scope, reason). Never raises: a doubt is « complet »."""
    try:
        return _decide(event_name, event, api, is_light)
    except Doubt as e:
        return "complet", str(e)
    except Exception as e:  # GitHub unreadable, a field missing: never a narrow scope on an error
        return "complet", f"scope not computed ({type(e).__name__}: {e})"


def _decide(event_name, event, api, is_light):
    if event_name == "workflow_dispatch":
        asked = (event.get("inputs") or {}).get("etendue") or "complet"
        if asked not in DISPATCH_SCOPES:
            return "complet", f"unknown scope « {asked} » asked"
        return asked, "asked by hand"
    if event_name != "pull_request":
        return "complet", f"event « {event_name} »"
    pr = event["pull_request"]
    repo = event["repository"]["full_name"]
    head, base = pr["head"]["sha"], pr["base"]["sha"]
    if pr["head"]["repo"]["full_name"] != repo:
        return "complet", "pull request from a fork"
    if api(f"repos/{repo}/compare/{base}...{head}").get("behind_by") != 0:
        return "complet", "the branch does not hold the head of its base: the merge is not the branch itself"
    commits = api(f"repos/{repo}/commits?sha={head}&per_page={LOOK_BACK}")
    if not commits or commits[0].get("sha") != head:
        raise Doubt("the head's history could not be read")
    if FORCE in (commits[0].get("commit", {}).get("message") or ""):
        return "complet", f"« {FORCE} » in the head's message"
    green = None
    for c in commits:
        n = green_full_run(api, repo, c["sha"])
        if n is not None:
            green = (c["sha"], n)
            break
    if green is None:
        return "complet", f"no green full CI in the last {len(commits)} commits"
    sha, n = green
    if sha == head:
        heavy = []
    else:
        heavy = only_light(api(f"repos/{repo}/compare/{sha}...{head}"), is_light)
    if heavy:
        return "complet", f"since the green CI {n} ({sha[:9]}): {heavy[0]}" + (f" and {len(heavy) - 1} more" if len(heavy) > 1 else "")
    proof = f"same code as {sha[:9]}, CI {n} green"
    before = event.get("before") or ""
    if event.get("action") == "synchronize" and re.fullmatch(r"[0-9a-f]{40}", before) and set(before) != {"0"}:
        try:
            if not only_light(api(f"repos/{repo}/compare/{before}...{head}"), is_light) and last_pull_request_run_green(api, repo, before):
                return "leger", f"texts only since the last push ({before[:9]}, its preview is published) ; {proof}"
        except Doubt:
            pass
    return "apercu", f"texts only ; {proof}"


RED = ("failure", "timed_out", "startup_failure")


def full_run_verdict(api, repo, sha):
    """(run number, green?) of the latest finished « CI » run of this commit that says something, or None. A green run
    that skipped a required job is a narrow one, a cancelled run was not finished and a green pull request run of a
    commit that did not hold its base tested another code (tested_the_commit): none of them proves anything. A red
    run is red whatever it skipped (a job skipped after a red one, or red bench tests on a text)."""
    runs = api(f"repos/{repo}/actions/runs?head_sha={sha}&per_page=100").get("workflow_runs", [])
    for run in sorted(runs, key=lambda r: -(r.get("run_number") or 0)):
        if run.get("name") != WORKFLOW or run.get("status") != "completed":
            continue
        if run.get("conclusion") in RED:
            return run.get("run_number"), False
        if run.get("conclusion") != "success" or not tested_the_commit(api, repo, run, sha):
            continue
        jobs = api(f"repos/{repo}/actions/runs/{run['id']}/jobs?per_page=100").get("jobs", [])
        ok = {j.get("name") for j in jobs if j.get("status") == "completed" and j.get("conclusion") == "success"}
        if all(name in ok for name in REQUIRED):
            return run.get("run_number"), True
    return None


def proof(api, repo, sha, is_light):
    """(code, one French sentence) for a packet's base. 0: the nearest finished full CI of its history is green (what
    changed since is said); 1: it is red; 3: none in the last LOOK_BACK commits; 4: GitHub could not be read."""
    try:
        commits = api(f"repos/{repo}/commits?sha={sha}&per_page={LOOK_BACK}")
        if not commits or commits[0].get("sha") != sha:
            return 4, "GitHub illisible (l'histoire du commit n'est pas lue)"
        for c in commits:
            verdict = full_run_verdict(api, repo, c["sha"])
            if verdict is None:
                continue
            n, green = verdict
            where = f"CI {n} sur {c['sha'][:9]}"
            if not green:
                return 1, f"rouge ({where})"
            if c["sha"] == sha:
                return 0, f"verte ({where})"
            try:
                heavy = only_light(api(f"repos/{repo}/compare/{c['sha']}...{sha}"), is_light)
            except Doubt as e:
                return 0, f"verte ({where}) ; depuis : {e}"
            if heavy:
                return 0, f"verte ({where}) ; {len(heavy)} fichier(s) hors textes depuis, pas encore rejoués en CI : {heavy[0]}"
            return 0, f"verte ({where}) ; rien que des textes depuis"
        return 3, f"aucune CI complète finie dans les {len(commits)} derniers commits"
    except Exception as e:  # network, a field missing: never « green » on an error
        return 4, f"GitHub illisible ({type(e).__name__}: {e})"


def gh_api(gh):
    """The same door as scripts/bench/paquet-verifie.sh, for a machine that is signed in through the gh CLI."""
    def call(path):
        r = subprocess.run([gh, "api", path], capture_output=True, text=True, timeout=60)
        if r.returncode != 0:
            raise OSError((r.stderr or "gh api failed").strip().splitlines()[-1])
        return json.loads(r.stdout)
    return call


def github_api(token, base="https://api.github.com"):
    def call(path):
        req = urllib.request.Request(f"{base}/{path}", headers={
            "Accept": "application/vnd.github+json", "X-GitHub-Api-Version": "2022-11-28",
            **({"Authorization": f"Bearer {token}"} if token else {})})
        with urllib.request.urlopen(req, timeout=20) as r:
            return json.loads(r.read().decode("utf-8"))
    return call


def budgeted(api, seconds, clock=time.monotonic):
    """The same door, shut once « seconds » are spent: the quick job has five minutes, and a decision that is late is a
    full CI (decide turns the doubt into « complet »), never a job killed with no scope written."""
    deadline = clock() + seconds

    def call(path):
        if clock() > deadline:
            raise Doubt(f"GitHub answers too slowly (more than {seconds} s for the scope)")
        return api(path)
    return call


def cmd_decide(args):
    root = args.root
    name = os.environ.get("GITHUB_EVENT_NAME", "")
    try:
        with open(os.environ.get("GITHUB_EVENT_PATH", ""), encoding="utf-8") as f:
            event = json.load(f)
    except (OSError, ValueError):
        event = {}
    scope, reason = decide(name, event, budgeted(github_api(os.environ.get("GITHUB_TOKEN", "")), DECIDE_BUDGET_S), Light(root))
    print(f"etendue : {scope} ({reason})")
    for var, text in (("GITHUB_OUTPUT", f"etendue={scope}\nraison={reason}\n"),
                      ("GITHUB_STEP_SUMMARY", f"**Étendue de cette CI : {scope}** ({reason})\n")):
        if os.environ.get(var):
            with open(os.environ[var], "a", encoding="utf-8") as f:
                f.write(text)
    return 0


def cmd_legers(args):
    light = Light(args.root)
    for f in args.files or tracked(args.root):
        if light(f):
            print(f)
    return 0


def cmd_pourquoi(args):
    why = Light(args.root).why(args.file)
    print(f"{args.file} : " + ("léger" if why is None else f"lourd ({why})"))
    return 0


def cmd_preuve(args):
    repo = args.repo or os.environ.get("GITHUB_REPOSITORY", "")
    if not repo:
        url = subprocess.run(["git", "-C", args.root, "remote", "get-url", "origin"], capture_output=True, text=True).stdout.strip()
        repo = re.sub(r"\.git$", "", re.sub(r".*github\.com[:/]", "", url))
    token = os.environ.get("GITHUB_TOKEN", "")
    api = github_api(token) if token else gh_api(os.environ.get("PS_PAQUET_GH") or "gh")
    code, text = proof(api, repo, args.sha, Light(args.root))
    print(text)
    return code


def main():
    p = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    p.add_argument("--root", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
    sub = p.add_subparsers(dest="cmd", required=True)
    sub.add_parser("decide").set_defaults(fn=cmd_decide)
    q = sub.add_parser("legers")
    q.add_argument("files", nargs="*")
    q.set_defaults(fn=cmd_legers)
    q = sub.add_parser("pourquoi")
    q.add_argument("file")
    q.set_defaults(fn=cmd_pourquoi)
    q = sub.add_parser("preuve")
    q.add_argument("sha")
    q.add_argument("--repo", default="")
    q.set_defaults(fn=cmd_preuve)
    args = p.parse_args()
    args.root = os.path.abspath(args.root)
    return args.fn(args)


if __name__ == "__main__":
    sys.exit(main())
