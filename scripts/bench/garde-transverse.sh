#!/usr/bin/env bash
# Transverse guard (docs/audits/ultra/CAUSE-PAQUETS-ROUGES.md § 3, lot CŒUR-R): the app-wide tests that only ran at a
# package's CI, three lots too late (forbidden words, languages at 200 %, the screen scan, the tuto's texts in Arabic,
# old acceptance journeys). Every lot touching an interface file or a text runs it whole before its « fini »; a repair
# lot runs it whole too, never only the reds it fixes.
#   scripts/bench/garde-transverse.sh            # plays the labelled classes through gradle-file.sh, prints the red ones
#   scripts/bench/garde-transverse.sh --list     # the labelled classes, one full name per line, nothing played
# Exit 0 = green, 1 = at least one red or missing class (a Gradle failure without a red class also gives 1),
# 2 = a label that names no class, or no label at all: nothing is played.
# No list to keep (lot REP-BANC-ETIQUETTE, 2026-12-22): a class is in the guard when its source carries, at the start of
# a line just above it, the label
#   @com.pocketstudio.app.GardeTransverse
# (app/src/test/java/com/pocketstudio/app/GardeTransverse.kt). A class that carries it has no line in
# scripts/bench/garde-classes.txt, or the package's pre-flight would play it twice (test_garde_transverse.sh).
# PS_GARDE_SOURCES: another source folder (the script's own test).
set -uo pipefail
cd "$(dirname "$0")/../.."

labelled() {
  python3 -I - "${PS_GARDE_SOURCES:-app/src/test/java}" <<'PY'
import os, re, sys
LABEL = re.compile(r"@(?:com\.pocketstudio\.app\.)?GardeTransverse\b")
DECL = re.compile(r"^((?:[a-z]+ +)*)(class|object|interface) +(\w+)")
found, wrong = [], []
for folder, _, names in os.walk(sys.argv[1]):
    for name in sorted(names):
        if not name.endswith(".kt"):
            continue
        path = os.path.join(folder, name)
        with open(path, encoding="utf-8") as f:
            text = f.read()
        if not LABEL.search(text):
            continue
        # A comment that opens a line goes, its line count kept; « /* » inside a string (a MIME type) is not one.
        text = re.sub(r"(?ms)^[ \t]*/\*.*?\*/", lambda m: "\n" * m.group().count("\n"), text)
        package = re.search(r"(?m)^package +([\w.]+)", text)
        pending = 0   # the line of a label still waiting for its class
        for n, line in enumerate(text.split("\n"), 1):
            if line.lstrip().startswith("//"):
                continue
            code = line.split(" //")[0]
            if LABEL.search(code):
                if not LABEL.match(code) or pending:
                    wrong.append(f"{path}:{n}")
                    continue
                pending = n
                code = LABEL.sub("", code, count=1).lstrip()
            # Other annotations may share the class's line: « @Config(…) class X ».
            decl = DECL.match(code) or (re.search(r"^@.*?[\w)] +((?:[a-z]+ +)*)(class|object|interface) +(\w+)", code))
            if decl and pending:
                if decl.group(2) != "class" or "abstract" in decl.group(1) or "annotation" in decl.group(1):
                    wrong.append(f"{path}:{pending}")
                else:
                    found.append((package.group(1) + "." if package else "") + decl.group(3))
                pending = 0
        if pending:
            wrong.append(f"{path}:{pending}")
for where in wrong:
    print(f"garde-transverse: étiquette sans classe de test à jouer : {where} (une ligne à elle, au début de la ligne, "
          "juste au-dessus d'une classe concrète)", file=sys.stderr)
if not found and not wrong:
    print(f"garde-transverse: aucune étiquette sous {sys.argv[1]} : rien n'est gardé", file=sys.stderr)
if wrong or not found:
    sys.exit(2)
print("\n".join(sorted(set(found))))
PY
}

list="$(labelled)" || exit 2
mapfile -t CLASSES <<< "$list"

if [ "${1:-}" = "--list" ]; then printf '%s\n' "${CLASSES[@]}"; exit 0; fi

results=app/build/test-results/testDebugUnitTest
args=()
for c in "${CLASSES[@]}"; do
  args+=(--tests "$c")
  rm -f "$results/TEST-$c.xml" "$results/TEST-$c\$"*.xml 2>/dev/null
done

# CAUSE-PAQUETS-ROUGES-2 (1): the language tests live in :project-model:test.
scripts/bench/gradle-file.sh :project-model:test --tests '*KoreanRegisterTest*' --tests '*I18nCatalogTest*' >/dev/null 2>&1 || { echo "ROUGE langues (:project-model:test : KoreanRegisterTest, I18nCatalogTest)"; langues=1; }
log="${PS_GRADLE_LOG:-/tmp/pocket-studio-garde-transverse.log}"
start=$(date +%s)
PS_GRADLE_LOG="$log" scripts/bench/gradle-file.sh :app:testDebugUnitTest "${args[@]}" --continue >/dev/null 2>&1
gradle=$?
mins=$(( ($(date +%s) - start) / 60 ))

python3 - "$results" "$gradle" "$mins" "$log" "${CLASSES[@]}" <<'PY'
import glob, os, sys, xml.etree.ElementTree as ET
results, gradle, mins, log, classes = sys.argv[1], int(sys.argv[2]), sys.argv[3], sys.argv[4], sys.argv[5:]
red, missing, total = {}, [], 0
for c in classes:
    files = [f for f in glob.glob(os.path.join(results, "TEST-*.xml")) if os.path.basename(f)[5:-4].split("$")[0] == c]
    if not files:
        missing.append(c)
        continue
    for f in files:
        for case in ET.parse(f).getroot().iter("testcase"):
            total += 1
            bad = case.find("failure")
            if bad is None:
                bad = case.find("error")
            if bad is not None:
                msg = (bad.get("message") or bad.text or "").strip().splitlines()
                red.setdefault(c, []).append(f"{case.get('name')}: {msg[0][:200] if msg else '?'}")
print(f"garde-transverse: {len(classes)} classes, {total} tests, {mins} min")
for c, cases in red.items():
    print(f"ROUGE {c} ({len(cases)})")
    for line in cases[:5]:
        print(f"  - {line}")
    if len(cases) > 5:
        print(f"  … {len(cases) - 5} de plus")
for c in missing:
    print(f"ABSENTE {c} (aucun résultat : compilation ou Gradle, voir {log})")
if red or missing:
    sys.exit(1)
print("garde-transverse: VERT")
sys.exit(0 if gradle == 0 else 1)
PY
py=$?
[ "${langues:-0}" = 0 ] || exit 1
exit $py
