#!/usr/bin/env python3
"""Audio-thread lint (tour 11, G14; CLAUDE.md « Thread audio (non négociable) »), played in « Quick checks ».
    python3 -I scripts/ci/audio-thread-lint.py [--root <repo>]
Refuses, in the engine's render path, any lock (mutex, lock_guard, condition variable, sleep, libc rand(), which takes
bionic's mutex: core/ps_rand.c), any log (__android_log_*, LOGx/ALOGx, printf family, std::cout/cerr, syslog) and any
JNI (jni.h, JNIEnv, jobject, env->Call…Method, FindClass, AttachCurrentThread). The render path is:
  - every file of engine/src/main/cpp/core/ (the platform-free engine the callback drives: Engine::process and all it
    calls; the export worker uses the same code, so the rule holds for the whole core);
  - the bodies of the Oboe callbacks onAudioReady(...) { ... } under engine/src/main/cpp/android/ (the control-thread
    code around them, which locks and logs on purpose, is not read).
Comments and string literals are blanked first (a comment naming std::mutex is not code).
Exit: 0 clean; 1 a lock, log or JNI call (file:line, kind, text); 2 cannot check (no core, no output callback found).

Existing open source tools, and why this one (règle d'or, PLAN-TOUR-10 § 9.2):
  - LLVM RealtimeSanitizer (RTSan, clang >= 20, -fsanitize=realtime with [[clang::nonblocking]]): catches locks,
    allocations and blocking system calls at run time, but only on the code a test actually runs, needs the callback
    annotated (engine/, out of this lot) and cannot run the Android-only callback (Oboe, JNI) on the Linux host tests.
  - Clang function effect analysis (-Wfunction-effects with [[clang::nonblocking]]): the same check at compile time,
    but it needs every function of the render path annotated, i.e. a change of the whole engine.
  - clang-tidy / cppcheck: no ready check for « no lock, log or JNI under this callback ».
  This text scan runs in a second, touches no engine code and covers the Android callback. RTSan on the host tests is
  the stronger follow-up (an engine lot), written in docs/audits/ultra/sieges/tour-11/T11-B.md.
"""
import argparse
import os
import re
import sys

CORE = os.path.join("engine", "src", "main", "cpp", "core")
ANDROID = os.path.join("engine", "src", "main", "cpp", "android")
SOURCES = (".c", ".cc", ".cpp", ".h", ".hpp", ".inc")

RULES = [
    ("verrou", re.compile(r"\bstd::(recursive_|timed_|recursive_timed_|shared_|shared_timed_)?mutex\b")),
    ("verrou", re.compile(r"\b(lock_guard|unique_lock|scoped_lock|shared_lock|condition_variable(_any)?)\b")),
    ("verrou", re.compile(r"\bpthread_(mutex|rwlock|cond|spin)_\w+")),
    ("verrou", re.compile(r"\bsem_(wait|timedwait)\b")),
    ("verrou", re.compile(r"\bstd::this_thread::sleep_(for|until)\b|\b(usleep|nanosleep)\s*\(")),
    ("verrou (rand de la libc : mutex de bionic, voir core/ps_rand.c)", re.compile(r"(?<![\w.:>])(std::)?s?rand\s*\(")),
    ("log", re.compile(r"\b__android_log_\w+")),
    ("log", re.compile(r"\bA?LOG[VDIWEF]\s*\(")),
    ("log", re.compile(r"(?<![\w.:>])(std::)?v?f?printf\s*\(|\bputs\s*\(|\bsyslog\s*\(")),
    ("log", re.compile(r"\bstd::(cout|cerr|clog)\b")),
    ("JNI", re.compile(r"#\s*include\s*[<\"]jni\.h[>\"]")),
    ("JNI", re.compile(r"\b(JNIEnv|JavaVM|jobject|jclass|jmethodID|jstring)\b")),
    ("JNI", re.compile(r"->\s*(Call\w*Method\w*|FindClass|GetMethodID|GetStaticMethodID|AttachCurrentThread\w*|GetEnv|NewStringUTF)\b")),
]


