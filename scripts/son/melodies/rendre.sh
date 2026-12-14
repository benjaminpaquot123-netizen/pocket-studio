#!/usr/bin/env bash
# Render one column of a melody lot through the live bench.
# Usage: rendre.sh <lot> <column> <out-dir> --packs DIR [--seconds S]
#   <lot>: docs/sons/melodies/<lot>.json (or a path to such a file); <column>: avant, a, b, ...
# Writes <out-dir>/<column>/wav/<style>.wav, the bench's cmds/, log/ and report.md, and timing.txt.
# StyleRecipes.kt is regenerated for the run and put back afterwards, even on failure or Ctrl-C.
# An alert of the live listening is no render failure (report.md says what it is).
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/../../.." && pwd)"
LOT="${1:-}"; COL="${2:-}"; OUTBASE="${3:-}"
[ -n "$LOT" ] && [ -n "$COL" ] && [ -n "$OUTBASE" ] || { echo "usage: rendre.sh <lot> <column> <out-dir> --packs DIR [--seconds S]" >&2; exit 2; }
shift 3
PACKS=""; SECONDS_LIVE=150
while [ $# -gt 0 ]; do
    case "$1" in
        --packs) PACKS="$2"; shift 2 ;;
        --seconds) SECONDS_LIVE="$2"; shift 2 ;;
        *) echo "rendre: unknown option $1" >&2; exit 2 ;;
    esac
done
[ -n "$PACKS" ] && [ -d "$PACKS" ] || { echo "rendre: --packs DIR is required (scripts/son/melodies/packs.sh DIR)" >&2; exit 2; }
PACKS="$(cd "$PACKS" && pwd)"
case "$LOT" in */*|*.json) ;; *) LOT="$ROOT/docs/sons/melodies/$LOT.json" ;; esac
[ -f "$LOT" ] || { echo "rendre: no lot file $LOT" >&2; exit 2; }
[[ "$COL" =~ ^[a-z0-9_]+$ ]] || { echo "rendre: bad column $COL" >&2; exit 2; }

KT="$ROOT/project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt"
# One render at a time per checkout: two runs would save each other's swapped file as "original".
exec 9>"$(git -C "$ROOT" rev-parse --absolute-git-dir)/rendre-melodies.lock"
flock -n 9 || { echo "rendre: un autre rendu tourne déjà dans ce dépôt" >&2; exit 2; }
TMP="$(mktemp -d)"
cp -p "$KT" "$TMP/StyleRecipes.kt.orig"
restore() {
    cp -p "$TMP/StyleRecipes.kt.orig" "$KT"
    rm -rf "$TMP"
}
trap restore EXIT
trap 'exit 130' INT TERM

STYLES="$(python3 -I -c 'import json,sys; print(",".join(json.load(open(sys.argv[1]))["styles"]))' "$LOT")" || exit 2
T0=$(date +%s)
python3 -I "$HERE/_prepare.py" --root "$ROOT" --lot "$LOT" --column "$COL" --packs "$PACKS" --tmp "$TMP" --out "$KT" || exit $?
OUT="$OUTBASE/$COL"
mkdir -p "$OUT"
OUT="$(cd "$OUT" && pwd)"

"$ROOT/scripts/live-bench.sh" --styles "$STYLES" --out "$OUT" --seconds "$SECONDS_LIVE" --packs "$PACKS" > "$OUT/bench.log" 2>&1
st=$?
# live-bench exits 1 both on a failure and when it flags a style: only a missing recording is a failure.
ls "$OUT"/cmds/*.pslive > /dev/null 2>&1 || { tail -40 "$OUT/bench.log" >&2; echo "rendre: nothing recorded" >&2; exit 1; }
[ -f "$OUT/report.md" ] || { tail -40 "$OUT/bench.log" >&2; echo "rendre: the bench stopped ($st)" >&2; exit 1; }
restore; trap - EXIT

mkdir -p "$OUT/wav"
fail=0
IFS=',' read -ra LIST <<< "$STYLES"
for s in "${LIST[@]}"; do
    [ -f "$OUT/cmds/$s.pslive" ] || { echo "rendre: $s was not recorded" >&2; fail=1; continue; }
    "$OUT/tools/ps_live" --quiet --seconds "$SECONDS_LIVE" --wav "$OUT/wav/$s.wav" "$OUT/cmds/$s.pslive" > /dev/null
    r=$?; [ $r = 0 ] || [ $r = 4 ] || { echo "rendre: ps_live failed on $s ($r)" >&2; fail=1; }
done
echo "$(( $(date +%s) - T0 )) s, ${#LIST[@]} styles, column $COL" > "$OUT/timing.txt"
echo "rendre: column $COL -> $OUT/wav ($(cat "$OUT/timing.txt"))"
exit $fail
