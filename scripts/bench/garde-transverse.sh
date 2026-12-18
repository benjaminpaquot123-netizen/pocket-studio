#!/usr/bin/env bash
# Transverse guard (docs/audits/ultra/CAUSE-PAQUETS-ROUGES.md § 3, lot CŒUR-R): the app-wide tests that only ran at a
# package's CI, three lots too late (forbidden words, languages at 200 %, the screen scan, the tuto's texts in Arabic,
# old acceptance journeys). Every lot touching an interface file or a text runs it whole before its « fini »; a repair
# lot runs it whole too, never only the reds it fixes.
#   scripts/bench/garde-transverse.sh            # runs the list through gradle-file.sh, prints the red classes only
# Exit 0 = green, 1 = at least one red or missing class (a Gradle failure without a red class also gives 1).
# The list grows by one class each time a package goes red on a transverse test that was not in it.
set -uo pipefail
cd "$(dirname "$0")/../.."

CLASSES=(
  Tour11NoTechWordTest
  LanguagesScanTest
  ScreenScanTest
  BenchSelfTest
  L17ShellScanTest
  RhythmHeadTutoTest
  T14Tuto4GridTextsWholeTest
  OpenOnPadsTest
  PlayingRecomposeTest
  T13DoneBarSparesMenuTest
  HomeAndPadsTest
  ScenariosVraisEcransTest
  BenchAmeneesTest
  BenchTour1Test
)

if [ "${1:-}" = "--list" ]; then printf '%s\n' "${CLASSES[@]}"; exit 0; fi

results=app/build/test-results/testDebugUnitTest
args=()
for c in "${CLASSES[@]}"; do
  args+=(--tests "*.$c")
  rm -f "$results"/TEST-*."$c".xml "$results"/TEST-*."$c"\$*.xml 2>/dev/null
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
    files = [f for f in glob.glob(os.path.join(results, "TEST-*.xml")) if os.path.basename(f)[5:-4].split(".")[-1].split("$")[0] == c]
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
