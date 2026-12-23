#!/usr/bin/env bash
# Fast test (lot REP-BANC-ETIQUETTE, 2026-12-22): the transverse guard finds its classes by their label, and no class
# of the package's pre-flight is lost or played twice. No Gradle: a false gradle-file.sh says what it was asked. Seconds.
#   scripts/bench/test_garde_transverse.sh
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
root="$PWD"
reds=0
check() { # <label> <command…>
  local label="$1"; shift
  if "$@" > /dev/null 2>&1; then echo "vert  $label"; else reds=$((reds + 1)); echo "ROUGE $label"; fi
}
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
guard=scripts/bench/garde-transverse.sh
label='@com.pocketstudio.app.GardeTransverse'
simple() { sed 's/.*\.//' | sort; }
written() { grep -v '^#' "${1:-scripts/bench/garde-classes.txt}" | sed 's/[[:space:]]*$//' | grep .; }

# --- A toy source folder: the label alone puts a class in the guard, and only that class.
src="$tmp/src"; mkdir -p "$src/a"
printf 'package com.x\n\nclass PlainTest {\n    val mime = "audio/*"\n}\n' > "$src/a/PlainTest.kt"
printf 'package com.x\n\n%s\n@RunWith(R::class)\n@Config(\n    sdk = [34],\n)\nopen class FirstTest : Base() {\n}\n\nclass SecondTest\n\n%s\nclass ThirdTest(\n    val a: Int,\n)\n' "$label" "$label" > "$src/a/OtherName.kt"
printf '/** Not a label:\n%s\n*/\npackage com.y\n// %s\nclass CommentTest\n' "$label" "$label" > "$src/a/CommentTest.kt"
toy() { PS_GARDE_SOURCES="$src" bash "$guard" --list 2>/dev/null; }
names() { [ "$(toy | tr '\n' ' ')" = "$1 " ]; }
check "--list names the labelled classes, two in one file, and them only" names "com.x.FirstTest com.x.ThirdTest"
sed -i "3i$label" "$src/a/PlainTest.kt"
check "one line in its file puts a class in the guard" names "com.x.FirstTest com.x.PlainTest com.x.ThirdTest"
refused() { # <text of a source file>: the guard refuses it and names the file
  printf '%b' "$1" > "$src/a/Bad.kt"
  local out code
  out="$(PS_GARDE_SOURCES="$src" bash "$guard" --list 2>&1)"; code=$?
  rm "$src/a/Bad.kt"
  [ "$code" = 2 ] && grep -q 'Bad\.kt:' <<< "$out"
}
check "a label with no class under it is refused, never ignored" refused "package com.x\nclass BadTest\n$label\n"
check "a label on an abstract class is refused" refused "package com.x\n$label\nabstract class BadTest\n"
check "a label that does not open its line is refused" refused "package com.x\n@Config(sdk = [34]) $label\nclass BadTest\n"
empty_refused() { mkdir -p "$tmp/none"; PS_GARDE_SOURCES="$tmp/none" bash "$guard" --list; [ $? = 2 ]; }
check "no label at all is refused (never « 0 classes, green »)" empty_refused

# --- What the guard and the package's pre-flight ask Gradle, read from the real scripts with a false gradle-file.sh.
box="$tmp/box"; mkdir -p "$box/scripts/bench" "$box/scripts/ci" "$box/app/src/test"
ln -s "$root/app/src/test/java" "$box/app/src/test/java"
cp "$guard" scripts/bench/entree-paquet.sh scripts/bench/garde-classes.txt "$box/scripts/bench/"
printf '#!/usr/bin/env bash\necho "$*" >> "%s/asked"\n' "$tmp" > "$box/scripts/bench/gradle-file.sh"
printf '#!/usr/bin/env bash\n' > "$box/scripts/ci/controles-rapides.sh"
chmod +x "$box/scripts/bench/gradle-file.sh"
# preflight() as entree-paquet.sh writes it, run on the box; the guard has no result there, so its verdict is set aside.
preflight() { # <name of the file that receives the calls>
  rm -f "$tmp/asked"
  python3 -I - "$box" <<'PY'
import os, re, subprocess, sys, time
ROOT = sys.argv[1]
with open(os.path.join(ROOT, "scripts/bench/entree-paquet.sh"), encoding="utf-8") as f:
    text = f.read()
# The list of its steps, then the function that plays them (two functions since the wide gate shares the list).
body = "".join(re.search(rf"(?ms)^def {name}\(.*?\):\n.*?(?=^\S)", text).group() for name in ("preflight_steps", "preflight"))
os.environ.pop("PS_ENTREE_PREVOL", None)
real = subprocess.run
class Green:
    returncode, stdout, stderr = 0, "", ""
def run(*a, **k):
    real(*a, **k)
    return Green
subprocess.run = run
say = print
exec(body)
ok, why = preflight()
sys.exit(0 if ok else 1)
PY
  local code=$?
  mv "$tmp/asked" "$tmp/$1"
  return $code
}
check "the pre-flight of a package runs on the box" preflight now
app_calls() { grep '^:app:testDebugUnitTest' "$tmp/$1"; }
asked_classes() { app_calls "$1" | grep -oE -- '--tests [^ ]+' | sed 's/^--tests //' | simple; }
check "the language tests are still asked (:project-model:test)" \
  grep -qE '^:project-model:test .*KoreanRegisterTest.*I18nCatalogTest' "$tmp/now"
