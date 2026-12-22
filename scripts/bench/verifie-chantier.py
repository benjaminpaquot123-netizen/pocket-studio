#!/usr/bin/env python3
"""Checks the « banc fiable » work by program, not by eye (PLAN-RESTE 4.0, audit « banc crédible » A.10).

  python3 -I scripts/bench/verifie-chantier.py --resume <lot>/selftest-resume.txt [--root DIR] [--sans-git]

(a) verdicts.tsv, four criteria:
    1. an « appli » line has a proof: a test without the bench that exists (never a Bench* test), or a dated ❌
       trial on a device: an annotation « RECETTE tel-NN ❌ <device> … <date> » of its telephone or note cell that is
       one of the owner's trials of retours-benjamin.md (without that file: any « tel-NN … ❌ … date » segment, and
       the judge says the notes are absent). Every « tel-NN ✅/❌ » written on a line must be one of those trials;
    2. a « banc » line has a Bench* guard AND a proof without the bench (a test that exists outside Bench*):
       the bench judging itself is not a proof;
    3. the summary of the latest self-test is mandatory (« résumé absent » without it) and a guard is green
       only when the summary names it « vert : Class#method »; the summary is read only when it is sealed for
       the code judged (audit « banc crédible » 2, P3): it names « code testé : <arbre> », the stamp beside it
       (selftest.ok) seals it (« resume: <sha256> », « code: <arbre> »), that tree is the code here
       (tampon.sh code) and its lot's junit/ gives it (tampon.sh resultats), or it is a portal trace committed by
       « Portal traces of the merge … » (review of the « portail » lot, G1). Else « résumé refusé » and no guard is
       green;
    4. a « corrigé » line is in base.tsv with its round and its commit cell names a commit that exists.
    Also: every proof names a test that exists: a Kotlin « Class#method », or an engine host test
    « engine/host-tests/<file>#<function> » defined in that file and registered in a PS_*_TESTS list (A.12);
    every @KnownDefect(id) in the tests has a line « appli » citing its test, one of them with the id in its
    « garde_id » column; a line's garde_id is carried by one of its proofs (a @KnownDefect, or an engine test
    registered as « known_defect_<id> », which the C++ runner prints as « KNOWN DEFECT still there »).
    --preuves ITEM prints the proofs read on that line and stops.
    Audit « banc crédible » 2, D1: a lot of seats from round 6 on keeps its self-test's summary, stamp and judge
    (« lot sans trace du portail »); with git, a « Merge team … » made under the traces rule has its traces under
    docs/audits/ultra/portail/ (« fusion sans trace du portail »).
(b) git log: a « vert: » commit closes the oldest open « rouge: » commit OF THE SAME TEST (same subject after
    the prefix, or a test the red names or adds that the green's message names, or the red's topic: a camelCase word
    of its subject before « ( » that is a class or the start of a function of a test file the red adds or changes,
    named in the green's subject before « ( »; a green closes at most one red per topic). A green of another test
    closes nothing. Lot « juge8 »: a red of several tests pairs a green for each: a green that closes no open red pairs
    an earlier red already closed when it names « Class#method » of one of that red's tests no green named yet, changes
    code, and is of that red's lot (review G1: the red on its first-parent line, no « Merge team … » between, the green
    that closed the red on that line too) (each test once; a green
    that closed the red by its subject, a topic, a replay or a named pair claims all of its tests). The evidence of
    rouges-constates/ ([red_seen]) naming a test a red adds closes that red the same way. A green (not a merge) that takes @KnownDefect off a test (kept, still @Test, never @Ignore) whose
    « Class#method » its message names, and that touches code outside the tests (or says « sans code : <raison> »),
    is a pair on its own, when that guard was put there by a « rouge: » commit naming the guarded test, or in an
    ancestor of the discipline's first red (8f36fa3): that guard, failing with the defect's message in the parent,
    was the red. The guard's origin is followed through renamed classes, reformatted annotations and moved files.
    Commits are read from 8f36fa3 on by ancestry, never by date. A green whose red was an existing test seen failing in
    a run is a pair by its evidence kept under docs/audits/ultra/rouges-constates/<green sha>/ (rouge.txt and the
    JUnit XML: [red_seen]; lot « juge8 »: the green may touch test files but not that test's function, and when its
    message does not name the test, vert.xml shows it passing on the green). A checked line of banc-fiable-journal.md (« - [x] 4.2 … », ids 4.x to 7.x, R.x, A.x) carries
    « preuve: rouge <sha> / vert <sha> » naming such a pair, or « preuve: script <path> » (a figure computed
    by a script that exists).
(c) recette.json <-> verdicts: every « recette tel-NN » cited by an open undecided line exists in the
    checklist, and every checklist item is cited by some line.
Prints one line per gap, then « chantier : N écarts ». Exit 1 when N > 0. Standard library only.
"""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
from functools import lru_cache

TEST_ROOT = os.path.join("app", "src", "test", "java")
PROOF = re.compile(r"([A-Z][A-Za-z0-9_]*)[#.]([a-z][A-Za-z0-9_]*)")
ENGINE_PROOF = re.compile(r"(engine/host-tests/[A-Za-z0-9_./-]+)#([A-Za-z_][A-Za-z0-9_]*)")
# A function's name: an identifier, or (lot « juge6 ») the whole name of a Kotlin test in backticks,
# « fun `vert - a swallowed touch is touched again`() » being that one test, never its first word.
NAME = r"`?((?<=`)[^`\n]+(?=`)|[A-Za-z0-9_]+)"
# Positional or named id (« @KnownDefect("X", …) », « @KnownDefect(id = "X", …) »: review of « banc-fin », case E).
KNOWN_DEFECT = re.compile(r'@KnownDefect\(\s*(?:id\s*=\s*)?"([^"]+)"[^)]*\)\s*(?:@[A-Za-z]+(?:\([^)]*\))?\s*)*fun\s+' + NAME)


def read_tsv(path):
    rows, header = [], None
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            cells = line.split("\t")
            if header is None:
                header = cells
                continue
            rows.append(dict(zip(header, cells + [""] * (len(header) - len(cells)))))
    return rows


def test_sources(root):
    """{ClassName: its own source text}: a file's text cut at each top-level class declaration, so a method is
    attributed to the class it belongs to (unit tests, instrumented tests and project-model's tests: TEST_DIRS)."""
    out = {}
    for sub in TEST_DIRS:
        for d, _, files in os.walk(os.path.join(root, *sub.split("/"))):
            for name in files:
                if not name.endswith(".kt"):
                    continue
                text = open(os.path.join(d, name), encoding="utf-8", errors="replace").read()
                decl = list(re.finditer(r"^(?:internal |private |open |abstract |data )*class\s+([A-Za-z0-9_]+)", text, re.M))
                for i, m in enumerate(decl):
                    end = decl[i + 1].start() if i + 1 < len(decl) else len(text)
                    out[m.group(1)] = out.get(m.group(1), "") + text[m.start():end]
    return out


DECL = re.compile(r"\bclass\s+([A-Za-z0-9_]+)(?:\s*<[^>{]*>)?\s*(?:constructor\s*)?")
PARENT = re.compile(r"\s*:\s*([A-Za-z0-9_.]+)\s*\(")


def _after_parens(text, i):
    """The index after the balanced « ( … ) » that starts at text[i] (nested calls in default values), or i."""
    if i >= len(text) or text[i] != "(":
        return i
    depth = 0
    for j in range(i, len(text)):
        depth += {"(": 1, ")": -1}.get(text[j], 0)
        if depth == 0:
            return j + 1
    return i


def seat_class(sources, cls, depth=0):
    """Lot « verdicts »: the class inherits HumanTester (itself or through a base class): a seat of the bench, whatever
    its name. Read from the class's declaration, « class Name(…) : Parent(… », its constructor's parentheses balanced
    (review of « verdicts »: default values calling functions hid the parent)."""
    if depth > 6:
        return False
    text = sources.get(cls, "")
    d = next((d for d in DECL.finditer(text) if d.group(1) == cls), None)
    m = d and PARENT.match(text, _after_parens(text, d.end()))
    if not m:
        return False
    parent = m.group(1).rsplit(".", 1)[-1]
    return parent == "HumanTester" or seat_class(sources, parent, depth + 1)


def method_exists(sources, cls, method):
    """A function of that name, its whole name (review of « juge6 », G1: « vert - x » is not « vert - x y »)."""
    text = sources.get(cls)
    return text is not None and any(m.group(1) == method for m in FUN.finditer(text))


def without_comments(text, keep_lines=False):
    """The Kotlin text with its comments blanked (strings kept): « // fun x » is no function. keep_lines: a block
    comment leaves its line breaks, each line of the text stays at its number."""
    out, i, n = [], 0, len(text)
    while i < n:
        if text.startswith("//", i):
            j = text.find("\n", i)
            i = n if j < 0 else j
            continue
        if text.startswith("/*", i):
            j = text.find("*/", i + 2)
            k = n if j < 0 else j + 2
            out.append("\n" * text.count("\n", i, k) if keep_lines else " ")
            i = k
            continue
        if text.startswith('"""', i):
            j = text.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append(text[i:j])
            i = j
            continue
        if text[i] in "\"'":
            j = i + 1
            while j < n and text[j] != text[i] and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            out.append(text[i:j + 1])
            i = j + 1
            continue
        out.append(text[i])
        i += 1
    return "".join(out)


def test_runs(sources, cls, method):
    """Audit « banc crédible » 2, P5: the proof is a test that runs: a function of the class (comments aside) with
    @Test and without @Ignore/@Disabled ([still_runs])."""
    text = sources.get(cls)
    return text is not None and still_runs(without_comments(text), method)


def proofs(cell):
    """Class#method references in a cell (« - » or free text without one gives none)."""
    return [(c, m) for c, m in PROOF.findall(ENGINE_PROOF.sub(" ", cell or "")) if c[0].isupper()]


def engine_proofs(cell):
    """« engine/host-tests/<file>#<function> » references in a cell."""
    return ENGINE_PROOF.findall(cell or "")


def engine_test(root, path, fn):
    """(defined, registered name or None) of an engine host test: « static void fn( » in the file, and
    « {"name", ns::fn} » in one of its PS_*_TESTS lists (what main() runs)."""
    if ".." in path.split("/"):
        return False, None
    try:
        text = open(os.path.join(root, path), encoding="utf-8", errors="replace").read()
    except OSError:
        return False, None
    defined = re.search(r"\bvoid\s+" + re.escape(fn) + r"\s*\(", text) is not None
    listed = "".join(m.group(0) for m in re.finditer(r"^#define\s+PS_[A-Z0-9_]+_TESTS\b(?:.*\\\n)*.*$", text, re.M))
    m = re.search(r'\{\s*"([A-Za-z0-9_]+)"\s*,\s*(?:[A-Za-z0-9_]+::)*' + re.escape(fn) + r"\s*\}", listed)
    return defined, (m.group(1) if m else None)


def engine_guard_name(ident):
    return "known_defect_" + re.sub(r"[^a-z0-9]+", "_", ident.lower())


