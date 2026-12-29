#!/usr/bin/env python3
"""Proof that AppRoot.kt was only cut in files (lot decoupe-approot): every line of before is there after, once, in its order.

    python3 scripts/bench/approot-identique.py            the files of this tree against BASE
    python3 scripts/bench/approot-identique.py selftest   the check itself: planted faults, each must be seen
    ... --dir <folder>                                    other files than the tree's

1. The functions, constants and classes beside AppRoot(): the same blocks, each once (`private` may have become `internal`).
2. AppRoot() itself: each part is put back where it is called; the text found is the one of before, line for line (only
   the indentation and the empty lines are free).
3. What the cut added says nothing else than names: `val x = shell.x`, `var x by shell.xState`, `shell.x = x`, and each
   name is put in the shell once, right after its declaration; no name of the shell is hidden by another of AppRoot().
Made for the day of the cut: once a part changes for good, the check has no more reason to pass.
"""
import collections
import glob
import os
import re
import subprocess
import sys

BASE = "8c4c15c7476149096ff680f86202de59145dfdbd"
# The one name the lot changed on purpose (ArchitectureRulesTest#oneSoundBrowser).
RENAMED = ("rememberPadSoundPicker", "rememberPadFileImport")
UI = "app/src/main/java/com/pocketstudio/app/ui"
MARK = "// --- as it was in AppRoot()"
CALL = re.compile(r"^(?P<pre>AppTab\.Outils -> |val (?P<ret>\w+) = )?(?P<fn>[A-Z]\w*)\((?:shell|kept)(?P<args>(?:, \w+)*)\)$")
HEAD = re.compile(r"^internal fun (?:\w+\.)?(\w+)\(shell: Shell(.*)\)(?:: \w+)? \{$")
SAID = (re.compile(r"^(?:val|var) (\w+) = (?:shell|kept)\.(\w+)$"), re.compile(r"^(?:val|var) (\w+) by (?:shell|kept)\.(\w+)State$"))
PUT = re.compile(r"^(?:shell|kept)\.(\w+) = (\w+)$")


def words(text):
    return [l.strip() for l in text.split("\n") if l.strip()]


def blocks(text):
    """The declarations of a file, each with the comments and annotations above it: lists of lines."""
    out, now, depth_open, depth = [], [], False, 0
    for l in text.split("\n"):
        if re.match(r"^(package|import) ", l) or not l.strip() and not depth_open:
            if now and not depth_open and not l.strip():
                out.append(now)
                now = []
            continue
        now.append(l)
        code = "" if re.match(r"^\s*(//|/\*|\*)", l) else bare(l)
        depth += sum(code.count(x) for x in "({[") - sum(code.count(x) for x in ")}]")
        if not depth_open and re.match(r"^(?!//|/\*| \*|@)\S", l) and not re.match(r"^[)}]", l):
            depth_open = True
        if depth_open and depth == 0 and ends(code):
            depth_open = False
            out.append(now)
            now = []
    if now:
        out.append(now)
    return [b for b in out if any(not re.match(r"^(//|/\*| \*)", x) for x in b)]


def bare(line):
    """The line without its strings and its comment, to count what opens and closes."""
    line = re.sub(r'"(?:\\.|\$\{[^}]*\}|[^"\\])*"', '""', line)
    line = re.sub(r"'(?:\\.|[^'\\])'", "''", line)
    return re.sub(r"//.*", "", line)


def ends(code):
    return bool(code.strip()) and not re.search(r"(=|->|&&|\|\||\+|,|:)\s*$", code.rstrip()) and not code.startswith("@")


def key(b):
    return "\n".join(re.sub(r"^(private|internal) ", "", x.rstrip()).replace("tracksUiOf(shell, ", "tracksUiOf(") for x in b)


def name(b):
    m = next((re.search(r"\b(?:fun|val|var|class|object|interface|typealias) (?:<[^>]*> )?(?:[\w<>?]+\.)?(\w+)", x) for x in b if re.match(r"^[a-z]", x)), None)
    return m[1] if m else b[-1][:60]


def is_root(b):
    return any(x.startswith("fun AppRoot()") for x in b)