once() { [ -n "$(asked_classes now)" ] && [ -z "$(asked_classes now | uniq -d)" ]; }
check "no class is played twice by the pre-flight" once
[ -z "$(asked_classes now | uniq -d)" ] || { echo "  étiquetée ET écrite : enlever la ligne de garde-classes.txt :"; asked_classes now | uniq -d | sed 's/^/  - /'; }

# The 56 classes the pre-flight played before the label (14 written in the guard, 42 in garde-classes.txt, ab566ce54).
before="Tour11NoTechWordTest LanguagesScanTest ScreenScanTest BenchSelfTest L17ShellScanTest RhythmHeadTutoTest
T14Tuto4GridTextsWholeTest OpenOnPadsTest PlayingRecomposeTest T13DoneBarSparesMenuTest HomeAndPadsTest
ScenariosVraisEcransTest BenchAmeneesTest BenchTour1Test
Tour5BloquantsTest ThumbBarBigTextTest Coquille3SeatTest Tour8KeyboardBigFontTest Tour6TutoPadNamesTest BenchRecetteTest
StillPadsEverywhereTest HumanLucasBugsTest KeyActionsGestureTest KeyActionsGuideOpenTest RecetteRepriseTest
T4BarPagesInSightTest F02TutoKitWholeTest Lot6VmTutoKitNameTest Tour8PlusRowsFitTest CutLeftThumbD2Test AppContractsTest
Tour6GuideCoversTest CutF20bThumbTest Tour6TutoFlechesRollTest T4GhostLongPressMenuTest Tour7Guide2LookTest
HumanPadLivePersonasTest T11RTutoCrossSaidTest BenchTour4Test SpacesTest RestesAAppRootSongWordTest
Tour9TutoDoItLeavesTheGestureTest Tour8TutoGesturesDoItTest Ec17ThumbRowAfterSeparationTest S17TutoRollBringsDottedTest
AccessibilityScanTest AideRestes1RecetteHindiTest Coquille7GuideOnMixTest TutoReadabilityBudgetTest BoutonsV37Test
RemixRecipesV36Test RemixBancV374Test TutoJourneyPart1Test TutoJourneyPart2Test TutoJourneyPart3Test Coquille2SeatTest"
lost="$(comm -23 <(tr -s ' \n' '\n' <<< "$before" | sort) <(asked_classes now))"
check "the 56 classes played before the label are all still played" test -z "$lost"
[ -z "$lost" ] || sed 's/^/  perdue : /' <<< "$lost"

# --- garde-classes.txt: a line added by hand works, and the file never empties.
printf '*.AddedByHandTest\n' >> "$box/scripts/bench/garde-classes.txt"
by_hand() { preflight hand && asked_classes hand | grep -x AddedByHandTest > /dev/null; }
check "a line added by hand to garde-classes.txt is played" by_hand
# With no line at all, preflight() asks Gradle for the app's tests with no filter: the whole app. The anchor line
# prevents it; it is never labelled, so the file never empties.
anchor='com.pocketstudio.app.restes.RestesAAppRootSongWordTest'
check "garde-classes.txt keeps its anchor" bash -c "grep -qxF '$anchor' scripts/bench/garde-classes.txt"
anchor_plain() { bash "$guard" --list > "$tmp/list" && ! grep -qxF "$anchor" "$tmp/list"; }
check "the anchor carries no label" anchor_plain
printf '# all the others labelled\n%s\n' "$anchor" > "$box/scripts/bench/garde-classes.txt"
filtered() { preflight last && [ "$(app_calls last | wc -l)" = 2 ] && ! app_calls last | grep -v -- '--tests ' > /dev/null; }
check "with the anchor alone, the pre-flight never asks for the whole app" filtered
only_anchor() { app_calls last | tail -1 | grep -xF -- ":app:testDebugUnitTest --tests $anchor --continue" > /dev/null; }
check "with the anchor alone, it asks for the anchor alone" only_anchor

echo "garde-transverse : $reds rouge(s)"
[ "$reds" -eq 0 ]