def green_in_resume(resume_text, cls, method):
    """Green only when the summary names it « vert : Class#method » (selftest-verdict.py): a guard that is red,
    quarantined, skipped or that did not run at all is not green. No summary: not judged here (see « résumé absent »)."""
    if resume_text is None:
        return True
    return re.search(r"^vert : " + re.escape(cls) + "#" + re.escape(method) + r"\s*$", resume_text, re.M) is not None


HERE = os.path.dirname(os.path.abspath(__file__))


def code_here(root):
    """The tree id of root's working files but docs/ (tampon.sh code), or None."""
    try:
        r = subprocess.run(["bash", os.path.join(HERE, "tampon.sh"), "code", root], capture_output=True, encoding="utf-8", errors="replace", timeout=300)
    except (subprocess.SubprocessError, OSError):
        return None
    out = r.stdout.strip()
    return out if r.returncode == 0 and re.fullmatch(r"[0-9a-f]{40,64}", out) else None


def unsealed(root, resume_path):
    """Why the summary may not be read for the code of root (audit « banc crédible » 2, P3), or None when it may."""
    with open(resume_path, "rb") as f:
        raw = f.read()
    named = re.findall(r"^code testé : (\S+)\s*$", raw.decode("utf-8", "replace"), re.M)
    if not named:
        return "il ne nomme pas le code testé (« code testé : <arbre> », écrit par selftest.sh)"
    lot = os.path.dirname(os.path.abspath(resume_path))
    stamp_path = os.path.join(lot, "selftest.ok")
    if not os.path.isfile(stamp_path):
        return "pas de tampon à côté (selftest.ok)"
    stamp = open(stamp_path, encoding="utf-8", errors="replace").read()
    if not re.search(r"^resume: " + hashlib.sha256(raw).hexdigest() + r"$", stamp, re.M):
        return "le tampon ne scelle pas ce résumé (changé après le selftest ?)"
    if not re.search(r"^code: " + re.escape(named[-1]) + r"$", stamp, re.M):
        return "le tampon ne scelle pas le code qu'il nomme"
    here = code_here(root)
    if here is None:
        return "le code d'ici n'a pas pu être calculé (tampon.sh code)"
    if here != named[-1]:
        return f"résumé d'un autre code (testé : {named[-1][:12]}, ici : {here[:12]})"
    # Review of the « portail » lot (G1): « resume: » and « code: » anyone can compute; the stamp is worth something only
    # with the JUnit results it seals (replayed by tampon.sh, the classes expected read from root's sources), or as a
    # portal trace committed by fusion-equipes.sh.
    if os.path.isdir(os.path.join(lot, "junit")):
        r = subprocess.run(["bash", os.path.join(HERE, "tampon.sh"), "resultats", lot, os.path.abspath(root),
                            os.path.abspath(resume_path)],
                           capture_output=True, encoding="utf-8", errors="replace")
        if r.returncode != 0:
            return "ses résultats JUnit ne donnent pas ce résumé vert, ou le tampon ne les scelle pas"
    elif not committed_trace(root, resume_path):
        return ("ni résultats JUnit à côté (junit/), ni trace du portail commitée par « Portal traces of the merge … » : "
                "un tampon sans eux s'écrit à la main")
    return None


def committed_trace(root, resume_path):
    """The summary and its stamp are a portal trace: under docs/audits/ultra/portail/, as committed, the last commit
    that touched each of them being a « Portal traces of the merge … » (fusion-equipes.sh; a team branch never touches that folder)."""
    rel = os.path.relpath(os.path.realpath(resume_path), os.path.realpath(root)).replace(os.sep, "/")
    if not rel.startswith(PORTAL_TRACES.replace(os.sep, "/") + "/"):
        return False
    for f in (rel, os.path.dirname(rel) + "/selftest.ok"):
        if subprocess.run(["git", "-C", root, "ls-files", "--error-unmatch", f], capture_output=True).returncode != 0:
            return False
        if subprocess.run(["git", "-C", root, "diff", "--quiet", "HEAD", "--", f], capture_output=True).returncode != 0:
            return False
        try:
            last = _git(root, "log", "-1", "--format=%s", "--", f).strip()
        except (subprocess.SubprocessError, OSError):
            return False
        if not last.startswith("Portal traces of the merge "):
            return False
    return True


def dated_failed_trial(v, trials=None):
    """A dated ❌ trial on a device. With the owner's notes ([trials], see [owner_trials]): a ❌ annotation of the line
    that is one of their trials, whole ([tied_marks]). Without them: one « ; » segment of the telephone or note cell with
    tel-NN, ❌ and a date (nothing to tie it to: the judge says the notes are absent)."""
    if trials is not None:
        return "❌" in tied_marks(v, trials)
    for cell in (v.get("telephone", ""), v.get("note", "")):
        for part in cell.split(";"):
            if re.search(r"\btel-\d+", part) and "❌" in part and re.search(r"\b20\d\d-\d\d-\d\d\b", part):
                return True
    return False


TRIAL_BULLET = re.compile(r"^- (20\d\d-\d\d-\d\d)\b(.*)$")
TRIAL_ALONE = re.compile(r"recette (tel-\d+) = (✅|❌)")
TRIAL_IN_LIST = re.compile(r"^\s+- (tel-\d+) (✅|❌)")
TRIAL_KEPT = re.compile(r"^(.*?)\b(tel-\d+)\b.*\bRésultat retenu : (✅|❌)")


def _device(text):
    m = re.search(r"téléphone|tablette", text)
    return m.group(0) if m else None


def owner_trials(root):
    """The owner's trials of the checklist written in retours-benjamin.md, as (tel-NN, mark, device, date): a
    « tel-NN ✅/❌ » sub-bullet of a dated bullet « <device>, recette n/m », a dated bullet « recette tel-NN = ✅/❌ »,
    or a dated bullet « <device>, tel-NN … Résultat retenu : ✅/❌ »."""
    path = notes_path(root)
    if not os.path.isfile(path):
        return []
    trials, date, device = [], None, None
    for line in open(path, encoding="utf-8", errors="replace").read().splitlines():
        m = TRIAL_BULLET.match(line)
        if m:
            date, device = None, None
            alone = TRIAL_ALONE.search(m.group(2))
            if alone:
                dev = _device(m.group(2)[:alone.start()])
                if dev:
                    trials.append((alone.group(1), alone.group(2), dev, m.group(1)))
            else:
                head = re.search(r"^(.*?)\brecette \d+/\d+", m.group(2))
                kept = TRIAL_KEPT.search(m.group(2))
                if head and _device(head.group(1)):
                    date, device = m.group(1), _device(head.group(1))
                elif kept and _device(kept.group(1)):
                    trials.append((kept.group(2), kept.group(3), _device(kept.group(1)), m.group(1)))
            continue
        m = TRIAL_IN_LIST.match(line)
        if m and date:
            trials.append((m.group(1), m.group(2), device, date))
        elif not line.startswith(" "):
            date, device = None, None
    return trials


def records_trial(v, tel, mark, device, date):
    """« RECETTE tel-NN <mark> <device> … <date> » in one « ; » segment of the telephone or note cell."""
    wanted = re.compile(r"RECETTE\s+" + tel + r"\s+" + mark + r"\s+" + device + r"\b[^;]*\b" + date + r"\b")
    return any(wanted.search(part) for cell in (v.get("telephone", ""), v.get("note", "")) for part in cell.split(";"))


def trial_gaps(root, verdicts):
    gaps = []
    for tel, mark, device, date in owner_trials(root):
        missing = "essai de retours-benjamin.md absent de verdicts.tsv"
        citing = [v for v in verdicts if re.search(r"\b" + tel + r"\b", v.get("telephone", ""))]
        if not citing:
            gaps.append(f"{tel} {mark} {device} {date} : {missing} (aucune ligne ne cite {tel})")
        gaps += [f"{v.get('item', '?')} : {missing} (attendu « RECETTE {tel} {mark} {device} {date} »)"
                 for v in citing if not records_trial(v, tel, mark, device, date)]
    return gaps


CLAIM = re.compile(r"(?:\brecette\s+)?\b(tel-\d+)\b[\s:=]*(✅|❌)", re.I)


def trial_claims(v):
    """Every « tel-NN ✅/❌ » written in a line's telephone or note cell, whatever is around it (the word RECETTE or not,
    upper or lower case, first of its « ; » segment or behind another): (number, mark, its text up to the next one or
    the end of the segment, the same text from the word « recette » when it carries one)."""
    out = []
    for cell in (v.get("telephone", ""), v.get("note", "")):
        for part in cell.split(";"):
            found = list(CLAIM.finditer(part))
            for i, m in enumerate(found):
                end = found[i + 1].start() if i + 1 < len(found) else len(part)
                out.append((m.group(1).lower(), m.group(2), part[m.start(1):end], part[m.start():end].strip()))
    return out


def is_owner_trial(claim, trials):
    """The claim is one of the owner's trials, whole: « RECETTE tel-NN <mark> <device> … <date> » ([records_trial])."""
    tel, mark, _, text = claim
    return any(records_trial({"note": text}, *t) for t in trials if t[0] == tel and t[1] == mark)


def tied_marks(v, trials):
    """The marks (✅, ❌) of the line's annotations that are trials of the owner's notes."""
    return {c[1] for c in trial_claims(v) if is_owner_trial(c, trials)}


def notes_path(root):
    return os.path.join(root, "docs", "audits", "ultra", "retours-benjamin.md")


def annotation_gaps(root, verdicts):
    """The reverse of [trial_gaps]: each « tel-NN ✅/❌ » of a line's telephone or note cell ([trial_claims]) is one of the
    owner's trials, whole (the word RECETTE, number, mark, device, date). Without the owner's notes nothing can be
    compared: that is one gap, as long as the verdicts carry such annotations."""
    claims = [(v, c) for v in verdicts for c in trial_claims(v)]
    if not os.path.isfile(notes_path(root)):
        return [f"retours-benjamin.md absent : les annotations d'essai de verdicts.tsv ne peuvent pas être vérifiées "
                f"({len(claims)} annotation(s) d'essai, aucune rattachée à un essai du propriétaire)"] if claims else []
    trials = owner_trials(root)
    return [f"{v.get('item', '?')} : annotation « RECETTE » sans essai correspondant dans retours-benjamin.md (« {c[3]} »)"
            for v, c in claims if not is_owner_trial(c, trials)]


PAD_KEY = re.compile(r"padlive|(?<![a-z])pad_")


def dated_trial(v, trials=None):
    """A dated trial on a device, whatever its mark: with the owner's notes, an annotation of the line that is one of
    their trials ([tied_marks]); without them, one « ; » segment with tel-NN, ✅ or ❌, and a date."""
    if trials is not None:
        return bool(tied_marks(v, trials))
    for cell in (v.get("telephone", ""), v.get("note", "")):
        for part in cell.split(";"):
            if re.search(r"\btel-\d+", part) and re.search("✅|❌", part) and re.search(r"\b20\d\d-\d\d-\d\d\b", part):
                return True
    return False


DEVICE_OK = re.compile(r"\bOK\b[^;]*\b(téléphone|tablette)\b[^;]*\b20\d\d-\d\d-\d\d\b")