def blank(text):
    """Comments and string or char literals replaced by spaces, newlines kept (line numbers stay right).
    #include <...> / "..." keep their path so the jni.h rule still sees it."""
    out = []
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            j = text.find("\n", i)
            j = n if j < 0 else j
            out.append(" " * (j - i))
            i = j
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
            out.append(re.sub(r"[^\n]", " ", text[i:j]))
            i = j
        elif c == "R" and text.startswith('R"', i) and (i == 0 or not (text[i - 1].isalnum() or text[i - 1] == "_")):
            m = re.match(r'R"([^ ()\\\t\n]{0,16})\(', text[i:])
            if not m:
                out.append(c)
                i += 1
                continue
            end = text.find(")" + m.group(1) + '"', i + m.end())
            j = n if end < 0 else end + len(m.group(1)) + 2
            out.append(re.sub(r"[^\n]", " ", text[i:j]))
            i = j
        elif c in "\"'":
            line_start = text.rfind("\n", 0, i) + 1
            if c == '"' and re.match(r"\s*#\s*include\s*$", text[line_start:i]):
                out.append(c)  # include path: kept
                i += 1
                continue
            j = i + 1
            while j < n and text[j] != c and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            j = min(j + 1, n)
            out.append(c + " " * (j - i - 2) + (c if j - i >= 2 else ""))
            i = j
        else:
            out.append(c)
            i += 1
    return "".join(out)


def callback_bodies(code):
    """(start offset, end offset) of each onAudioReady(...) { body } definition (declarations ending in ';' skipped)."""
    spans = []
    for m in re.finditer(r"\bonAudioReady\s*\(", code):
        depth, j = 1, m.end()
        while j < len(code) and depth:
            depth += {"(": 1, ")": -1}.get(code[j], 0)
            j += 1
        k = j
        while k < len(code) and code[k] not in "{;":
            k += 1
        if k >= len(code) or code[k] == ";":
            continue
        depth, e = 1, k + 1
        while e < len(code) and depth:
            depth += {"{": 1, "}": -1}.get(code[e], 0)
            e += 1
        spans.append((k, e))
    return spans


def scan(code, rel, spans, where, problems):
    for kind, rx in RULES:
        for m in rx.finditer(code):
            if spans is not None and not any(a <= m.start() < b for a, b in spans):
                continue
            line = code.count("\n", 0, m.start()) + 1
            problems.append(f"{rel}:{line}: {kind} dans {where} : {m.group(0).strip()}")


def files(top):
    for d, _, names in os.walk(top):
        for name in sorted(names):
            if name.endswith(SOURCES):
                yield os.path.join(d, name)


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--root", default=os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
    root = ap.parse_args().root
    core, android = os.path.join(root, CORE), os.path.join(root, ANDROID)
    if not os.path.isdir(core) or not os.path.isdir(android):
        print(f"audio-thread-lint : {CORE} ou {ANDROID} introuvable : vérification impossible.", file=sys.stderr)
        return 2
    problems, n_core, n_callbacks = [], 0, 0
    for path in files(core):
        with open(path, encoding="utf-8", errors="replace") as f:
            code = blank(f.read())
        n_core += 1
        scan(code, os.path.relpath(path, root), None, "le cœur du moteur (chemin de rendu)", problems)
    for path in files(android):
        with open(path, encoding="utf-8", errors="replace") as f:
            code = blank(f.read())
        spans = callback_bodies(code)
        n_callbacks += len(spans)
        if spans:
            scan(code, os.path.relpath(path, root), spans, "le callback audio onAudioReady", problems)
    if n_callbacks == 0:
        print(f"audio-thread-lint : aucun callback onAudioReady(...) {{ ... }} trouvé sous {ANDROID} : "
              "vérification impossible (renommé ? mettre ce script à jour).", file=sys.stderr)
        return 2
    if problems:
        print("audio-thread-lint : le chemin de rendu du moteur prend un verrou, écrit un log ou appelle JNI "
              "(CLAUDE.md « Thread audio (non négociable) ») :", file=sys.stderr)
        for p in problems:
            print("  " + p, file=sys.stderr)
        print("Passer par une file SPSC ou un atomique (core/SpscQueue.h), ou faire ce travail hors du thread audio.",
              file=sys.stderr)
        return 1
    print(f"audio-thread-lint : {n_core} fichier(s) du cœur et {n_callbacks} callback(s) audio sans verrou, log "
          "ni JNI : OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