def compare(old, files):
    """What does not match, one line each (empty: the same)."""
    bad = []
    olds = blocks(old)
    news = [b for f, t in sorted(files.items()) if f != "AppRootShell.kt" for b in blocks(t)]
    parts, plain = {}, []
    for b in news:
        h = next((HEAD.match(x) for x in b if HEAD.match(x)), None)
        if h:
            if h[1] in parts:
                bad.append(f"part twice: {h[1]}")
            parts[h[1]] = (h[2], b)
        elif not is_root(b):
            plain.append(b)
    # 1. beside AppRoot()
    a = collections.Counter(key(b) for b in olds if not is_root(b))
    n = collections.Counter(key(b) for b in plain)
    bad += [f"lost or changed: {name(k.splitlines())}" for k in (a - n)]
    bad += [f"new or changed: {name(k.splitlines())}" for k in (n - a)]
    # 2. AppRoot() put back together
    root_old = plain_states(words("\n".join(next(b for b in olds if is_root(b)))))
    root_new = next(b for b in news if is_root(b))
    used, puts, said = [], [], set()

    def body(b):
        i = next(i for i, x in enumerate(b) if HEAD.match(x))
        rest = words("\n".join(b[i + 1:]))
        if rest[-1:] != ["}"]:
            bad.append(f"cannot be read to its end: {name(b)}")
            return rest
        rest = rest[:-1]
        if MARK in rest:
            for l in rest[:rest.index(MARK)]:
                see(l)
            rest = rest[rest.index(MARK) + 1:]
        return rest

    def see(l):
        for r in SAID:
            m = r.match(l)
            if m:
                if m[1] != m[2]:
                    bad.append(f"another name: {l}")
                said.add(re.sub("State$", "", m[1]))
                return True
        return False

    def back(lines, where):
        out = []
        for l in lines:
            m = PUT.match(l)
            if m:
                if m[1] != m[2] or not out or not declared(m[1], out, root_old):
                    bad.append(f"put in the shell out of place, in {where}: {l}")
                puts.append(m[1])
                continue
            if l in ("val shell = Shell()", "val kept = kept(shell)") or see(l):
                continue
            c = CALL.match(l)
            if c and c["fn"] in parts:
                params, b = parts[c["fn"]]
                asked = re.findall(r", (\w+): ", params)
                if asked != re.findall(r"\w+", c["args"]):
                    bad.append(f"other arguments: {l}")
                used.append(c["fn"])
                got = back(body(b), c["fn"])
                if c["ret"]:
                    if got[-1] != "return " + c["ret"]:
                        bad.append(f"gives back something else: {c['fn']}")
                    got = got[:-1]
                elif c["pre"]:
                    got[0] = c["pre"] + got[0]
                out += got
                continue
            out.append(l)
        return out

    glued = plain_states(back(words("\n".join(root_new)), "AppRoot"))
    # the one local function: a function beside, called with the shell
    if "tracksUiOf" in parts:
        b = parts["tracksUiOf"][1]
        i = next(i for i, x in enumerate(b) if HEAD.match(x))
        top = words("\n".join(b[:i])) + [re.sub(r"^internal fun tracksUiOf\(shell: Shell, ", "fun tracksUiOf(", b[i])]
        local = plain_states(top + body(b) + ["}"])
        used.append("tracksUiOf")
        at = [i for i in range(len(root_old)) if root_old[i:i + len(local)] == local]
        if len(at) != 1:
            bad.append("changed: tracksUiOf")
        else:
            glued[at[0]:at[0]] = local
    glued = [l.replace("tracksUiOf(shell, ", "tracksUiOf(") for l in glued]
    if glued != root_old:
        i = next((i for i, (x, y) in enumerate(zip(root_old, glued)) if x != y), min(len(root_old), len(glued)))
        bad.append(f"AppRoot() differs at its line {i} ({len(root_old)} before, {len(glued)} after):"
                   f"\n    before: {(root_old + ['<end>'])[i][:140]}\n    after:  {(glued + ['<end>'])[i][:140]}")
    bad += [f"part called {used.count(p)} times: {p}" for p in parts if used.count(p) != 1]
    # 3. the names
    bad += [f"put in the shell {k} times: {x}" for x, k in collections.Counter(puts).items() if k != 1]
    held = {re.sub("State$", "", x) for x in puts}
    bad += [f"read and never put: {x}" for x in sorted(said - held)]
    inside = words("\n".join(root_new))
    where = next(i for i, l in enumerate(inside) if l.startswith("Scaffold("))
    for l in inside[where:]:
        m = re.search(r"\b(?:val|var) (\w+)", l)
        if m and m[1] in held and not see(l):
            bad.append(f"a name of the shell hidden in AppRoot(): {l[:80]}")
    return bad, len(parts), len(plain), len(root_old)