def seen_working(v, trials=None):
    """The line was seen working on a device: a ✅ annotation tied to one of the owner's trials ([tied_marks]; without
    the notes, a « ; » segment with tel-NN, ✅ and a date), or « OK … téléphone/tablette … <date> » in one segment of
    the telephone or note cell (a device trial written before the checklist, e.g. videos)."""
    if trials is not None:
        if "✅" in tied_marks(v, trials):
            return True
    else:
        for cell in (v.get("telephone", ""), v.get("note", "")):
            for part in cell.split(";"):
                if re.search(r"\btel-\d+", part) and "✅" in part and re.search(r"\b20\d\d-\d\d-\d\d\b", part):
                    return True
    return any(DEVICE_OK.search(part) for cell in (v.get("telephone", ""), v.get("note", "")) for part in cell.split(";"))


def closure_gaps(verdicts, trials=None):
    """Tour 11, VERD-MAJ: a « banc » line seen working on a device ([seen_working]) is closed, etat « fermé »; « fermé »
    is only for such a line (an app defect is « corrigé » through base.tsv, never « fermé »)."""
    gaps = []
    for v in verdicts:
        item, etat, verdict = v.get("item", "?"), v.get("etat"), v.get("verdict")
        if etat == "fermé":
            if verdict != "banc":
                gaps.append(f"{item} : « fermé » réservé à un verdict « banc » (verdict {verdict})")
            elif not seen_working(v, trials):
                gaps.append(f"{item} : « fermé » sans essai ✅ daté sur un appareil")
        elif verdict == "banc" and etat == "ouvert" and seen_working(v, trials):
            gaps.append(f"{item} : verdict « banc » vu juste sur un appareil (essai ✅ daté) mais encore « ouvert » : à passer « fermé »")
    return gaps


_EXISTING = set()  # (root, full sha) already found: a commit does not leave a repository while the judge reads it


def commit_exists(root, sha):
    if (root, sha) in _EXISTING:
        return True
    try:
        found = subprocess.run(["git", "-C", root, "cat-file", "-e", sha + "^{commit}"], capture_output=True, timeout=60).returncode == 0
    except (subprocess.SubprocessError, OSError):
        return False
    if found and re.fullmatch(r"[0-9a-f]{40}", sha):
        _EXISTING.add((root, sha))
    return found


TRACES = ("selftest-resume.txt", "selftest.ok", "selftest-chantier.txt")
PORTAL_TRACES = os.path.join("docs", "audits", "ultra", "portail")
# The first round whose lots keep their portal traces (audit « banc crédible » 2, D1: rounds 1 to 5 were run before).
TRACED_ROUND = 6


def lot_trace_gaps(root):
    """D1: a lot of seats (docs/audits/ultra/sieges/tour-N/lot*/, N ≥ TRACED_ROUND) keeps its self-test's summary, stamp
    and judge beside its seats."""
    gaps, seats = [], os.path.join(root, "docs", "audits", "ultra", "sieges")
    for tour in sorted(os.listdir(seats)) if os.path.isdir(seats) else []:
        m = re.fullmatch(r"tour-(\d+)", tour)
        if not m or int(m.group(1)) < TRACED_ROUND:
            continue
        for lot in sorted(os.listdir(os.path.join(seats, tour))):
            where = os.path.join(seats, tour, lot)
            if lot.startswith("lot") and os.path.isdir(where):
                missing = [t for t in TRACES if not os.path.isfile(os.path.join(where, t))]
                if missing:
                    gaps.append(f"docs/audits/ultra/sieges/{tour}/{lot} : lot sans trace du portail ({', '.join(missing)})")
    return gaps


def merge_trace_gaps(root):
    """D1: every « Merge team … » made by a fusion-equipes.sh that writes the portal's traces (its first parent's script
    names docs/audits/ultra/portail) has them: a fusion.txt naming it under docs/audits/ultra/portail/, with the
    self-test's summary, stamp and judge beside it."""
    traced = set()
    base = os.path.join(root, PORTAL_TRACES)
    for d in sorted(os.listdir(base)) if os.path.isdir(base) else []:
        fusion = os.path.join(base, d, "fusion.txt")
        if os.path.isfile(fusion) and all(os.path.isfile(os.path.join(base, d, t)) for t in TRACES):
            traced |= set(re.findall(r"^fusion: ([0-9a-f]{40})\s*$", open(fusion, encoding="utf-8", errors="replace").read(), re.M))
    try:
        merges = _git(root, "log", "--merges", "--format=%H%x1f%h%x1f%s").splitlines()
    except (subprocess.SubprocessError, OSError) as e:
        return [f"git log impossible : {e}"]
    gaps = []
    for line in merges:
        full, short, subject = line.split("\x1f", 2)
        if not subject.startswith("Merge team ") or full in traced:
            continue
        script = _show(root, full + "^1", "scripts/bench/fusion-equipes.sh") or ""
        if PORTAL_TRACES.replace(os.sep, "/") in script:
            gaps.append(f"{short} « {subject[:70]} » : fusion sans trace du portail")
    return gaps


def check(root, resume_path=None, with_git=True):
    gaps = []
    ultra = os.path.join(root, "docs", "audits", "ultra")
    verdicts = read_tsv(os.path.join(ultra, "verdicts.tsv"))
    sources = test_sources(root)
    resume = None
    if not resume_path:
        gaps.append("résumé absent : --resume <selftest-resume.txt> est obligatoire (le dernier selftest.sh l'écrit dans son lot)")
    elif not os.path.isfile(resume_path):
        gaps.append(f"résumé absent : {resume_path} introuvable")
    else:
        why = unsealed(root, resume_path)
        if why:
            gaps.append(f"résumé refusé : {why} ({resume_path}) : aucune garde n'y est verte")
            resume = ""
        else:
            resume = open(resume_path, encoding="utf-8", errors="replace").read()
    base = {r.get("cle"): r for r in read_tsv(os.path.join(ultra, "base.tsv"))}
    # The owner's trials, when his notes are there: only an annotation tied to one of them is a proof.
    trials = owner_trials(root) if os.path.isfile(notes_path(root)) else None

    for v in verdicts:
        item = v.get("item", "?")
        verdict, etat = v.get("verdict", ""), v.get("etat", "")
        without_bench, carried = 0, set()
        gid = (v.get("garde_id") or "").strip().strip("-")
        for cls, m in proofs(v.get("preuve_appli")):
            if cls.startswith("Bench"):
                gaps.append(f"{item} : preuve d'appli {cls}#{m} est un test du banc")
            elif seat_class(sources, cls):
                gaps.append(f"{item} : preuve d'appli {cls}#{m} est un test du banc (hérite de HumanTester)")
            elif not method_exists(sources, cls, m):
                gaps.append(f"{item} : preuve d'appli {cls}#{m} introuvable")
            elif not test_runs(sources, cls, m):
                gaps.append(f"{item} : preuve d'appli {cls}#{m} n'est pas un test qui tourne (@Test absent, @Ignore, ou en commentaire)")
            else:
                without_bench += 1
                carried |= {kid for kid, method in KNOWN_DEFECT.findall(sources.get(cls, "")) if method == m}
        for path, fn in engine_proofs(v.get("preuve_appli")):
            defined, name = engine_test(root, path, fn)
            if not defined:
                gaps.append(f"{item} : preuve d'appli {path}#{fn} introuvable")
            elif name is None:
                gaps.append(f"{item} : preuve d'appli {path}#{fn} non enregistrée dans une liste PS_*_TESTS")
            else:
                without_bench += 1
                carried |= {g for g in (gid,) if engine_guard_name(g) == name}
        if gid and gid not in carried:
            gaps.append(f"{item} : garde_id {gid} porté par aucune de ses preuves (@KnownDefect(\"{gid}\") ou test moteur {engine_guard_name(gid)})")
        guards = proofs(v.get("garde_banc"))
        for cls, m in guards:
            if not method_exists(sources, cls, m):
                gaps.append(f"{item} : garde {cls}#{m} introuvable")
            elif not green_in_resume(resume, cls, m):
                gaps.append(f"{item} : garde {cls}#{m} pas verte dans le dernier selftest")
        if verdict == "appli" and not without_bench and not dated_failed_trial(v, trials):
            gaps.append(f"{item} : verdict « appli » sans preuve (ni test sans banc existant, ni essai ❌ daté)")
        if verdict == "appli" and etat == "ouvert" and without_bench and not carried and not dated_failed_trial(v, trials):
            gaps.append(f"{item} : verdict « appli » dont la preuve n'est ni @KnownDefect ni un essai ❌ daté "
                        f"(un test vert ne prouve pas un défaut ouvert)")
        if verdict in ("appli", "banc") and PAD_KEY.search(v.get("cle", "")) and not without_bench and not dated_trial(v, trials):
            gaps.append(f"{item} : verdict pad-timing sans preuve hors banc (les pads du banc sont une copie de ClipLauncher (A.16), "
                        f"pas le moteur : il faut un test hors Bench*, un test moteur ou un essai daté sur un appareil)")
        if verdict == "banc":
            if not any(c.startswith("Bench") for c, _ in guards):
                gaps.append(f"{item} : verdict « banc » sans garde Bench*")
            if not without_bench:
                gaps.append(f"{item} : verdict « banc » sans preuve sans banc (aucun test hors Bench* existant dans preuve_appli)")
        if etat == "corrigé":
            row = base.get(v.get("cle"))
            if row is None:
                gaps.append(f"{item} : « corrigé » absent de base.tsv ({v.get('cle')})")
            elif not (row.get("corrige_au") or "").strip() and row.get("etat") != "corrigé":
                gaps.append(f"{item} : « corrigé » sans tour dans base.tsv")
            shas = re.findall(r"\b[0-9a-f]{7,40}\b", v.get("commit", ""))
            if not shas:
                gaps.append(f"{item} : « corrigé » sans commit")
            elif with_git:
                gaps += [f"{item} : « corrigé », commit {c} introuvable" for c in shas if not commit_exists(root, c)]

    appli = [v for v in verdicts if v.get("verdict") == "appli"]
    for cls, text in sorted(sources.items()):
        for kid, method in KNOWN_DEFECT.findall(text):
            citing = [v for v in appli if f"{cls}#{method}" in v.get("preuve_appli", "")]
            if not citing:
                gaps.append(f"@KnownDefect {kid} ({cls}#{method}) sans ligne « appli » qui le cite")
            elif not any((v.get("garde_id") or "").strip() == kid for v in citing):
                gaps.append(f"@KnownDefect {kid} ({cls}#{method}) : aucune ligne qui le cite ne porte garde_id {kid} "
                            f"({', '.join(v.get('item', '?') for v in citing)})")

    gaps += lot_trace_gaps(root)
    gaps += trial_gaps(root, verdicts)
    gaps += annotation_gaps(root, verdicts)
    gaps += closure_gaps(verdicts, trials)

    try:
        checklist = json.load(open(os.path.join(root, "app", "src", "main", "assets", "recette.json"), encoding="utf-8"))
        ids = {i["id"] for i in checklist.get("items", [])}
    except (OSError, ValueError):
        ids = None
        gaps.append("recette.json illisible")
    if ids is not None:
        refs = {}
        for v in verdicts:
            for tel in re.findall(r"tel-\d+", v.get("telephone", "")):
                refs.setdefault(tel, []).append(v)
        for tel, rows in sorted(refs.items()):
            open_rows = [r for r in rows if r.get("verdict") == "non-tranché"]
            if open_rows and tel not in ids:
                gaps.append(f"{tel} cité par {', '.join(r['item'] for r in open_rows)} (non tranché) mais absent de recette.json")
        for tel in sorted(ids - set(refs)):
            gaps.append(f"{tel} de recette.json cité par aucune ligne de verdicts.tsv")
    return gaps


TEST_TOKEN = re.compile(r"[A-Za-z0-9_./]+(?:#|::)([A-Za-z0-9_]+)")
ADDED_TEST = re.compile(r"^\+\s*(?:fun|def|static void)\s+`?((?<=`)[^`\n]{12,}(?=`)|[A-Za-z0-9_]{12,})", re.M)
CHECKED = re.compile(r"^- \[x\] ((?:[4-7]\.\d+|[RA]\.\d+))\b(.*)$", re.M)
PAIR = re.compile(r"preuve\s*:\s*rouge\s+([0-9a-f]{7,40})\s*/\s*vert\s+([0-9a-f]{7,40})")
SCRIPT = re.compile(r"preuve\s*:\s*script\s+`?([A-Za-z0-9_./-]+)")


def _git(root, *args):
    """git's output, read as UTF-8 whatever its bytes (lot « juge8 »: a Latin-1 test file or message, a hunk header
    cut inside a character, killed the judge on a UnicodeDecodeError at the portal of « remix2 »)."""
    return subprocess.run(["git", "-C", root, *args], capture_output=True, encoding="utf-8", errors="replace", timeout=120, check=True).stdout


def _rest(subject):
    return subject.partition(":")[2].strip().lower()


def red_names(root, sha, message):
    """The tests a « rouge: » commit is about: the « Class#method » and « file::case » it names, and the test
    functions it adds (public ones, 12 letters or more: a helper called « tap » would match any sentence)."""
    names = {m.group(0) for m in TEST_TOKEN.finditer(message)} | {m.group(1) for m in TEST_TOKEN.finditer(message) if len(m.group(1)) >= 12}
    try:
        names |= set(ADDED_TEST.findall(_git(root, "show", sha, "--format=", "-U0")))
    except (subprocess.SubprocessError, OSError):
        pass
    return names


# Lot « banc6b »: a commit's topic, « rouge: SimpleNoDecibelTest (…) », « vert: SimpleNoDecibelTest and oneWordPerThing
# (…) »: the camelCase words (12 letters or more) of its subject before the first parenthesis.
# Review of « banc6b » (grave): a word of a « Class#method », « Class.method » or « file::case » is one test, never a
# topic (the names pair it): « vert: FooTest#other » closed « rouge: FooTest#one » by its class.
TOPIC = re.compile(r"(?<![A-Za-z0-9_#.:])([A-Za-z_][A-Za-z0-9_]*[a-z][A-Z][A-Za-z0-9_]*)(?![A-Za-z0-9_#:]|\.\w)")
TEST_FILE = re.compile(r"(?:^|/)src/(?:test|androidTest)/|(?:^|/)test_[^/]*\.py$|(?:^|/)host-tests/")


def topics(subject):
    head = subject.partition(":")[2].split("(", 1)[0]
    return {t for t in TOPIC.findall(head) if len(t) >= 12}