def declared(field, out, _):
    """[field] was declared by the statement just above (its State: the line of the delegate comes between)."""
    base = re.sub("State$", "", field)
    for l in reversed(out):
        if re.match(rf"(?:val|var|fun) (?:{field}|{base})\b", l):
            return True
        if re.match(r"(?:val|var|fun) \w+(?::[^=]*)? (?:=|by) (?:shell|kept)\.", l):
            return False
    return False


def plain_states(lines):
    """`val xState = E` then `var x by xState` is `var x by E`, as it was written."""
    out, i, k = [], 0, 0
    at = {}
    for l in lines:
        m = re.match(r"^val (\w+)State(: [^=]+)? = (.*)$", l)
        if m:
            at[m[1]] = len(out)
        d = re.match(r"^(val|var) (\w+)(: [^=]+?)? by (\w+)State( //.*)?$", l)
        if d and d[2] == d[4] and d[2] in at:
            j = at.pop(d[2])
            head = re.match(r"^val \w+State(?:: [^=]+)? = (.*)$", out[j])
            out[j] = f"{d[1]} {d[2]}{d[3] or ''} by {head[1]}" + (d[5] or "")
            continue
        out.append(l)
    return out


def read(folder):
    return {os.path.basename(f): open(f, encoding="utf-8").read() for f in glob.glob(os.path.join(folder, "AppRoot*.kt"))}


def main():
    top = subprocess.run(["git", "rev-parse", "--show-toplevel"], capture_output=True, text=True, check=True).stdout.strip()
    folder = sys.argv[sys.argv.index("--dir") + 1] if "--dir" in sys.argv else os.path.join(top, UI)
    old = subprocess.run(["git", "-C", top, "show", f"{BASE}:{UI}/AppRoot.kt"], capture_output=True, text=True, check=True).stdout.replace(*RENAMED)
    files = read(folder)
    bad, parts, plain, lines = compare(old, files)
    if "selftest" in sys.argv:
        if bad:
            sys.exit("selftest: the files as they are do not pass:\n" + "\n".join(bad))
        faults = [
            ("a value changed in a part", "AppRootTabMix.kt", lambda t: t.replace("LaunchedEffect(Unit)", "LaunchedEffect(true)", 1)),
            ("a line lost beside AppRoot()", "AppRootTakeLoop.kt", lambda t: drop(t)),
            ("a part called twice", "AppRoot.kt", lambda t: t.replace("    MidiIn(shell)\n", "    MidiIn(shell)\n    MidiIn(shell)\n", 1)),
            ("two parts changed places", "AppRoot.kt", lambda t: t.replace("    ShareState(shell)\n    ProjectLeaving(shell)\n", "    ProjectLeaving(shell)\n    ShareState(shell)\n", 1)),
            ("a name taken for another", "AppRootHomeAsk.kt", lambda t: t.replace("var remixHome by shell.remixHomeState", "var remixHome by shell.modeAskState", 1)),
        ]
        for what, f, change in faults:
            hurt = dict(files)
            hurt[f] = change(files[f])
            if hurt[f] == files[f]:
                sys.exit(f"selftest: the fault was not planted ({what})")
            if not compare(old, hurt)[0]:
                sys.exit(f"selftest: not seen: {what}")
            print(f"seen: {what}")
        print(f"selftest OK ({len(faults)} faults)")
        return
    if bad:
        sys.exit("NOT the same:\n" + "\n".join(bad))
    print(f"the same (but {RENAMED[0]} now {RENAMED[1]}): {plain} declarations beside AppRoot(), {parts} parts put back in its {lines} lines, {len(files)} files")


def drop(text):
    """The text without the last line that says something whole."""
    lines = text.split("\n")
    i = max(i for i, l in enumerate(lines) if re.match(r"^\s+\S.*\w\)$", l) and bare(l).count("(") == bare(l).count(")") and "{" not in l)
    return "\n".join(lines[:i] + lines[i + 1:])


if __name__ == "__main__":
    main()