def red_topics(root, sha, subject):
    """The topics of a red that are in a test file it adds or changes (a class, or the start of a function): a topic
    found in no test file is only a word."""
    wanted = topics(subject)
    if not wanted:
        return set()
    try:
        files = [f for f in _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", "--root", sha).split() if TEST_FILE.search(f)]
    except (subprocess.SubprocessError, OSError):
        return set()
    found = set()
    for f in files:
        text = _show(root, sha, f) or ""
        found |= {t for t in wanted if t in text and _declaration(t).search(text)}
    return found


# One expression a name, compiled once a run (JUGE-RAPIDE): re keeps 512 of them only, and the judge looks for
# thousands of names in thousands of messages. « name in text » first: what it refuses, the expression refuses too.
@lru_cache(maxsize=None)
def _declaration(name):
    return re.compile(r"\b(?:class|object|fun|def)\s+`?" + re.escape(name))


@lru_cache(maxsize=None)
def _whole(name):
    return re.compile(r"(?<![A-Za-z0-9_])" + re.escape(name) + r"(?![A-Za-z0-9_])")


@lru_cache(maxsize=None)
def _whole_pair(cls, method):
    return re.compile(r"(?<![A-Za-z0-9_])" + re.escape(cls) + r"[#.]" + re.escape(method) + r"(?![A-Za-z0-9_])")


def _named_in(message, name):
    return name in message and _whole(name).search(message) is not None


def same_test(red, green):
    """red, green: (sha, subject, message, names). Same subject after the prefix, or the green names a test of the red."""
    if _rest(red[1]) == _rest(green[1]):
        return True
    return any(_named_in(green[2], n) for n in red[3])


def _test_key(name):
    """One test, however a message names it: « Class#method », « file::case » or the method alone."""
    return re.split(r"#|::", name)[-1]


def red_has_test(root, red, test):
    """Lot « juge8 »: « Class#method » is a test of the red: named so in it, or its method is a name the red reads
    ([red_names]) and the red adds or changes a test file that declares the class."""
    cls, _, method = test.split("[")[0].partition("#")
    if f"{cls}#{method}" in red[3]:
        return True
    if method not in red[3]:
        return False
    try:
        files = [f for f in _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", "--root", red[0]).split("\n")
                 if f and TEST_FILE.search(f)]
    except (subprocess.SubprocessError, OSError):
        return False
    return any(_declares(_show(root, red[0], f), cls) for f in files)


def red_tests(root, red):
    """Review of « juge8 » (G1): the « Class#method » of a red: those it names so, and the functions of the test files
    it adds or changes whose name the red reads ([red_names]), with the class that owns them ([class_methods])."""
    out = {n for n in red[3] if "#" in n}
    try:
        files = [f for f in _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", "--root", red[0]).split("\n")
                 if f and TEST_FILE.search(f) and f.endswith(".kt")]
    except (subprocess.SubprocessError, OSError):
        files = []
    for f in files:
        out |= {t for t in class_methods(without_comments(_show(root, red[0], f) or ""), False) if t.partition("#")[2] in red[3]}
    return out


def changes_code(root, sha):
    """The commit changes a file that is neither a test nor a document."""
    try:
        files = _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", sha + "^", sha).split("\n")
    except (subprocess.SubprocessError, OSError):
        return False
    return any(f and not TEST_FILE.search(f) and not f.startswith("docs/") for f in files)


def lot_line(root, red, green):
    """Review of « juge8 » (G1): the commits of the green's first-parent line after the red (full shas), when the red is
    on that line and the red is in no « Merge team … » merge of the integration that the green descends from (the same
    lot); else None."""
    try:
        red_full = _git(root, "rev-parse", red + "^{commit}").strip()
        rows = _git(root, "log", "--first-parent", "--format=%H%x1f%P%x1f%s", f"{red_full}..{green}").splitlines()
    except (subprocess.SubprocessError, OSError):
        return None
    if not rows or rows[-1].split("\x1f")[1].split(" ")[0] != red_full:
        return None
    # Second review (G3): no « Merge team … » merge descends from the red and is an ancestor of the green. It covers a
    # « Merge team » on the green's own line between them (the first pass's check) and a lot started from the tip of
    # another, merged lot's branch (that lot's commits are on its line, its « Merge team » beside it): another lot's red.
    try:
        merged = _git(root, "log", "--ancestry-path", "--merges", "--format=%s", f"{red_full}..{green}").splitlines()
    except (subprocess.SubprocessError, OSError):
        return None
    if any(s.startswith("Merge team ") for s in merged):
        return None
    return {r.split("\x1f")[0] for r in rows}


def claimed_by(red, message):
    """Lot « juge8 »: the tests of a red ([red_names]) a green's message names, one key per test."""
    return {_test_key(n) for n in red[3] if _named_in(message, n)}


def _commit(root, sha):
    """(short sha, subject, message, names) of a commit, or None."""
    try:
        out = _git(root, "show", "-s", "--format=%h%x1f%s%x1f%B", sha + "^{commit}")
    except (subprocess.SubprocessError, OSError):
        return None
    h, subject, message = out.split("\x1f", 2)
    return (h, subject, message, red_names(root, h, message) if subject.lower().startswith("rouge:") else set())


# The rouge/vert discipline began with the first « rouge: » commit (8f36fa3, 2026-11-08 18:29 UTC): a guard added in
# one of its ancestors could not come from a red, it counts as there before (Tour5AppProofTest's, 4168889). An ancestry,
# not a date: GIT_COMMITTER_DATE sets a date at will (review of « banc-fin », case C). --debut-discipline in a toy.
DISCIPLINE_START = "8f36fa3"
# inner, sealed, enum classes and named objects too: a guard in « inner class Hidden » is Hidden's (review of
# « banc-fin », m2 / case F2).
CLASS = re.compile(r"^\s*(?:(?:private|internal|public|abstract|open|data|inner|sealed|enum|final|annotation|value)\s+)*"
                   r"(?:class|object)\s+([A-Za-z0-9_]+)", re.M)
# METHODE-V4 astuce D: the pure Kotlin module's tests count too (a proof in project-model was « test absent », which
# forced the tuto4 exception of 14 November).
TEST_DIRS = ("app/src/test/java", "app/src/androidTest/java", "project-model/src/test/kotlin")
FUN = re.compile(r"\bfun\s+" + NAME)


def _open_braces(text):
    """For each position, the position of the innermost « { » still open there (or -1): strings, characters and
    comments skipped. Returned as a sorted list of (position, innermost open brace) changes."""
    stack, changes, i, n = [], [(0, -1)], 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            i = text.find("\n", i)
            i = n if i < 0 else i
            continue
        if text.startswith("/*", i):
            i = text.find("*/", i + 2)
            i = n if i < 0 else i + 2
            continue
        if text.startswith('"""', i):
            i = text.find('"""', i + 3)
            i = n if i < 0 else i + 3
            continue
        if c in "\"'":
            j = i + 1
            while j < n and text[j] != c and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            i = j + 1
            continue
        if c == "{":
            stack.append(i)
            changes.append((i + 1, i))
        elif c == "}" and stack:
            stack.pop()
            changes.append((i, stack[-1] if stack else -1))
        i += 1
    return changes


def class_methods(text, marked):
    """« Class#method » of the functions of a Kotlin file (marked: only those carrying @KnownDefect): the class is
    the one whose body is the innermost « { » open at the function (a nested helper class does not take its place)."""
    starts = [(m.start(), m.group(1)) for m in CLASS.finditer(text)]
    changes = _open_braces(text)

    def owner(pos):
        brace = next((b for at, b in reversed(changes) if at <= pos), -1)
        return next((name for start, name in reversed(starts) if start < brace), "") if brace >= 0 else ""
    if marked:
        return {f"{owner(m.start(2))}#{m.group(2)}" for m in KNOWN_DEFECT.finditer(text)}
    return {f"{owner(m.start(1))}#{m.group(1)}" for m in FUN.finditer(text)}


def _show(root, rev, path):
    try:
        return _git(root, "show", f"{rev}:{path}")
    except (subprocess.SubprocessError, OSError):
        return None


def guarded(root, rev, method):
    """The « Class#method » of rev's test files (any file) that carry @KnownDefect on a function named method."""
    try:
        listed = _git(root, "grep", "-l", "-F", "KnownDefect", rev, "--", *TEST_DIRS).splitlines()
    except (subprocess.SubprocessError, OSError):
        return set()
    found = set()
    for line in listed:
        text = _show(root, rev, line.split(":", 1)[1]) or ""
        found |= {t for t in class_methods(text, True) if t.endswith("#" + method)}
    return found


@lru_cache(maxsize=None)
def _guard_commits(root):
    """The commits (not merges, newest first) whose diff adds or takes off a « KnownDefect » line in the tests."""
    try:
        return tuple(_git(root, "log", "--no-merges", "--format=%H", "-G", "KnownDefect", "--", *TEST_DIRS).split())
    except (subprocess.SubprocessError, OSError):
        return ()


_ANCESTRY = {}  # (root, a, b) -> git's answer, full shas only (« sha^ » too): it never changes


def _ancestor(root, a, b):
    if (root, a, b) in _ANCESTRY:
        return _ANCESTRY[root, a, b]
    rc = subprocess.run(["git", "-C", root, "merge-base", "--is-ancestor", a, b], capture_output=True).returncode
    if rc in (0, 1) and all(re.fullmatch(r"[0-9a-f]{40}\^?", x) for x in (a, b)):  # 128: git could not tell
        _ANCESTRY[root, a, b] = rc == 0
    return rc == 0


def guard_origin(root, sha, test):
    """(commit, « Class#method ») that put the guard on test (« Class#method ») lifted by sha: the newest commit before
    sha where a test file guards it and no test file of its parent does. Followed by class AND method (review of the
    « portail » lot, M3: the same method name in another class is another test): an annotation reformatted or a file
    moved keeps the same « Class#method » in the parent, so that commit is no origin; a class renamed is followed to
    its old name (the parent guards that method under a class this commit no longer guards it under)."""
    target, method = test, test.partition("#")[2]
    for h in _guard_commits(root):
        if h.startswith(sha) or not _ancestor(root, h, sha + "^"):
            continue
        now = guarded(root, h, method)
        if target not in now:
            continue
        before = guarded(root, h + "^", method)
        if target in before:
            continue
        renamed = sorted(before - now)
        if renamed:
            target = renamed[0]
            continue
        return h, target
    return None


def guard_from_red(root, sha, test):
    """True when the @KnownDefect on test (« Class#method ») that commit sha lifts came from a « rouge: » commit that
    names the guarded test, or from an ancestor of the discipline's start ([guard_origin]). Any other origin (a
    « chore: », the red of another test, a guard never seen added) is no red evidence (reviews of « pads-live » and
    « banc-fin »)."""
    found = guard_origin(root, sha, test)
    if found is None:
        return False
    origin, there = found
    if _ancestor(root, origin, DISCIPLINE_START):
        return True
    red = _commit(root, origin)
    return red is not None and red[1].lower().startswith("rouge:") and names(red[2], there)


# A function with its annotations and modifiers, its name whole ([NAME]).
ANNOTATED_FUN = re.compile(r"((?:@[A-Za-z.]+(?:\([^)]*\))?\s*)*)(?:(?:public|internal|suspend|open|override)\s+)*"
                           r"(?<![A-Za-z0-9_])fun\s+" + NAME)


def still_runs(text, method):
    """The function keeps @Test and no @Ignore/@Disabled (review of « banc-fin », case F), the function of exactly
    that name (review of « juge6 », G1: not a longer-named sibling, « <name> twice », whatever comes first)."""
    m = next((m for m in ANNOTATED_FUN.finditer(text) if m.group(2) == method), None)
    return m is not None and re.search(r"@(?:org\.junit\.)?Test\b", m.group(1)) is not None \
        and re.search(r"@(?:org\.junit\.)?(?:Ignore|Disabled)\b", m.group(1)) is None


def known_defects_lifted(root, sha):
    """The tests (« Class#method ») a commit takes @KnownDefect off, the test kept (review of the « partage » lot, (c)):
    their guard was the red (KnownDefectRule: the test failed with the defect's message until this commit), provided
    the guard came from a red ([guard_from_red]). A test deleted is not one; a merge lifts nothing (review of the
    « pads-live » lot, moyen: the lift must be a commit of its own). Review of « banc-fin » (B, F): the test still runs
    (@Test, no @Ignore), and the commit touches code outside the tests and docs/, or says why not on a line
    « sans code : <raison> »."""
    try:
        parents = _git(root, "rev-list", "--parents", "-n", "1", sha).split()[1:]
        if len(parents) != 1:
            return set()
        files = _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", sha + "^", sha).split()
        message = _git(root, "show", "-s", "--format=%B", sha)
    except (subprocess.SubprocessError, OSError):
        return set()
    code = [f for f in files if not f.startswith(TEST_DIRS) and not f.startswith("docs/")]
    if not code and not re.search(r"^sans code\s*:\s*\S", message, re.M | re.I):
        return set()
    lifted = set()
    for f in files:
        if not (f.startswith(TEST_ROOT.replace(os.sep, "/") + "/") and f.endswith(".kt")):
            continue
        before, after = _show(root, sha + "^", f), _show(root, sha, f)
        if before is None or after is None:
            continue
        gone = (class_methods(before, True) - class_methods(after, True)) & class_methods(after, False)
        lifted |= {t for t in gone if still_runs(after, t.partition("#")[2]) and guard_from_red(root, sha, t)}
    return lifted


RED_SEEN = os.path.join("docs", "audits", "ultra", "rouges-constates")


def test_in(root, rev, cls, method):
    """« Class#method » is a test of a test file of rev (the class that owns it, [class_methods]) that runs: @Test, no
    @Ignore/@Disabled ([still_runs]; third review of the « portail » lot, M9: a helper never fails in a run).
    Lot « juge7 »: or a test of the bench's own scripts ([py_test_in])."""
    try:
        listed = _git(root, "grep", "-l", "-F", method, rev, "--", *TEST_DIRS).splitlines()
    except (subprocess.SubprocessError, OSError):
        listed = []  # git grep exits 1 when nothing matches
    for l in listed:
        text = without_comments(_show(root, rev, l.split(":", 1)[1]) or "")
        if f"{cls}#{method}" in class_methods(text, False) and still_runs(text, method):
            return True
    try:
        scripts = _git(root, "ls-tree", "-r", "--name-only", rev, "--", "scripts/bench").splitlines()
    except (subprocess.SubprocessError, OSError):
        return False
    return any(PY_TEST_FILE.match(f) and py_test_in(_show(root, rev, f) or "", cls, method) for f in scripts)


# Lot « juge7 »: the folder of the bench's code that lives under the tests (HumanTester and its helpers).
BENCH_HELPERS = "app/src/test/java/com/pocketstudio/app/human/"
# Lot « juge7 »: the bench's own tests, unittest classes of scripts/bench/test_*.py (run with python3 -I).
PY_TEST_FILE = re.compile(r"^scripts/bench/test_[^/]*\.py$")


def py_test_in(text, cls, method):
    """« def method » is a test written right in « class cls(…) » of a bench script's tests: its name starts with
    « test » (unittest runs nothing else), no skip decorator above it. A def of another class, a nested def or a
    module-level def is not it."""
    in_cls = False
    lines = text.split("\n")
    for i, line in enumerate(lines):
        if re.match(r"class\s+" + re.escape(cls) + r"\s*[(:]", line):
            in_cls = True
            continue
        if line.strip() and not line[0].isspace() and not line.lstrip().startswith("#"):
            in_cls = False
        m = re.match(r"    def\s+([A-Za-z0-9_]+)\s*\(", line) if in_cls else None
        if m and m.group(1) == method:
            if not method.startswith("test"):
                return False
            j = i - 1
            while j >= 0 and lines[j].startswith("    @"):
                if re.match(r"    @(?:unittest\.)?(?:skip|expectedFailure)", lines[j]):
                    return False
                j -= 1
            return True
    return False


def _block_end(text, i):
    """The index after the « } » that closes the « { » at text[i] (comments already blanked; strings skipped)."""
    depth, n = 0, len(text)
    while i < n:
        if text.startswith('"""', i):
            j = text.find('"""', i + 3)
            i = n if j < 0 else j + 3
            continue
        c = text[i]
        if c in "\"'":
            j = i + 1
            while j < n and text[j] != c and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            i = j + 1
            continue
        if c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                return i + 1
        i += 1
    return n


def _owner(text, pos):
    """The class owning a function at pos, as [class_methods] reads it (« » at top level)."""
    starts = [(m.start(), m.group(1)) for m in CLASS.finditer(text)]
    brace = next((b for at, b in reversed(_open_braces(text)) if at <= pos), -1)
    return next((name for start, name in reversed(starts) if start < brace), "") if brace >= 0 else ""


def _fun_end(bare, fun_start, name_end):
    """The end of a Kotlin function whose « fun » is at fun_start and name ends at name_end (comments blanked): its
    block's closing brace, or an expression body and the lines indented under the « fun » line."""
    i = _after_parens(bare, bare.find("(", name_end))
    brace, eq = bare.find("{", i), bare.find("=", i)
    if brace >= 0 and (eq < 0 or brace < eq):
        return _block_end(bare, brace)
    line_start = bare.rfind("\n", 0, fun_start) + 1
    head = bare[line_start:fun_start]
    indent = len(head) - len(head.lstrip())
    end = bare.find("\n", i)
    while 0 <= end < len(bare) - 1:
        nxt = bare[end + 1:].split("\n", 1)[0]
        if nxt.strip() and len(nxt) - len(nxt.lstrip()) <= indent:
            break
        end = bare.find("\n", end + 1)
    return len(bare) if end < 0 else end


def without_other_tests(text, cls, method):
    """Review of « juge8 » (G2): a Kotlin test file, comments blanked, without its plain tests other than cls#method
    (a function whose only annotation is @Test: taken out whole, annotation, signature and body), whitespace runs made
    one space. What is left (the named test with its annotations, helpers, @Before, rules, fields, imports) is what a
    green regularised by rouges-constates/ may not change."""
    bare = without_comments(text)
    cut, at = [], 0
    for m in ANNOTATED_FUN.finditer(bare):
        if not re.fullmatch(r"@(?:org\.junit\.)?Test", m.group(1).strip()):
            continue
        if m.group(2) == method and _owner(bare, m.start(2)) == cls:
            continue
        cut.append(bare[at:m.start()])
        at = _fun_end(bare, bare.find("fun", m.start()), m.end(2))
    cut.append(bare[at:])
    return " ".join("".join(cut).split())


def red_seen(root, sha, message):
    """Review of the « portail » lot: a test that existed went red in a run, and this green fixes the app. Evidence in
    docs/audits/ultra/rouges-constates/<the green's full sha>/: rouge.txt (« parent: <the green's parent> »,
    « test: Classe#méthode ») and a JUnit XML of that run where that test fails. The test (« Classe#méthode »), or None
    unless all of it holds. Lot « juge8 » (a lot regularises without rewriting its history): the green changes a file
    that is neither a test nor a document; in the tests, it only changes Kotlin test files that were there, and in them
    only plain @Test functions other than the named one (review G2: [without_other_tests] is the same text in the
    parent and in the green; no bench test touched); a green whose message does not name the test needs vert.xml, the
    test run on the green, passing."""
    import xml.etree.ElementTree as ET
    try:
        full = _git(root, "rev-parse", sha + "^{commit}").strip()
        parents = _git(root, "rev-list", "--parents", "-n", "1", full).split()[1:]
        changed = [l.split("\t", 1) for l in _git(root, "diff-tree", "--no-commit-id", "--name-status", "-r", full + "^", full)
                   .split("\n") if "\t" in l]
    except (subprocess.SubprocessError, OSError):
        return None
    files = [f for _, f in changed]
    folder = os.path.join(root, RED_SEEN, full)
    try:
        facts = open(os.path.join(folder, "rouge.txt"), encoding="utf-8", errors="replace").read()
    except OSError:
        return None
    parent = re.search(r"^parent:\s*([0-9a-f]{40})\s*$", facts, re.M)
    test = re.search(r"^test:\s*(\S.*?)\s*$", facts, re.M)
    if len(parents) != 1 or not parent or parent.group(1) != parents[0] or not test or "#" not in test.group(1):
        return None
    if not any(not TEST_FILE.search(f) and not f.startswith("docs/") for f in files):
        return None
    cls, _, method = test.group(1).partition("#")
    bare = method.split("[")[0]
    # Second review of the « portail » lot (G2): the test exists, in the green's parent and in the green.
    for rev in (parents[0], full):
        if not test_in(root, rev, cls, bare):
            return None
    # Lot « juge8 », review G2: before, no test file touched at all (lot « juge7 »: nor a bench test); now a Kotlin test
    # file that was there, changed only in plain tests other than the named one.
    for status, f in changed:
        if not TEST_FILE.search(f):
            continue
        if status != "M" or not f.endswith(".kt") or not f.startswith(TEST_DIRS):
            return None
        before = without_other_tests(_show(root, parents[0], f) or "", cls, bare)
        if before != without_other_tests(_show(root, full, f) or "", cls, bare):
            return None
    if not names(message, test.group(1)) and _case_result(os.path.join(folder, "vert.xml"), cls, method) != "passes":
        return None
    for name in os.listdir(folder):
        if not name.endswith(".xml") or name == "vert.xml":
            continue
        try:
            cases = ET.parse(os.path.join(folder, name)).getroot().iter("testcase")
        except (ET.ParseError, OSError):
            continue
        for case in cases:
            if case.get("classname", "").rsplit(".", 1)[-1] == cls and case.get("name") == method \
                    and (case.find("failure") is not None or case.find("error") is not None):
                return test.group(1)
    return None


REPLAYED = os.path.join("docs", "audits", "ultra", "paires-rejouees")
# Review of the « verdicts » lot (grave): the replays' XML is the team's own word (the portal's fresh review never
# replays it, unlike rouges-constates/), so the rule closes only greens of the history written before it: ancestors of
# this commit (the lot's base). A green made later pairs by its words, or by red evidence the review replays.
# Lot « juge6 »: moved to that lot's base (db66a3ce, fx-int after the merges of testapk, oreille and mixwake): those
# lots wrote some reds and greens in other words (no test named in a green), history that is fixed now; their
# pairs are replayed (paires-rejouees/) or their greens' reds made by a mutation (rouges-mutes/) by the lot « juge6 »,
# which wrote none of that code. The first end was 92258b19 (lot « verdicts »).
# Lot « juge7 »: moved to that lot's base (1585bb46, fx-int after the lot rejeux6, whose pair d56efddf / 37e2c8ed and
# greens a95d9667, 2e2c5f3d are proven by replay or mutation; the first ends were 92258b19, then db66a3ce).
REPLAYS_UNTIL = "1585bb4672edd5e9f824f890966c1659398d79fc"


def _case_result(path, cls, method):
    """« fails », « passes » or None: the testcase Class#method of a JUnit XML ([cls] its simple name)."""
    import xml.etree.ElementTree as ET
    try:
        cases = ET.parse(path).getroot().iter("testcase")
    except (ET.ParseError, OSError):
        return None
    for case in cases:
        if case.get("classname", "").rsplit(".", 1)[-1] == cls and case.get("name") == method:
            if case.find("failure") is not None or case.find("error") is not None:
                return "fails"
            return None if case.find("skipped") is not None else "passes"
    return None


def replayed_red(root, sha, open_reds):
    """Lot « verdicts »: the open red a green closes by a replay, or None. Evidence in docs/audits/ultra/paires-rejouees/
    <the green's full sha>/: rejeu.txt (« rouge: <the red's full sha> », « test: Classe#méthode »), rouge.xml (the test
    run on the red: it fails) and vert.xml (run on the green: it passes). The red is still open, an ancestor of the
    green, and adds or names the test ([red_names]); the test runs in both ([test_in]). History is never rewritten: a
    red and its green written in other words (2026-11-08/09) pair by what they did, replayed."""
    try:
        full = _git(root, "rev-parse", sha + "^{commit}").strip()
    except (subprocess.SubprocessError, OSError):
        return None
    folder = os.path.join(root, REPLAYED, full)
    try:
        facts = open(os.path.join(folder, "rejeu.txt"), encoding="utf-8", errors="replace").read()
    except OSError:
        return None  # before the ancestry below: few greens have a replay, and git takes 54 ms to answer
    if not commit_exists(root, REPLAYS_UNTIL) or not _ancestor(root, full, REPLAYS_UNTIL):
        return None
    red = re.search(r"^rouge:\s*([0-9a-f]{40})\s*$", facts, re.M)
    test = re.search(r"^test:\s*" + TEST_NAME + r"\s*$", facts, re.M)
    if not red or not test:
        return None
    cls, method = test.group(1), test.group(2)
    # Lot « juge6 »: « test au vert: Classe#nom », the test under the name the green gave it, by a rename alone.
    renamed = re.search(r"^test au vert:\s*" + TEST_NAME + r"\s*$", facts, re.M)
    green_method = method
    if renamed:
        if renamed.group(1) != cls or not renamed_only(root, full, cls, method, renamed.group(2)):
            return None
        green_method = renamed.group(2)
    match = None
    for r in open_reds:
        try:
            if _git(root, "rev-parse", r[0] + "^{commit}").strip() == red.group(1):
                match = r
        except (subprocess.SubprocessError, OSError):
            continue
    if match is None or not _ancestor(root, red.group(1), full):
        return None
    if f"{cls}#{method}" not in match[3] and method not in match[3]:
        return None
    if not (test_in(root, red.group(1), cls, method) and test_in(root, full, cls, green_method)):
        return None
    if _case_result(os.path.join(folder, "rouge.xml"), cls, method) != "fails":
        return None
    if _case_result(os.path.join(folder, "vert.xml"), cls, green_method) != "passes":
        return None
    return match


# « Classe#méthode » in an evidence file: the method an identifier or a test's whole name in backticks (lot « juge6 »).
TEST_NAME = r"([A-Za-z0-9_]+)#([^#\s`](?:[^#\n`]*[^#\s`])?)"


def renamed_only(root, sha, cls, old, new):
    """Lot « juge6 »: commit sha renames the test cls#old to cls#new and changes nothing else of its file: a test file
    of its diff, old put back in place of new, is that file in its parent (the green's « rouge - » to « vert - »)."""
    if old == new:
        return False
    try:
        files = _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", sha + "^", sha).split("\n")
    except (subprocess.SubprocessError, OSError):
        return False
    for f in files:
        if not f.startswith(TEST_DIRS):
            continue
        before, after = _show(root, sha + "^", f), _show(root, sha, f)
        if before is None or after is None or f"{cls}#{new}" not in class_methods(after, False):
            continue
        back = FUN.sub(lambda m: m.group(0)[:m.start(1) - m.start()] + old if m.group(1) == new else m.group(0), after)
        if back == before:
            return True
    return False


MUTATED = os.path.join("docs", "audits", "ultra", "rouges-mutes")
HUNK = re.compile(r"^@@ -(\d+)(?:,(\d+))? \+(\d+)(?:,(\d+))? @@")


def _hunk_lines(diff):
    """The lines of a unified diff's hunks, as (file, sign, line number in the old file, in the new file, text): a
    line is read by its hunk's counts, never by its first characters alone (« --- » may be a line taken off)."""
    current, old, new, left_old, left_new = None, 0, 0, 0, 0
    for line in diff.splitlines():
        if left_old > 0 or left_new > 0:
            sign, text = line[:1], line[1:]
            if sign == "\\":
                continue
            yield current, sign, old, new, text
            if sign in (" ", ""):
                old, new, left_old, left_new = old + 1, new + 1, left_old - 1, left_new - 1
            elif sign == "-":
                old, left_old = old + 1, left_old - 1
            elif sign == "+":
                new, left_new = new + 1, left_new - 1
            else:
                left_old = left_new = 0
            continue
        h = HUNK.match(line)
        if h:
            old, new = int(h.group(1)), int(h.group(3))
            left_old = 1 if h.group(2) is None else int(h.group(2))
            left_new = 1 if h.group(4) is None else int(h.group(4))
        elif line.startswith("+++ "):
            current = line[4:].strip()
            current = current[2:] if current.startswith("b/") else current


def _added_at(root, sha, path):
    """The line numbers, in commit sha's path, of the lines sha added to it."""
    try:
        diff = _git(root, "show", "--format=", "-U0", sha, "--", path)
    except (subprocess.SubprocessError, OSError):
        return set()
    return {new for _, sign, _, new, _ in _hunk_lines(diff) if sign == "+"}


def _patch_applies(root, sha, patch):
    """The patch applies to commit sha's tree (checked in a scratch index, nothing written)."""
    import tempfile
    with tempfile.TemporaryDirectory() as tmp:
        env = dict(os.environ, GIT_INDEX_FILE=os.path.join(tmp, "index"))
        for args in (["read-tree", sha], ["apply", "--cached", "--check", patch]):
            if subprocess.run(["git", "-C", root, *args], env=env, capture_output=True, timeout=120).returncode != 0:
                return False
    return True


def mutated_red(root, sha):
    """Lot « juge6 » (the testapk lot's greens without a red): a green that brought its test with its fix has the red
    it lacks when its own fix, partly taken back, makes that test fail (the fiche's « retire la ligne corrigée, le test
    doit rougir »). Evidence in docs/audits/ultra/rouges-mutes/<the green's full sha>/: rejeu.txt (« test:
    Classe#méthode », a test the green adds: in it, not in its parent), mutation.patch (applies to the green; touches
    only code files the green changed, never a test; it only takes lines off, each a line of code, neither blank nor a
    comment, that the green added at that very place: review of « juge6 », M1), rouge.xml (the test run on the green with the patch: it fails) and
    vert.xml (on the green: it passes). Only greens of the history before [REPLAYS_UNTIL], as the replays: the XML is
    the team's word, the patch is there for the review to replay."""
    try:
        full = _git(root, "rev-parse", sha + "^{commit}").strip()
        parents = _git(root, "rev-list", "--parents", "-n", "1", full).split()[1:]
        files = _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", full + "^", full).split("\n")
    except (subprocess.SubprocessError, OSError):
        return False
    if len(parents) != 1:
        return False
    folder = os.path.join(root, MUTATED, full)
    try:
        facts = open(os.path.join(folder, "rejeu.txt"), encoding="utf-8", errors="replace").read()
        patch_text = open(os.path.join(folder, "mutation.patch"), encoding="utf-8", errors="replace").read()
    except OSError:
        return False
    if not commit_exists(root, REPLAYS_UNTIL) or not _ancestor(root, full, REPLAYS_UNTIL):
        return False
    test = re.search(r"^test:\s*" + TEST_NAME + r"\s*$", facts, re.M)
    if not test:
        return False
    cls, method = test.group(1), test.group(2)
    if not test_in(root, full, cls, method) or test_in(root, parents[0], cls, method):
        return False
    code = {f for f in files if f and not TEST_FILE.search(f) and not f.startswith("docs/")}
    # Lot « juge7 »: the bench's code that lives under the tests (SeatOptions.kt, BenchWindows.kt): a Kotlin file of the
    # bench's folder with no test in the green (no @Test, nor @org.junit.Test: review of « juge7 », G1) is a helper,
    # never run as a test; a line taken off it is a line of code. Only the bench's folder (review M1): an app test's
    # helper stays a test file.
    code |= {f for f in files if f.startswith(BENCH_HELPERS) and f.endswith(".kt")
             and not re.search(r"@(?:org\.junit\.)?Test\b", without_comments(_show(root, full, f) or "@Test"))}
    # Review of « juge6 », M1: the mutation only takes lines off (nothing put in their place: no require(false),
    # no « !! » on null, no throw), each a line of code (not blank, not a comment) the green added at that very
    # place: matched by its number in the green's file, never by its text alone.
    removed, texts, added_at = 0, {}, {}
    for path, sign, old, _, text in _hunk_lines(patch_text):
        if sign == "+" or path not in code:
            return False
        if sign != "-":
            continue
        if path not in texts:
            whole = _show(root, full, path)
            if whole is None:
                return False
            texts[path] = (whole.split("\n"), without_comments(whole, keep_lines=True).split("\n"))
            added_at[path] = _added_at(root, full, path)
        lines, bare = texts[path]
        if old not in added_at[path] or old > len(lines) or lines[old - 1] != text or not bare[old - 1].strip():
            return False
        removed += 1
    if not removed:
        return False
    if not _patch_applies(root, full, os.path.join(folder, "mutation.patch")):
        return False
    return (_case_result(os.path.join(folder, "rouge.xml"), cls, method) == "fails"
            and _case_result(os.path.join(folder, "vert.xml"), cls, method) == "passes")


NAMED = os.path.join("scripts", "bench", "juge-paires-nommees.tsv")
# Lot « portail3 » (AUDIT-ULTRA §13.9): the night of round 6 wrote real pairs in other words (« rouge: G2, the Guide's
# step stays in the old language … » / « vert: G2, a new language writes the Guide's step again »). They are named
# one by one in [NAMED] by a lot that wrote none of that code: « <green's full sha> TAB <red's full sha> TAB <test
# class> TAB <reason> ». Nothing is replayed (unlike paires-rejouees/): the judge checks what a program can (below),
# and the rule closes only greens of the history written before it, ancestors of this commit (the lot's base). A
# green made later pairs by its words, as §13.5 asks.
NAMED_UNTIL = "cc6175a4246b9c8eb23a0abd183f6c58357831da"


# Review of « portail3 » (G1): the judge checks an order, a class and a change of code, never that the green mends what
# the red shows: a line added later could pair any old green with any older red and hide a gap. The file is frozen as
# this lot wrote it; changed, it pairs nothing and is a gap of its own.
NAMED_SHA256 = "876a69c33215dfb206208e3dcf332ca08ed2fcc122aeddb7416d1fbbd8a4c541"


def named_lines(root):
    """([(line number, green, red, class)], [gap]) of [NAMED]: four tab-separated cells, two full shas, a class name and
    a reason of three words or more; anything else is a gap of its own (a line that is ignored hides nothing)."""
    path = os.path.join(root, NAMED)
    if not os.path.isfile(path):
        return [], []
    rows, gaps = [], []
    with open(path, "rb") as f:
        raw = f.read()
    if hashlib.sha256(raw).hexdigest() != NAMED_SHA256:
        return [], [f"{NAMED.replace(os.sep, '/')} : changé depuis le lot « portail3 » (fichier gelé : une paire neuve s'apparie par ses mots) : aucune paire nommée n'est lue"]
    for n, line in enumerate(raw.decode("utf-8", "replace").split("\n"), 1):
        if not line.strip() or line.startswith("#"):
            continue
        cells = line.split("\t")
        if len(cells) != 4 or not re.fullmatch(r"[0-9a-f]{40}", cells[0]) or not re.fullmatch(r"[0-9a-f]{40}", cells[1]) \
                or not re.fullmatch(r"[A-Z][A-Za-z0-9_]*", cells[2]) or len(cells[3].split()) < 3:
            gaps.append(f"{NAMED.replace(os.sep, '/')}, ligne {n} : illisible (vert, rouge, classe de test, raison ; quatre cases séparées par des tabulations)")
            continue
        rows.append((n, cells[0], cells[1], cells[2]))
    return rows, gaps


def _declares(text, cls):
    return re.search(r"\b(?:class|object)\s+" + re.escape(cls) + r"\b", without_comments(text or "")) is not None


def named_pair(root, sha, rows, open_reds, closed):
    """(reds this green closes by name, why not) for the green [sha]. Every line of [NAMED] naming this green must hold:
    the green is an ancestor of [NAMED_UNTIL] and changes a file that is neither a test nor a document (its fix); the
    red is a « rouge: » commit, open or closed before this green, and one of its ancestors; the red adds or changes a
    test file that declares the class, and a file of the green's tree still declares it with a test that runs."""
    try:
        full = _git(root, "rev-parse", sha + "^{commit}").strip()
    except (subprocess.SubprocessError, OSError):
        return [], None
    mine = [r for r in rows if r[1] == full]
    if not mine:
        return [], None
    if not commit_exists(root, NAMED_UNTIL) or not _ancestor(root, full, NAMED_UNTIL):
        return [], "écrit après la règle : un vert neuf s'apparie par ses mots"
    try:
        files = [f for f in _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", full + "^", full).split("\n") if f]
    except (subprocess.SubprocessError, OSError):
        return [], "vert illisible"
    if not any(not TEST_FILE.search(f) and not f.startswith("docs/") for f in files):
        return [], "le vert ne change que des tests ou des documents"
    reds = []
    for n, _, red_full, cls in mine:
        where = f"ligne {n}"
        red = next((r for r in open_reds + closed if _full(root, r[0]) == red_full), None)
        if red is None:
            return [], f"{where} : {red_full[:8]} n'est pas un commit « rouge: » d'avant ce vert"
        if not _ancestor(root, red_full, full):
            return [], f"{where} : le rouge ne précède pas le vert"
        try:
            touched = [f for f in _git(root, "diff-tree", "--no-commit-id", "--name-only", "-r", "--root", red_full).split("\n")
                       if f and TEST_FILE.search(f)]
        except (subprocess.SubprocessError, OSError):
            touched = []
        home = [f for f in touched if _declares(_show(root, red_full, f), cls)]
        if not home:
            return [], f"{where} : le rouge ne touche aucun fichier de test de la classe {cls}"
        kept = [f for f in home if _declares(_show(root, full, f), cls)
                and re.search(r"@(?:org\.junit\.)?Test\b|^\s+def test", without_comments(_show(root, full, f) or ""), re.M)]
        if not kept:
            return [], f"{where} : la classe {cls} n'a plus de test au vert"
        reds.append(red)
    return reds, None


def _full(root, sha):
    try:
        return _git(root, "rev-parse", sha + "^{commit}").strip()
    except (subprocess.SubprocessError, OSError):
        return None


# Tour 11, B8 (« Le juge du banc n'a plus de trous sans propriétaire : chacun est bouché ou écrit comme voulu »): the
# history before tour 11 left 270 lone reds and greens and 3 « Merge team … » without the portal's traces, nobody's.
# [INTENDED] names each one: « full sha TAB rouge|vert|fusion TAB partner's full sha or - TAB reason (three words or
# more) ». A partner is the commit of the other kind that fixes or guards the same defect in other words (plugged by
# hand: red before green); « - » is a gap kept as it is, for the reason written. Only commits that are ancestors of
# [INTENDED_UNTIL] (tour 11, lot B's head after its SELF-REL pair) count: a new gap is mended, never written here.
# The file is frozen like [NAMED]: changed, it drops nothing and is a gap of its own.
INTENDED = os.path.join("scripts", "bench", "juge-ecarts-voulus.tsv")
INTENDED_UNTIL = "ae6993fa4fa8ff703f117c5b2f0713897071edd2"
INTENDED_SHA256 = "f29a2e7776afb62371587c669b9c9105494446793cbd0d45e9e44e44f8c88a7c"
INTENDED_GAP = {"rouge": "rouge sans vert du même test après lui", "vert": "vert sans rouge du même test avant lui",
                "fusion": "fusion sans trace du portail"}
INTENDED_SUBJECT = {"rouge": ("rouge:", "« rouge: »"), "vert": ("vert:", "« vert: »"), "fusion": ("merge team ", "« Merge team … »")}


def _subject(root, sha):
    try:
        return _git(root, "show", "-s", "--format=%s", sha + "^{commit}").strip()
    except (subprocess.SubprocessError, OSError):
        return None


def intended_gaps(root, gaps):
    """(gaps left, notes) once the gaps written in [INTENDED] are dropped. A line that does not hold drops nothing and
    is a gap of its own, with its reason; a gap nobody wrote stays."""
    path = os.path.join(root, INTENDED)
    name = INTENDED.replace(os.sep, "/")
    if not os.path.isfile(path):
        return gaps, []
    with open(path, "rb") as f:
        raw = f.read()
    if hashlib.sha256(raw).hexdigest() != INTENDED_SHA256:
        return gaps + [f"{name} : changé depuis son gel (tour 11, B8 ; un écart neuf se répare) : aucun écart voulu n'est lu"], []
    written, bad, plugged = {}, [], 0
    for n, line in enumerate(raw.decode("utf-8", "replace").split("\n"), 1):
        if not line.strip() or line.startswith("#"):
            continue
        cells = line.split("\t")
        if len(cells) != 4 or not re.fullmatch(r"[0-9a-f]{40}", cells[0]) or cells[1] not in INTENDED_GAP \
                or not re.fullmatch(r"[0-9a-f]{40}|-", cells[2]) or len(cells[3].split()) < 3:
            bad.append(f"{name}, ligne {n} : illisible (sha complet, rouge|vert|fusion, sha complet du partenaire ou -, "
                       "raison de trois mots ou plus ; quatre cases séparées par des tabulations)")
            continue
        sha, kind, partner = cells[0], cells[1], cells[2]
        commit = _subject(root, sha)
        prefix, label = INTENDED_SUBJECT[kind]
        if commit is None:
            bad.append(f"{name}, ligne {n} : {sha[:9]} introuvable")
            continue
        if not commit.lower().startswith(prefix):
            bad.append(f"{name}, ligne {n} : {sha[:9]} n'est pas un commit {label}")
            continue
        if not commit_exists(root, INTENDED_UNTIL) or not _ancestor(root, sha, INTENDED_UNTIL):
            bad.append(f"{name}, ligne {n} : {sha[:9]} écrit après le gel : un écart neuf se répare")
            continue
        if partner != "-":
            other = {"rouge": "vert", "vert": "rouge"}.get(kind)
            mate = _subject(root, partner)
            red, green = (sha, partner) if kind == "rouge" else (partner, sha)
            if other is None or mate is None or not mate.lower().startswith(INTENDED_SUBJECT[other][0]) \
                    or not _ancestor(root, red, green):
                bad.append(f"{name}, ligne {n} : partenaire {partner[:9]} refusé (un commit de l'autre sorte, "
                           "le rouge avant le vert)")
                continue
        written[sha] = (kind, partner != "-")
    left, dropped = [], 0
    for g in gaps:
        m = re.match(r"([0-9a-f]{7,40}) « .* » : (.*)$", g)
        full = _full(root, m.group(1)) if m else None
        hit = written.get(full) if full else None
        if hit is not None and m.group(2).startswith(INTENDED_GAP[hit[0]]):
            dropped += 1
            plugged += hit[1]
            continue
        left.append(g)
    notes = [f"{dropped} écarts écrits comme voulus dans {name} ({plugged} bouchés à la main, "
             f"{dropped - plugged} gardés avec leur raison)"] if dropped else []
    return left + bad, notes


def names(message, test):
    """The message names « Class#method » (or « Class.method »), the class too: a method name alone matches any
    class that has one (review of the « pads-live » lot, moyen)."""
    cls, _, method = test.partition("#")
    return cls in message and method in message and _whole_pair(cls, method).search(message) is not None


def red_green_pairs(root):
    """(b) Every bench repair is a « rouge: » commit (the guard, red) followed by a « vert: » commit (the fix) of the
    same test. A red whose test gets no green is a gap; so is a green that closes no red of its test, unless it takes
    @KnownDefect off a test whose class and method it names, a guard that came from a red (that guard was the red:
    [known_defects_lifted])."""
    # The commits from the discipline's start on, by ancestry and parents first: a date (--since) let one antidated
    # commit stop the walk and hide every green older than it (review of « banc-fin », case C, found by this lot's toy).
    span = ["HEAD"]
    if commit_exists(root, DISCIPLINE_START + "^"):
        span = [f"{DISCIPLINE_START}^..HEAD"]
    try:
        out = _git(root, "log", "--topo-order", "--reverse", "--format=%x1e%h%x1f%s%x1f%B", *span)
    except (subprocess.SubprocessError, OSError) as e:
        return [f"git log impossible : {e}"]
    rows, gaps = named_lines(root)
    open_reds, closed_reds, claimed, closer = [], [], {}, {}
    for record in out.split("\x1e")[1:]:
        sha, subject, message = record.split("\x1f", 2)
        low = subject.lower()
        if low.startswith("rouge:"):
            open_reds.append((sha, subject, message, red_names(root, sha, message), red_topics(root, sha, subject)))
        elif low.startswith("vert:"):
            green = (sha, subject, message, set())
            red = next((r for r in open_reds if same_test(r, green)), None)
            closed = [red] if red is not None else []
            # Lot « banc6b »: one red per topic the green names (« vert: A and B (…) » closes A's and B's oldest).
            for t in sorted(topics(subject) - {t for r in closed for t in r[4]}):
                more = next((r for r in open_reds if t in r[4] and r not in closed), None)
                if more is not None:
                    closed.append(more)
            if not closed:
                replayed = replayed_red(root, sha, open_reds)
                if replayed is not None:
                    closed.append(replayed)
            # Lot « portail3 »: the pairs named one by one ([named_pair]); a green that closed a red by its words may be
            # named for another red of the same test class (a red written again to mend its test: one fix, several reds),
            # and a red already closed may be named by a later green of the same test (one red, several fixes).
            named, refused = named_pair(root, sha, rows, open_reds, closed_reds + closed)
            closed += [r for r in named if r in open_reds and r not in closed]
            paired_by_name = bool(named)
            # Lot « juge8 » (remix2: one red, four tests, a green for each): a green that closed no open red pairs an
            # earlier red already closed when it names one of that red's tests no green named yet; each test once.
            # Review of « juge8 » (G1): only a green of that red's lot (on its first-parent line, no « Merge team … »
            # between, the green that closed it on that line too) that changes code and names « Class#method ».
            again = None
            if not closed and not paired_by_name and changes_code(root, sha):
                for r in closed_reds:
                    # The cheap reading first (no git): a test of the red the message names, not claimed yet.
                    if not claimed_by(r, message) - claimed.get(r[0], set()):
                        continue
                    if not {t for t in red_tests(root, r) if names(message, t)
                            and _test_key(t) not in claimed.get(r[0], set())}:
                        continue
                    line = lot_line(root, r[0], sha)
                    if line is not None and _full(root, closer.get(r[0], "")) in line:
                        again = r
                        break
            # A green that closed a red by anything but its tests' names (same subject, topic, replay, named pair) is
            # that whole red's green: it claims all its tests (a later fix of one of them pairs by evidence, never here).
            for r in closed + ([again] if again else []):
                closer.setdefault(r[0], sha)
                mine = claimed_by(r, message)
                claimed.setdefault(r[0], set()).update(mine if mine and _rest(r[1]) != _rest(subject)
                                                       else {_test_key(n) for n in r[3]})
            for r in closed:
                open_reds.remove(r)
            closed_reds += closed
            if paired_by_name or again is not None:
                continue
            seen = None if closed else red_seen(root, sha, message)
            if seen:
                # Lot « juge8 »: the test seen red is a test a red adds or names: that red is closed (or, closed
                # already, that test of it is claimed), one test, one green.
                owner = next((r for r in open_reds + closed_reds if red_has_test(root, r, seen)
                              and _test_key(seen.split("[")[0]) not in claimed.get(r[0], set())), None)
                if owner is not None:
                    closer.setdefault(owner[0], sha)
                    claimed.setdefault(owner[0], set()).add(_test_key(seen.split("[")[0]))
                    if owner in open_reds:
                        open_reds.remove(owner)
                        closed_reds.append(owner)
            if not closed and not seen and not any(names(message, t) for t in known_defects_lifted(root, sha)) \
                    and not mutated_red(root, sha):
                gaps.append(f"{sha} « {subject[:70]} » : vert sans rouge du même test avant lui"
                            + (f" (paire nommée refusée : {refused})" if refused else ""))
    gaps += [f"{r[0]} « {r[1][:70]} » : rouge sans vert du même test après lui" for r in open_reds]
    return gaps


def checked_lines(root):
    """(b) A checked line of the journal names its proof: a rouge/vert pair of the same test, or a script."""
    path = os.path.join(root, "docs", "audits", "ultra", "banc-fiable-journal.md")
    if not os.path.isfile(path):
        return []
    gaps = []
    for m in CHECKED.finditer(open(path, encoding="utf-8", errors="replace").read()):
        ident, text = m.group(1), m.group(2)
        where = f"journal, ligne cochée {ident}"
        pairs, scripts = PAIR.findall(text), SCRIPT.findall(text)
        if not pairs and not scripts:
            gaps.append(f"{where} : sans preuve (ni « preuve: rouge <sha> / vert <sha> », ni « preuve: script <chemin> »)")
        for s in scripts:
            if not os.path.isfile(os.path.join(root, s)):
                gaps.append(f"{where} : script {s} introuvable")
        for r, g in pairs:
            red, green = _commit(root, r), _commit(root, g)
            if red is None or green is None:
                gaps.append(f"{where} : paire rouge {r} / vert {g} : commit introuvable")
            elif not red[1].lower().startswith("rouge:") or not green[1].lower().startswith("vert:"):
                gaps.append(f"{where} : paire rouge {r} / vert {g} : le premier n'est pas un commit « rouge: » ou le second pas un « vert: »")
            elif subprocess.run(["git", "-C", root, "merge-base", "--is-ancestor", r, g], capture_output=True).returncode != 0:
                gaps.append(f"{where} : paire rouge {r} / vert {g} : le rouge ne précède pas le vert")
            elif not same_test(red, green):
                gaps.append(f"{where} : paire rouge {r} / vert {g} : pas le même test")
    return gaps


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=".")
    ap.add_argument("--resume", default=None, help="selftest-resume.txt of the latest selftest")
    ap.add_argument("--sans-git", action="store_true", help="skip what reads git: the rouge/vert pairs, the journal's checked lines, the commits' existence")
    ap.add_argument("--preuves", metavar="ITEM", help="print the proofs read on that line of verdicts.tsv, and stop")
    ap.add_argument("--debut-discipline", metavar="SHA", default=DISCIPLINE_START,
                    help="the first « rouge: » commit (a guard added in one of its ancestors was there before); a toy's own")
    ap.add_argument("--fin-rejeux", metavar="SHA", default=REPLAYS_UNTIL,
                    help="the last commit whose greens a replay (paires-rejouees/) may close; a toy's own")
    ap.add_argument("--empreinte-nommees", metavar="SHA256", default=NAMED_SHA256, help="the frozen file of named pairs; a toy's own")
    ap.add_argument("--fin-nommees", metavar="SHA", default=NAMED_UNTIL,
                    help="the last commit whose greens a named pair (juge-paires-nommees.tsv) may close; a toy's own")
    ap.add_argument("--empreinte-voulus", metavar="SHA256", default=INTENDED_SHA256,
                    help="the frozen file of gaps written as intended (juge-ecarts-voulus.tsv); a toy's own")
    ap.add_argument("--fin-voulus", metavar="SHA", default=INTENDED_UNTIL,
                    help="the last commit whose gaps juge-ecarts-voulus.tsv may write as intended; a toy's own")
    a = ap.parse_args()
    globals()["INTENDED_UNTIL"] = a.fin_voulus
    globals()["INTENDED_SHA256"] = a.empreinte_voulus
    globals()["NAMED_UNTIL"] = a.fin_nommees
    globals()["NAMED_SHA256"] = a.empreinte_nommees
    globals()["DISCIPLINE_START"] = a.debut_discipline
    globals()["REPLAYS_UNTIL"] = a.fin_rejeux
    if a.preuves:
        sources = test_sources(a.root)
        for v in read_tsv(os.path.join(a.root, "docs", "audits", "ultra", "verdicts.tsv")):
            if v.get("item") == a.preuves:
                found = [f"{c}#{m}" for c, m in proofs(v.get("preuve_appli")) if method_exists(sources, c, m)]
                for path, fn in engine_proofs(v.get("preuve_appli")):
                    defined, name = engine_test(a.root, path, fn)
                    if defined and name:
                        found.append(f"{path}#{fn} ({name})")
                print(f"{a.preuves} : {len(found)} preuve(s) : {', '.join(found)}")
        return
    gaps = check(a.root, a.resume, with_git=not a.sans_git)
    if not a.sans_git:
        gaps += red_green_pairs(a.root) + checked_lines(a.root) + merge_trace_gaps(a.root)
        gaps, notes = intended_gaps(a.root, gaps)
    else:
        notes = []
    for g in gaps:
        print(g)
    for note in notes:
        print(note)
    print(f"chantier : {len(gaps)} écarts")
    sys.exit(1 if gaps else 0)


if __name__ == "__main__":
    main()
